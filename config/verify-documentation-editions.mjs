import {execFileSync} from 'node:child_process';
import {dirname, posix, resolve} from 'node:path';
import {fileURLToPath} from 'node:url';

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const git = (...args) => execFileSync('git', ['-C', root, ...args], {encoding:'utf8', maxBuffer:16*1024*1024});
const languagePolicy = 'config/atf-governance-policy.json';

function edition(revision) {
    const identity = git('rev-parse', '--verify', revision+'^{commit}').trim();
    const entries = new Set(git('ls-tree', '-r', '-z', '--name-only', identity).split('\0').filter(Boolean));
    const paths = [...entries].filter(path => /\.md$/i.test(path)).sort();
    const blobs = execFileSync('git',['-C',root,'cat-file','--batch'],{
        input:paths.map(path=>identity+':'+path+'\n').join(''), maxBuffer:16*1024*1024,
    });
    const markdown=new Map();
    let offset=0;
    for (const path of paths) {
        const end=blobs.indexOf(10,offset);
        const header=blobs.toString('ascii',offset,end).match(/^[a-f0-9]+ blob (\d+)$/);
        if (!header) throw new Error('Expected a Markdown blob at '+path);
        const length=Number(header[1]);
        markdown.set(path,blobs.toString('utf8',end+1,end+1+length).replace(/\r\n/g,'\n'));
        offset=end+2+length;
    }
    const language = JSON.parse(git('show', identity+':'+languagePolicy)).documentationLanguage;
    return {entries, markdown, language};
}

