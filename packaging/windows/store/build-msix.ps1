# Fabrique le paquet MSIX du Microsoft Store, à partir de l'application faite par build.mjs.
#   pwsh packaging/windows/store/build-msix.ps1
# Il faut le kit de développement de Windows : il est déjà sur les machines de GitHub.
# Le paquet n'est pas signé : c'est le Store qui le signe.
$ErrorActionPreference = 'Stop'
$here = $PSScriptRoot
$packaging = Resolve-Path "$here/../.."
$out = "$packaging/out"
$layout = "$out/msix"

$kit = Get-ChildItem "${env:ProgramFiles(x86)}/Windows Kits/10/bin/10.*/x64/makeappx.exe" |
  Sort-Object { [version]$_.Directory.Parent.Name } | Select-Object -Last 1
if (-not $kit) { throw 'Kit de développement de Windows introuvable (makeappx.exe).' }
$bin = $kit.DirectoryName

if ((Get-Content "$packaging/build.mjs" -Raw) -notmatch "const VERSION = '(\d+\.\d+\.\d+)'") { throw 'Version introuvable dans build.mjs.' }
$version = $Matches[1]
$identity = Get-Content "$here/identite.json" -Raw | ConvertFrom-Json
if (($identity | ConvertTo-Json) -match 'A-REMPLACER') {
  Write-Output "::warning::identite.json contient encore des valeurs d'essai : ce paquet ne peut pas être envoyé au Store."
}

if (Test-Path $layout) { Remove-Item $layout -Recurse -Force }
Copy-Item "$out/app/FragmentsInstants" $layout -Recurse
Remove-Item "$layout/LISEZMOI.txt" -ErrorAction SilentlyContinue # il parle du .zip

# Windows redirige le dossier temporaire des applications du Store, et Java n'arrive plus à y créer la
# connexion interne dont le serveur a besoin ("Unable to establish loopback connection"). Avec un dossier
# qui n'existe pas, Java utilise à la place une connexion locale ordinaire.
$settings = "$layout/app/FragmentsInstants.cfg"
$text = (Get-Content $settings -Raw).TrimEnd()
if ($text -notmatch '\[JavaOptions\]') { throw 'Section [JavaOptions] introuvable.' }
$text = $text.Replace('[JavaOptions]', "[JavaOptions]`r`njava-options=-Djdk.net.unixdomain.tmpdir=`$APPDIR\dossier-absent")
Set-Content $settings $text -Encoding utf8NoBOM
Copy-Item "$here/Assets" "$layout/Assets" -Recurse

$escape = { param($text) [System.Security.SecurityElement]::Escape($text) }
$manifest = (Get-Content "$here/AppxManifest.xml" -Raw).
  Replace('@NAME@', (& $escape $identity.name)).
  Replace('@PUBLISHER@', (& $escape $identity.publisher)).
  Replace('@PUBLISHER_DISPLAY_NAME@', (& $escape $identity.publisherDisplayName)).
  Replace('@DISPLAY_NAME@', (& $escape $identity.displayName)).
  Replace('@VERSION@', $version)
Set-Content "$layout/AppxManifest.xml" $manifest -Encoding utf8

# L'index des images : sans lui, Windows ignore les tailles "scale-200" et "targetsize-…".
$config = "$out/priconfig.xml"
& "$bin/makepri.exe" createconfig /cf $config /dq fr-FR /o
if ($LASTEXITCODE) { throw 'makepri createconfig a échoué.' }
[xml]$xml = Get-Content $config -Raw
$split = $xml.SelectSingleNode('/resources/packaging')
if ($split) { [void]$split.ParentNode.RemoveChild($split); $xml.Save($config) } # un seul fichier d'index
& "$bin/makepri.exe" new /pr $layout /cf $config /mn "$layout/AppxManifest.xml" /of "$layout/resources.pri" /o
if ($LASTEXITCODE) { throw 'makepri new a échoué.' }

$msix = "$out/FragmentsInstants-$version-microsoft-store.msix"
& "$bin/makeappx.exe" pack /o /d $layout /p $msix | Select-Object -Last 3
if ($LASTEXITCODE) { throw 'makeappx a échoué.' }
Write-Output "Paquet prêt : $msix"
