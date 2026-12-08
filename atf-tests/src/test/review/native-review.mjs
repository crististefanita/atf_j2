import { lstat, readFile, realpath } from 'node:fs/promises';
import { delimiter, dirname, join, resolve } from 'node:path';
import { fileDigest, inventory, regularFile } from './review-inputs.mjs';
import { retrieveContext, reviewPolicy } from './source-context.mjs';

export const nativeOptions = { classpath: { type: 'string' } };

/** J2's native adapter reads captured files; it never invokes a JUnit launcher or business operation. */
export async function prepareNative(options, root, evidence, runtime, runProgram) {
  if (!options.classpath) throw new Error('Supply --classpath with the generated Maven runtime classpath file.');
  const classpathFile = await regularFile(options.classpath);
  const dependencyPaths = (await readFile(classpathFile, 'utf8')).replace(/^\uFEFF/, '').trim().split(delimiter);
  // Surefire serializes a final delimiter. Never pass its implicit current-directory entry to Java.
  if (dependencyPaths.at(-1) === '') dependencyPaths.pop();
  if (!dependencyPaths.length || dependencyPaths.some(path => !path || path.includes('*')))
    throw new Error('Supply an explicit Maven runtime classpath.');
  const entries = [...new Set(await Promise.all(dependencyPaths.map(path => realpath(resolve(root, path)))))];
  const directories = [];
  for (const entry of entries) if ((await lstat(entry)).isDirectory()) directories.push(entry);
  const policy = await reviewPolicy(root);
  const bundle = JSON.parse(await readFile(join(evidence, 'bundle.json'), 'utf8'));
  const choice = bundle.selection;
  if (!choice || !policy.caseIdentifiers.includes(choice.case) || !['EXTENT', 'FALLBACK'].includes(choice.renderer)
    || typeof choice.probe !== 'string') throw new Error('PILOT-SELECTION: original supported J2 case required.');
  const scope = 'CAPTURED_EVIDENCE_ONLY';
  return {
    policy: ['config/review-policy.json'],
    selection: { command: 'verify-captured', scope, ...choice },
    excluded: directories,
    evidence: async () => ({}),
    fingerprint: async () => ({
      classpath: [classpathFile, await fileDigest(classpathFile)],
      runtimeFiles: await Promise.all(['release', process.platform === 'win32' ? 'bin/server/jvm.dll' : 'lib/server/libjvm.so']
        .map(async name => { const file = await regularFile(join(dirname(dirname(runtime)), name)); return [file, await fileDigest(file)]; })),
      files: await Promise.all(entries.map(async path => [path, directories.includes(path)
        ? await inventory(path) : await fileDigest(await regularFile(path))])),
    }),
    retrieve: query => retrieveContext(root, query, policy),
    verify: async () => {
      const result = await runProgram(runtime,
        ['-Xmx384m', '-cp', entries.join(delimiter), 'atf.eventuate.tests.support.review.NativeReviewCommand', evidence], root);
      let receipt;
      try { receipt = JSON.parse(result.stdout); }
      catch (cause) { throw new Error('PILOT-NATIVE-VERDICT: expected structured native J2 output.', { cause }); }
      const accepted = result.exitCode === 0;
      if (receipt.scope !== scope || receipt.result?.scope !== scope || !Array.isArray(receipt.result?.findings)
        || ![0, 1].includes(result.exitCode) || receipt.result.status !== (accepted ? 'PASS' : 'BLOCKED')
        || !Number.isSafeInteger(receipt.result.nativeTests) || !Number.isSafeInteger(receipt.result.nativeFailures)
        || accepted && (receipt.result.nativeTests !== (choice.case === 'suite' ? 3 : 1)
          || receipt.result.nativeFailures !== (choice.probe === 'none' ? 0 : 1) || receipt.result.findings.length))
        throw new Error('PILOT-NATIVE-VERDICT: native identity, scope, outcome and exit status must agree.');
      return { verdict: receipt.result.status, exitCode: result.exitCode, scope, findings: receipt.result.findings.length,
        nativeTests: receipt.result.nativeTests, nativeFailures: receipt.result.nativeFailures };
    },
  };
}