const anchors = source => [...source.matchAll(/<a\s+(?:id|name)="([^"]+)"[^>]*>/g)].map(match=>match[1]);
const target = /\]\(([^\s()]+)(?:\s+"[^"]*")?\)/g;
const j0Edition = /^(https:\/\/github\.com\/crististefanita\/atf_j0\/(?:blob|tree)\/)main_RO\//;
const editionLinks = source => links(source).map(link => link.replace(j0Edition, '$1main/'));
const reference = /^\s*\[[^\]\n]+\]:\s+(\S+)/gm;
const links = source => [...source.matchAll(target), ...source.matchAll(reference)].map(m=>m[1]);
const inline = source => [...source.matchAll(/(`+)([^\n]*?)\1/g)].map(m=>m[2]);
const technicalPattern = /(?<![\w/.-])(?:[A-Za-z0-9_.*-]+\/)*[\w.*-]+\.(?:ya?ml|json|xml|md|pom|jar|ps1|mjs|html)\b|(?<!\w)(?:atf|surefire|maven)\.[a-z][A-Za-z0-9_.-]+[A-Za-z0-9_]/g;
const technicalLiterals = source => (source.replace(/https?:\/\/[^\s)>]+|\]\([^)]+\)/g, '').match(technicalPattern) ?? []);
const slug = line => line.toLowerCase().trim().replace(/<[^>]+>/g,'').replace(/[^\p{L}\p{N}\p{M} _-]/gu,'').replaceAll(' ','-');

function topology(line) {
    const accessibility = /^(\s*acc(?:Title|Descr):)\s*\S/.exec(line);
    if (accessibility) return accessibility[1];
    if (/^\s*(?:%%|classDef|style|linkStyle)\b/.test(line)) return line;
    return line.replace(/"[^"]*"/g,'""').replace(/\|[^|]*\|/g,'||')
        .replace(/\bas (.+)$/,'as ').replace(/^(\s*\w+\s*(?:->>|-->>|-->|->)\s*\w+\s*:\s*).+$/,'$1');
}

function project(source) {
    const shape = [], code = [], prose = [], headingIds = new Set(anchors(source));
    const seen = new Map();
    let fence = null;
    for (const line of source.split('\n')) {
        const marker = line.match(/^\s*(`{3,}|~{3,})(.*)$/);
        if (marker && !fence) {
            fence = {mark:marker[1], language:marker[2].trim()};
            shape.push('fence:'+fence.language);
            code.push(line);
        } else if (marker && fence && !marker[2].trim() && marker[1][0] === fence.mark[0] && marker[1].length >= fence.mark.length) {
            fence = null;
            code.push(line);
        } else if (fence) {
            code.push(fence.language === 'mermaid' ? topology(line) : fence.language === 'yaml'
                ? line.replace(/^(\s*(?:-\s+)?reason:).*/, '$1') : line);
        } else {
            const heading = line.match(/^(#{1,6})\s+(.+)/);
            const list = line.match(/^\s*(?:([-+*])\s+|(\d+[.)])\s+)/);
            if (heading) {
                shape.push(heading[1]);
                const id = slug(heading[2]);
                const count = seen.get(id) ?? 0;
                seen.set(id, count+1);
                headingIds.add(count ? id+'-'+count : id);
            } else if (list) {
                shape.push('list:'+(list[1]??list[2]));
            } else if (line.trimStart().startsWith('|')) {
                shape.push('table:'+line.replace(/`[^`]*`|\\\|/g,'').split('|').length);
            } else {
                const disclosure = line.match(/^\s*(<\/?(?:details|summary))(?:\s|>)/);
                shape.push(disclosure?.[1] ?? (line.trim() ? 'text' : ''));
            }
            prose.push(line);
        }
    }
    return {shape, code, prose:prose.join('\n'), headingIds, openFence:!!fence};
}

function absentTargets(path, text, inv, projections) {
    const problems=[];
    for (const link of links(text)) {
        if (/^(?:[a-z][a-z\d+.-]*:|\/)/i.test(link)) continue;
        const [file, fragment] = link.split('#');
        const destination = file ? posix.normalize(posix.join(posix.dirname(path), decodeURIComponent(file))) : path;
        if (!inv.has(destination) && ![...inv].some(item=>item.startsWith(destination.replace(/\/$/,'')+'/'))) {
            problems.push('missing target '+link);
        } else if (fragment && projections.has(destination) && !projections.get(destination).headingIds.has(decodeURIComponent(fragment))) {
            problems.push('missing anchor '+link);
        }
    }
    return problems;
}

const [enRef='main', roRef='main_RO'] = process.argv.slice(2);
const en = edition(enRef);
const ro = edition(roRef);
const findings = [];
if (en.language !== 'en' || ro.language !== 'ro') findings.push('Branch language policies must be en and ro, respectively.');
if (en.markdown.size === 0 || !en.markdown.has('README.md')) findings.push('The English edition has no root README.');
const enShapes = new Map([...en.markdown].map(([path, text])=>[path, project(text)]));
const roShapes = new Map([...ro.markdown].map(([path, text])=>[path, project(text)]));
for (const path of new Set([...en.markdown.keys(), ...ro.markdown.keys()])) {
    const left=en.markdown.get(path), right=ro.markdown.get(path);
    if (left === undefined || right === undefined) {
        findings.push(path+': missing from one edition');
        continue;
    }
    if (/(?:^|\/)(?:main(?:_RO)?|.*_RO)\.md$/i.test(path)) findings.push(path+': use the same canonical filename in both branches');
    const before=enShapes.get(path), after=roShapes.get(path);
    if (before.openFence || after.openFence) findings.push(path+': unclosed code fence');
    if (before.prose === after.prose || !/[ăâîșț]/i.test(after.prose)) findings.push(path+': missing Romanian narrative');
    for (const [label, a, b] of [
        ['headings, lists, tables, disclosures and paragraph structure',before.shape,after.shape],
        ['commands and Mermaid topology',before.code,after.code],
        ['link targets',editionLinks(before.prose),editionLinks(after.prose)],
        ['stable anchors',anchors(before.prose),anchors(after.prose)],
        ['inline code',inline(before.prose),inline(after.prose)],
        ['technical literals',technicalLiterals(before.prose),technicalLiterals(after.prose)],
    ]) if (JSON.stringify(a)!==JSON.stringify(b)) findings.push(path+': different '+label);
    for (const finding of absentTargets(path,before.prose,en.entries,enShapes)) findings.push(enRef+':'+path+': '+finding);
    for (const finding of absentTargets(path,after.prose,ro.entries,roShapes)) findings.push(roRef+':'+path+': '+finding);
}
const drift = git('diff','--name-only',enRef,roRef,'--').split(/\r?\n/)
    .filter(path=>path && path!==languagePolicy && !en.markdown.has(path));
for (const path of drift) findings.push(path+': unexpected difference outside documentation and language policy');
if (findings.length) {
    console.error(findings.join('\n'));
    process.exitCode = 1;
} else {
    const readmes=[...en.markdown.keys()].filter(path=>/(?:^|\/)README[^/]*\.md$/i.test(path)).length;
    console.log(`Verified ${en.markdown.size} paired Markdown documents, including ${readmes} READMEs.`);
}
