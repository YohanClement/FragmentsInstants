// Fabrique le paquet du système sur lequel il tourne (jpackage ne sait pas faire autrement).
//   node packaging/build.mjs          résultat dans packaging/out/
//   --skip-npm                        ne relance pas "npm ci"
import { spawnSync } from 'node:child_process';
import { cpSync, existsSync, mkdirSync, rmSync, chmodSync } from 'node:fs';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const VERSION = '1.0.0';
const NAME = 'FragmentsInstants';
const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const path = (...parts) => join(root, ...parts);
const out = path('packaging', 'out');
const os = { win32: 'windows', linux: 'linux', darwin: 'mac' }[process.platform];
const arch = process.arch; // x64 ou arm64
const javaBin = (tool) => (process.env.JAVA_HOME ? join(process.env.JAVA_HOME, 'bin', tool) : tool);

function run(command, args, { cwd = root, shell = false } = {}) {
  console.log(`\n> ${command} ${args.join(' ')}`);
  const { status, error } = spawnSync(command, args, { cwd, shell, stdio: 'inherit' });
  if (error || status !== 0) {
    console.error(`Échec : ${command}`, error ?? `(code ${status})`);
    process.exit(1);
  }
}

// 1. Les pages Angular
const windows = os === 'windows';
const frontend = { cwd: path('frontend'), shell: windows }; // npm et npx sont des .cmd sous Windows
if (!process.argv.includes('--skip-npm')) run('npm', ['ci'], frontend);
run('npx', ['ng', 'build', '--configuration', 'production,desktop', '--output-path', 'dist/desktop'], frontend);

// 2. Un seul .jar : le serveur et les pages
const maven = ['-q', '-Pdesktop', '-DskipTests', 'clean', 'package'];
if (windows) run('.\\mvnw.cmd', maven, { cwd: path('backend'), shell: true });
else run('sh', ['mvnw', ...maven], { cwd: path('backend') });

// 3. L'application, avec son propre Java
rmSync(out, { recursive: true, force: true });
const input = join(out, 'input');
mkdirSync(input, { recursive: true });
cpSync(path('backend', 'target-desktop', 'fragments-instants.jar'), join(input, 'fragments-instants.jar'));
const icon = path('packaging', 'icons', { windows: 'icon.ico', linux: 'icon.png', mac: 'icon.icns' }[os]);
run(javaBin('jpackage'), [
  '--type', 'app-image',
  '--name', NAME,
  '--app-version', VERSION,
  '--vendor', NAME,
  '--description', "Les Fragments d'Instants",
  '--icon', icon,
  '--input', input,
  '--main-jar', 'fragments-instants.jar',
  '--java-options', '-Dfile.encoding=UTF-8',
  '--java-options', '-Xmx512m',
  '--dest', join(out, 'app'),
  ...(os === 'mac' ? ['--mac-package-identifier', 'com.fragmentsinstants', '--mac-package-name', 'Fragments'] : []),
]);

// 4. Le fichier à envoyer
const file = (extension) => join(out, `${NAME}-${VERSION}-${os}-${arch}.${extension}`);
const app = join(out, 'app', NAME);
if (os === 'windows') {
  cpSync(path('packaging', 'windows', 'LISEZMOI.txt'), join(app, 'LISEZMOI.txt'));
  const tar = join(process.env.SystemRoot, 'System32', 'tar.exe');
  run(tar, ['-a', '-cf', file('zip'), '-C', join(out, 'app'), NAME]);
} else if (os === 'linux') {
  for (const extra of ['LISEZMOI.txt', 'ajouter-au-menu.sh']) {
    cpSync(path('packaging', 'linux', extra), join(app, extra));
  }
  chmodSync(join(app, 'ajouter-au-menu.sh'), 0o755);
  run('tar', ['-czf', file('tar.gz'), '-C', join(out, 'app'), NAME]);
} else {
  run(javaBin('jpackage'), [
    '--type', 'dmg', '--name', NAME, '--app-version', VERSION,
    '--app-image', `${app}.app`, '--dest', join(out, 'dmg'),
  ]);
  cpSync(join(out, 'dmg', `${NAME}-${VERSION}.dmg`), file('dmg'));
}
if (!existsSync(file({ windows: 'zip', linux: 'tar.gz', mac: 'dmg' }[os]))) process.exit(1);
console.log('\nPaquet prêt dans packaging/out/');
