import { execFile } from 'node:child_process';
import assert from 'node:assert/strict';
import { cp, mkdtemp, readFile, rm, writeFile } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { dirname, isAbsolute, join, relative, resolve, sep } from 'node:path';
import { fileURLToPath } from 'node:url';
import test from 'node:test';
import { promisify } from 'node:util';
import { review, runProgram } from './pilot.mjs';
import { fileDigest } from './review-inputs.mjs';

const managed = dirname(fileURLToPath(import.meta.url));
const exec = promisify(execFile);
const citation = { path: 'example.md', sha256: 'a'.repeat(64), firstLine: 1, lastLine: 2, excerpt: 'first\nsecond' };

async function fixture(t, status = 'PASS') {
  const directory = await mkdtemp(join(tmpdir(), 'atf-rag-pilot-'));
  t.after(() => rm(directory, { recursive: true, force: true }));
  const checkpoint = join(directory, 'pending.json');
  const file = join(directory, 'original-report.html');
  await writeFile(file, 'original');
  const calls = { retrieval: 0, verification: 0 };
  const capture = async () => ({ source: 'revision', selection: 'original', evidence: await fileDigest(file) });
  const control = {
    checkpoint, capture,
    retrieve: async () => {
      calls.retrieval++;
      return { citations: [citation] };
    },
    verify: async () => {
      calls.verification++;
      return { verdict: status, exitCode: status === 'PASS' ? 0 : 1, scope: 'native', findings: 0 };
    },
  };
  return {
    control,
    calls, checkpoint, file,
    run: async mode => review({ ...control, mode, initial: await capture() }),
  };
}

test('resume reuses settled retrieval and returns one native result', async t => {
  const f = await fixture(t);
  const paused = await f.run('pause');
  assert.deepEqual(paused.citations, [citation]);
  assert.deepEqual(f.calls, { retrieval: 1, verification: 0 });
  const checkpoint = await readFile(f.checkpoint);
  const accepted = await f.run('resume');
  assert.equal(accepted.state, 'HUMAN_REVIEW');
  assert.deepEqual(accepted.citations, paused.citations);
  assert.deepEqual(await f.run('resume'), accepted);
  assert.deepEqual(await readFile(f.checkpoint), checkpoint);
  assert.deepEqual(f.calls, { retrieval: 1, verification: 1 });
});

test('native refusal remains a refusal', async t => {
  const f = await fixture(t, 'BLOCKED');
  await f.run('pause');
  const receipt = await f.run('resume');
  assert.equal(receipt.state, 'NATIVE_REFUSAL');
  assert.equal(receipt.native.verdict, 'BLOCKED');
  assert.equal(receipt.native.exitCode, 1);
});

test('changed evidence stops before native verification, including after a prior verdict', async t => {
  const f = await fixture(t);
  await f.run('pause');
  await writeFile(f.file, 'changed');
  await assert.rejects(f.run('resume'), /PILOT-INPUT-CHANGED: evidence/);
  assert.deepEqual(f.calls, { retrieval: 1, verification: 0 });
  await assert.rejects(readFile(f.checkpoint + '.result.json'), { code: 'ENOENT' });
  await writeFile(f.file, 'original');
  await f.run('resume');
  await writeFile(f.file, 'changed after qualification');
  await assert.rejects(f.run('resume'), /PILOT-INPUT-CHANGED: evidence/);
  assert.deepEqual(f.calls, { retrieval: 1, verification: 1 });
});

test('corrupt checkpoints stop before native verification', async t => {
  const f = await fixture(t);
  await f.run('pause');
  await writeFile(f.checkpoint, '{"version":1,"payload":"{}","sha256":"changed"}');
  await assert.rejects(f.run('resume'), /PILOT-CHECKPOINT/);
  assert.deepEqual(f.calls, { retrieval: 1, verification: 0 });
});

test('a change at resume admission prevents verification and cached-result reuse', async t => {
  const f = await fixture(t);
  const initial = await f.control.capture();
  await review({ ...f.control, mode: 'pause', initial });
  const changed = () => Promise.resolve({ ...initial, evidence: 'changed between capture and admission' });
  await assert.rejects(review({ ...f.control, mode: 'resume', initial, capture: changed }), /PILOT-INPUT-CHANGED: evidence/);
  assert.equal(f.calls.verification, 0);
  await f.run('resume');
  await assert.rejects(review({ ...f.control, mode: 'resume', initial, capture: changed }), /PILOT-INPUT-CHANGED: evidence/);
  assert.equal(f.calls.verification, 1);
});

