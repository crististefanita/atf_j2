import { lstat, readFile, readdir } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { digestFiles, fileDigest } from './review-inputs.mjs';

const ignored = new Set(['.git', 'target', 'artifacts', '.idea', 'node_modules', '.gradle']);
const local = (root, name) => {
  if (typeof name !== 'string' || name.includes('\\') || name.includes(':') || name.startsWith('/')
    || name.split('/').some(part => !part || part === '.' || part === '..')) throw new Error('PILOT-CONTEXT: normalized owned path required.');
  return resolve(root, name);
};

/** Hash actual authored inputs: a real HEAD does not identify a dirty working tree by itself. */
export async function sourceInventory(root) {
  const files = [];
  let bytes = 0;
  async function visit(directory) {
    for (const name of (await readdir(directory)).sort()) {
      if (ignored.has(name)) continue;
      if (files.length >= 10000) throw new Error('PILOT-SOURCE: source inventory exceeds 10,000 files.');
      const file = join(directory, name), stat = await lstat(file);
      if (stat.isDirectory()) await visit(file);
      else {
        bytes += stat.size;
        if (!stat.isFile() || bytes > 1_073_741_824) throw new Error('PILOT-SOURCE: bounded regular authored files required.');
        files.push(file);
      }
    }
  }
  await visit(root);
  if (!files.length) throw new Error('PILOT-SOURCE: empty source inventory.');
  return digestFiles(root, files);
}

export async function reviewPolicy(root) {
  const policy = JSON.parse(await readFile(join(root, 'config/review-policy.json'), 'utf8'));
  if (policy.schemaVersion !== 1 || policy.scope !== 'CAPTURED_EVIDENCE_ONLY'
    || !Array.isArray(policy.contexts) || !policy.contexts.length || new Set(policy.contexts).size !== policy.contexts.length
    || !Array.isArray(policy.caseIdentifiers) || !policy.caseIdentifiers.length
    || policy.caseIdentifiers.some(name => !['api', 'convergence', 'message', 'suite'].includes(name)))
    throw new Error('PILOT-POLICY: explicit context, case and captured-evidence scope required.');
  for (const file of policy.contexts) local(root, file);
  return policy;
}

/** Curated context adapter, with exact original UTF-8 excerpts rather than generated explanations. */
export async function retrieveContext(root, query, policy) {
  if (!query?.trim()) throw new Error('PILOT-CONTEXT: nonempty query required.');
  const terms = query.toLowerCase().split(/[^a-z0-9]+/).filter(term => term.length >= 3);
  const citations = [];
  for (const name of policy.contexts) {
    const file = local(root, name), stat = await lstat(file);
    if (!stat.isFile() || stat.size > 1_048_576) throw new Error('PILOT-CONTEXT: bounded regular context file required.');
    const text = await readFile(file, 'utf8');
    const lines = text.match(/[^\n]*\n|[^\n]+$/g) || [];
    const hit = lines.findIndex(line => terms.some(term => line.toLowerCase().includes(term)));
    const start = Math.max(0, hit - 3);
    let end = start, excerpt = '';
    while (end < lines.length && end - start < 40 && excerpt.length + lines[end].length <= 16384) excerpt += lines[end++];
    if (!excerpt || end === start) throw new Error('PILOT-CONTEXT: no bounded original excerpt.');
    citations.push({ path: name, sha256: await fileDigest(file), firstLine: start + 1, lastLine: end, excerpt });
  }
  return { mode: 'ADVISORY_CONTEXT', citations };
}
