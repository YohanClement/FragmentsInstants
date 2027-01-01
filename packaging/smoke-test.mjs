// Lance l'application empaquetée comme chez quelqu'un qui n'a ni Java ni Node, et vérifie l'essentiel.
//   node packaging/smoke-test.mjs [chemin de l'application, ou du .jar pour l'essayer avec ton Java]
// Les données vont dans un dossier temporaire : jamais dans celles de l'utilisatrice.
import { spawn, spawnSync } from 'node:child_process';
import { mkdtempSync, readFileSync, existsSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const out = join(dirname(fileURLToPath(import.meta.url)), 'out', 'app');
const program = process.argv[2] ?? join(out, {
  win32: 'FragmentsInstants/FragmentsInstants.exe',
  linux: 'FragmentsInstants/bin/FragmentsInstants',
  darwin: 'FragmentsInstants.app/Contents/MacOS/FragmentsInstants',
}[process.platform]);
const isJar = program.endsWith('.jar');
const command = isJar ? join(process.env.JAVA_HOME, 'bin', 'java') : program;
const options = isJar ? ['-jar', program] : [];
const data = mkdtempSync(join(tmpdir(), 'fragments é '));
const env = { FRAGMENTS_DATA: data, FRAGMENTS_NO_UI: '1' };
for (const name of ['SystemRoot', 'TEMP', 'TMP', 'USERPROFILE', 'HOME', 'APPDATA', 'LOCALAPPDATA']) {
  if (process.env[name]) env[name] = process.env[name];
}
if (process.platform === 'linux') env.LANG = 'C.UTF-8'; // comme sur un vrai bureau, pour les accents
env.PATH = process.platform === 'win32' ? join(process.env.SystemRoot, 'System32') : '/usr/bin:/bin';

// Sur GitHub, rend la raison d'un échec visible sur la page de l'exécution.
const annotate = (text) => {
  if (process.env.GITHUB_ACTIONS) console.log(`::error::${text.replace(/%/g, '%25').replace(/\r?\n/g, '%0A')}`);
};
const pause = (ms) => new Promise((done) => setTimeout(done, ms));
let failures = 0;
const check = (name, ok, detail = '') => {
  console.log(`${ok ? 'OK    ' : 'ÉCHEC '} ${name}${ok ? '' : ` ${detail}`}`);
  if (!ok) {
    failures++;
    annotate(`${name} ${detail}`);
  }
};

let output = '';
async function start() {
  const began = Date.now();
  const child = spawn(command, options, { env, stdio: ['ignore', 'pipe', 'pipe'] });
  for (const stream of [child.stdout, child.stderr]) stream.on('data', (text) => (output += text));
  const ended = new Promise((done) => child.on('exit', done));
  child.on('error', (error) => console.error(error));
  const portFile = join(data, 'port.txt');
  rmSync(portFile, { force: true });
  while (!existsSync(portFile) && Date.now() - began < 90_000) await pause(200);
  if (!existsSync(portFile)) throw new Error("l'application n'a pas démarré");
  await pause(200);
  return { child, ended, seconds: (Date.now() - began) / 1000, url: `http://127.0.0.1:${readFileSync(portFile, 'utf8').trim()}` };
}
// Sous Windows, le .exe lance un deuxième programme qui fait le travail : il faut arrêter les deux.
function kill(child) {
  if (process.platform === 'win32') spawnSync('taskkill', ['/F', '/T', '/PID', String(child.pid)]);
  else child.kill();
}
function processes() {
  if (process.platform !== 'win32') return '';
  const query = "Get-CimInstance Win32_Process -Filter \"Name='FragmentsInstants.exe'\" | ForEach-Object { '{0} parent {1} fils d''exécution {2}' -f $_.ProcessId, $_.ParentProcessId, $_.ThreadCount }";
  return spawnSync('powershell', ['-NoProfile', '-Command', query], { encoding: 'utf8' }).stdout;
}
async function stop({ child, ended }) {
  kill(child);
  await ended;
  await pause(1000);
}

let app;
try {
  app = await start();
  console.log(`Démarrage en ${app.seconds.toFixed(1)} s sur ${app.url}`);
  const get = (path) => fetch(app.url + path);
  const json = { 'content-type': 'application/json' };

  const home = await (await get('/')).text();
  check('la page principale', home.includes('<app-root'));
  const script = home.match(/src="(main-[^"]+\.js)"/)?.[1];
  const js = await get(`/${script}`);
  check('le JavaScript', js.ok && js.headers.get('content-type').includes('javascript'));
  check('recharger /tasks ouvre la page', (await (await get('/tasks')).text()).includes('<app-root'));
  check('recharger /tasks/1/edit ouvre la page', (await (await get('/tasks/1/edit')).text()).includes('<app-root'));
  check('un fichier inconnu reste une erreur 404', (await get('/absent.js')).status === 404);
  check("une adresse d'API inconnue reste une erreur 404", (await get('/api/absent')).status === 404);
  check('la base commence vide', (await (await get('/api/tasks?filter=all')).json()).length === 0);
  check('les 8 étiquettes de départ', (await (await get('/api/tags')).json()).length === 8);

  const created = await fetch(`${app.url}/api/tasks`, {
    method: 'POST',
    headers: { ...json, origin: app.url },
    body: JSON.stringify({ title: 'Été à la mer', estimatedMinutes: 80, tagIds: [] }),
  });
  check('créer une tâche', created.status === 201, `(${created.status})`);
  check('le tableau de bord', (await get('/api/dashboard/today')).ok);

  // Plusieurs fois : un blocage qui n'arrive que de temps en temps doit se voir.
  for (let turn = 1; turn <= 5; turn++) {
    const began = Date.now();
    const second = spawn(command, options, { env, stdio: 'ignore' });
    const code = await Promise.race([new Promise((done) => second.on('exit', done)), pause(30_000)]);
    const seconds = ((Date.now() - began) / 1000).toFixed(1);
    check(`une deuxième ouverture s'arrête d'elle-même (${turn}/5, ${seconds} s)`, code === 0, `(${code}) pid ${second.pid}, première ${app.child.pid}\n${code === 0 ? '' : processes()}`);
    if (code === undefined) kill(second);
  }

  await stop(app);
  app = await start();
  const tasks = await (await fetch(`${app.url}/api/tasks?filter=all`)).json();
  check('la tâche est toujours là après un redémarrage', tasks[0]?.title === 'Été à la mer');
} catch (error) {
  failures++;
  console.error('ÉCHEC ', error.message);
  console.error(output.slice(-6000));
  annotate(`${error.message}\n${output.slice(-3000)}`);
} finally {
  if (app) await stop(app).catch(() => {});
  rmSync(data, { recursive: true, force: true, maxRetries: 5, retryDelay: 500 });
}
console.log(failures ? `\n${failures} échec(s)` : '\nTout fonctionne');
process.exit(failures ? 1 : 0);