test('missing binding fields and unsupported modes fail before native dispatch', async t => {
  const f = await fixture(t);
  await assert.rejects(f.run('invalid'), /PILOT-MODE/);
  assert.deepEqual(f.calls, { retrieval: 0, verification: 0 });
  await f.run('pause');
  const initial = await f.control.capture();
  delete initial.selection;
  await assert.rejects(review({ ...f.control, mode: 'resume', initial }), /PILOT-INPUT-CHANGED: binding keys/);
  assert.equal(f.calls.verification, 0);
});

test('a native exception remains observable and publishes no completed result', async t => {
  const f = await fixture(t);
  await f.run('pause');
  const primary = new Error('original native read failure');
  await assert.rejects(review({ ...f.control, mode: 'resume', initial: await f.control.capture(),
    verify: async () => { throw primary; },
  }), error => error === primary || error.cause === primary);
  await assert.rejects(readFile(f.checkpoint + '.result.json'), { code: 'ENOENT' });
});

test('a result publication conflict preserves its primary and secondary causes', async t => {
  const { mkdir } = await import('node:fs/promises');
  const f = await fixture(t);
  await f.run('pause');
  const original = await readFile(f.checkpoint);
  await assert.rejects(review({ ...f.control, mode: 'resume', initial: await f.control.capture(),
    verify: async () => {
      await mkdir(f.checkpoint + '.result.json');
      return { verdict: 'PASS', exitCode: 0, scope: 'native', findings: 0 };
    },
  }), error => error.message.startsWith('PILOT-RESULT-CONFLICT') && error.cause?.code === 'EEXIST'
    && error.suppressed.length === 1);
  assert.deepEqual(await readFile(f.checkpoint), original);
});

test('curated context keeps exact Unicode lines and source identity ignores generated output', async t => {
  const { mkdir } = await import('node:fs/promises');
  const { sourceInventory, retrieveContext, reviewPolicy } = await import('./source-context.mjs');
  const directory = await mkdtemp(join(tmpdir(), 'j2-context-'));
  t.after(() => rm(directory, { recursive: true, force: true }));
  await mkdir(join(directory, 'config'));
  const text = '# Context\r\nαβ native evidence\r\nFinal original row.\r\n';
  await writeFile(join(directory, 'README.md'), text);
  await writeFile(join(directory, 'config/review-policy.json'), JSON.stringify({
    schemaVersion: 1, scope: 'CAPTURED_EVIDENCE_ONLY', caseIdentifiers: ['api'], contexts: ['README.md'],
  }));
  const policy = await reviewPolicy(directory);
  const result = await retrieveContext(directory, 'native evidence', policy);
  assert.equal(result.citations[0].excerpt, text);
  assert.deepEqual([result.citations[0].firstLine, result.citations[0].lastLine], [1, 3]);
  assert.equal(result.citations[0].sha256, await fileDigest(join(directory, 'README.md')));
  const original = await sourceInventory(directory);
  await mkdir(join(directory, 'target'));
  await writeFile(join(directory, 'target/generated.txt'), 'output');
  assert.deepEqual(await sourceInventory(directory), original);
  await writeFile(join(directory, 'README.md'), text + 'changed');
  assert.notDeepEqual(await sourceInventory(directory), original);
});

test('J2 native protocol refuses empty PASS and conflicting exit status', async t => {
  const { delimiter } = await import('node:path');
  const { mkdir } = await import('node:fs/promises');
  const { prepareNative } = await import('./native-review.mjs');
  const directory = await mkdtemp(join(tmpdir(), 'j2-native-port-'));
  t.after(() => rm(directory, { recursive: true, force: true }));
  await mkdir(join(directory, 'config'));
  await mkdir(join(directory, 'evidence'));
  await mkdir(join(directory, 'classes'));
  await writeFile(join(directory, 'config/review-policy.json'), JSON.stringify({
    schemaVersion: 1, scope: 'CAPTURED_EVIDENCE_ONLY', caseIdentifiers: ['api'], contexts: ['README.md'],
  }));
  await writeFile(join(directory, 'evidence/bundle.json'), JSON.stringify({ selection: { case: 'api', probe: 'none', renderer: 'EXTENT' } }));
  const classpath = join(directory, 'classpath.txt');
  await writeFile(classpath, join(directory, 'classes') + delimiter);
  let native = { exitCode: 0, stdout: JSON.stringify({ scope: 'CAPTURED_EVIDENCE_ONLY', result: {
    status: 'PASS', scope: 'CAPTURED_EVIDENCE_ONLY', nativeTests: 0, nativeFailures: 0, findings: [],
  } }) };
  const adapter = await prepareNative({ classpath }, directory, join(directory, 'evidence'), process.execPath, async (_runtime, args) => {
    assert.equal(args.at(-2), 'atf.eventuate.tests.support.review.NativeReviewCommand');
    assert.equal(args[2], join(directory, 'classes'));
    return native;
  });
  for (const invalid of ['', delimiter, join(directory, 'classes') + delimiter + delimiter, join(directory, '*')]) {
    await writeFile(classpath, invalid);
    await assert.rejects(prepareNative({ classpath }, directory, join(directory, 'evidence'), process.execPath), /explicit Maven runtime classpath/);
  }
  await assert.rejects(adapter.verify(), /PILOT-NATIVE-VERDICT/);
  native = { exitCode: 1, stdout: native.stdout.replace('"nativeTests":0', '"nativeTests":1') };
  await assert.rejects(adapter.verify(), /PILOT-NATIVE-VERDICT/);
  native.exitCode = 0;
  assert.equal((await adapter.verify()).verdict, 'PASS');
  native = { exitCode: 1, stdout: JSON.stringify({ scope: 'CAPTURED_EVIDENCE_ONLY', result: {
    status: 'BLOCKED', scope: 'CAPTURED_EVIDENCE_ONLY', nativeTests: 0, nativeFailures: 0, findings: ['REVIEW-INPUT'],
  } }) };
  assert.equal((await adapter.verify()).verdict, 'BLOCKED');
});

test('real native command agrees after restart and refuses changed inputs', {
  skip: process.env.ATF_PILOT_NATIVE_CASE ? false : 'Supply the external ATF_PILOT_NATIVE_CASE descriptor.',
}, async t => {
  const proof = JSON.parse(await readFile(process.env.ATF_PILOT_NATIVE_CASE, 'utf8'));
  const program = join(managed, 'pilot.mjs');
  const run = async (mode, checkpoint, args) => {
    const command = [program, mode, '--checkpoint', checkpoint, ...args];
    const options = { cwd: proof.root, timeout: 360000, maxBuffer: 8_388_608, windowsHide: true };
    const result = await exec(process.execPath, command, options).then(
      ({ stdout, stderr }) => ({ exitCode: 0, stdout, stderr }),
      error => {
        if (error.killed || !Number.isInteger(error.code)) throw error;
        return { exitCode: error.code, stdout: error.stdout, stderr: error.stderr };
      },
    );
    return { exitCode: result.exitCode, receipt: result.stdout ? JSON.parse(result.stdout) : null, stderr: result.stderr };
  };
  const native = await runProgram(proof.runtime, proof.nativeArgs, proof.root);
  assert.equal(native.exitCode, proof.expectedExitCode, native.stderr);
  const paused = await run('pause', proof.checkpoint, proof.pilotArgs);
  assert.equal(paused.exitCode, 0, paused.stderr);
  assert.equal(paused.receipt.state, 'PAUSED');
  assert.ok(paused.receipt.citations.length);
  const resumed = await run('resume', proof.checkpoint, proof.pilotArgs);
  assert.equal(resumed.exitCode, native.exitCode, resumed.stderr);
  assert.equal(resumed.receipt.native.verdict, native.exitCode === 0 ? 'PASS' : 'BLOCKED');
  assert.deepEqual(resumed.receipt.citations, paused.receipt.citations);
  assert.deepEqual((await run('resume', proof.checkpoint, proof.pilotArgs)).receipt, resumed.receipt);

  const copy = await mkdtemp(join(dirname(proof.changedCheckpoint), 'copied-evidence-'));
  t.after(() => rm(copy, { recursive: true, force: true }));
  const cloned = join(copy, 'reports');
  const args = [...proof.pilotArgs];
  const evidenceOption = args.indexOf('--evidence') + 1;
  assert.ok(evidenceOption);
  await cp(args[evidenceOption], cloned, { recursive: true, errorOnExist: true });
  args[evidenceOption] = cloned;
  const changed = await run('pause', proof.changedCheckpoint, args);
  assert.equal(changed.exitCode, 0, changed.stderr);
  const mutable = resolve(cloned, proof.changedFile);
  const local = relative(cloned, mutable);
  assert.ok(local && !isAbsolute(local) && local !== '..' && !local.startsWith('..' + sep));
  const original = await readFile(mutable);
  await writeFile(mutable, Buffer.concat([original, Buffer.from('\nchanged for resume refusal\n')]));
  const rejected = await run('resume', proof.changedCheckpoint, args);
  assert.equal(rejected.exitCode, 2);
  assert.match(rejected.stderr, /PILOT-INPUT-CHANGED: evidence/);
  await assert.rejects(readFile(proof.changedCheckpoint + '.result.json'), { code: 'ENOENT' });
});

test('real captured-bundle admission rejects independent corruptions', {
  skip: process.env.ATF_PILOT_NATIVE_CASE ? false : 'Supply the external ATF_PILOT_NATIVE_CASE descriptor.',
}, async t => {
  const proof = JSON.parse(await readFile(process.env.ATF_PILOT_NATIVE_CASE, 'utf8'));
  const original = proof.pilotArgs[proof.pilotArgs.indexOf('--evidence') + 1];
  const variants = [
    ['wrong native identity', async (folder, bundle) => {
      const file = join(folder, bundle.junit[0].path);
      const xml = await readFile(file, 'utf8');
      const changed = xml.replace(/(<testcase\s+name=")[^"]+/, '$1foreignMethod');
      assert.notEqual(changed, xml);
      await writeFile(file, changed);
      bundle.junit[0].sha256 = await fileDigest(file);
    }, 'REVIEW-NATIVE-IDENTITY'],
    ['wrong native totals', async (folder, bundle) => {
      const file = join(folder, bundle.junit[0].path);
      const xml = await readFile(file, 'utf8');
      const changed = xml.replace(/ tests="[0-9]+"/, ' tests="99"');
      assert.notEqual(changed, xml);
      await writeFile(file, changed);
      bundle.junit[0].sha256 = await fileDigest(file);
    }, 'REVIEW-NATIVE-TOTAL'],
    ['duplicate original XML', async (_folder, bundle) => { bundle.junit.push(bundle.junit[0]); }, 'REVIEW-INPUT'],
    ['mismatched original hash', async (_folder, bundle) => { bundle.html.sha256 = '0'.repeat(64); }, 'REVIEW-INPUT'],
    ['escaping original path', async (_folder, bundle) => { bundle.html.path = '../original.html'; }, 'REVIEW-INPUT'],
    ['empty native inventory', async (_folder, bundle) => { bundle.junit = []; }, 'REVIEW-INPUT'],
    ['orphaned native failure with consistent totals', async (folder, bundle) => {
      const file = join(folder, bundle.junit[0].path);
      const xml = await readFile(file, 'utf8');
      const changed = xml.replace('failures="0"', 'failures="1"')
        .replace('</testsuite>', '<failure message="orphan"/></testsuite>');
      assert.notEqual(changed, xml);
      await writeFile(file, changed);
      bundle.junit[0].sha256 = await fileDigest(file);
    }, 'REVIEW-NATIVE-OUTCOME-OWNER'],
    ['overflowed schema version', async (_folder, bundle) => { bundle.schemaVersion = 4294967297; }, 'REVIEW-INPUT'],
    ['skipped original invocation', async (folder, bundle) => {
      const file = join(folder, bundle.junit[0].path);
      let xml = await readFile(file, 'utf8');
      const originalXml = xml;
      xml = xml.replace('skipped="0"', 'skipped="1"');
      xml = /<testcase\b[^>]*\/>/.test(xml)
        ? xml.replace(/(<testcase\b[^>]*?)\/>/, '$1><skipped/></testcase>')
        : xml.replace('</testcase>', '<skipped/></testcase>');
      assert.notEqual(xml, originalXml);
      assert.ok(xml.includes('<skipped/>'));
      await writeFile(file, xml);
      bundle.junit[0].sha256 = await fileDigest(file);
    }, 'REVIEW-NATIVE-SKIP'],
    ['HTML without the independent profile', async (folder, bundle) => {
      const file = join(folder, bundle.html.path);
      await writeFile(file, '<html><body>No evidence</body></html>');
      bundle.html.sha256 = await fileDigest(file);
    }, 'REVIEW-ARTIFACT-PROFILE'],
    ['trailing JSON', async () => {}, 'REVIEW-INPUT', text => text + '\n{}'],
    ['duplicate JSON key', async () => {}, 'REVIEW-INPUT', text => text.replace('"schemaVersion":1', '"schemaVersion":1,"schemaVersion":1')],
  ];
  for (const [name, mutate, diagnostic, encode = text => text] of variants) {
    await t.test(name, async local => {
      const directory = await mkdtemp(join(tmpdir(), 'j2-review-corruption-'));
      local.after(() => rm(directory, { recursive: true, force: true }));
      const folder = join(directory, 'evidence');
      await cp(original, folder, { recursive: true, errorOnExist: true });
      const bundle = JSON.parse(await readFile(join(folder, 'bundle.json'), 'utf8'));
      await mutate(folder, bundle);
      await writeFile(join(folder, 'bundle.json'), encode(JSON.stringify(bundle)));
      const args = [...proof.nativeArgs];
      args[args.length - 1] = folder;
      const result = await runProgram(proof.runtime, args, proof.root);
      assert.equal(result.exitCode, 1, result.stdout + result.stderr);
      const receipt = JSON.parse(result.stdout);
      assert.equal(receipt.result.status, 'BLOCKED');
      assert.match(receipt.result.findings.join('\n'), new RegExp(diagnostic));
    });
  }
});
