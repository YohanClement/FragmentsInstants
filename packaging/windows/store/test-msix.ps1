# Installe le paquet MSIX comme le ferait le Store, l'essaie, puis le désinstalle.
# RÉSERVÉ AUX MACHINES DE GITHUB : ce script ajoute un certificat d'essai à Windows et efface les
# données de l'application. Il refuse de tourner ailleurs.
$ErrorActionPreference = 'Stop'
trap { # rend la raison visible sur la page de GitHub
  Write-Output "::error::ligne $($_.InvocationInfo.ScriptLineNumber) : $("$_" -replace '\r?\n', ' ')"
  exit 1
}
if ($env:GITHUB_ACTIONS -ne 'true') { throw 'Cet essai ne se lance que sur GitHub.' }
$out = Resolve-Path "$PSScriptRoot/../../out"
$msix = Get-Item "$out/*-microsoft-store.msix"
$identity = Get-Content "$PSScriptRoot/identite.json" -Raw | ConvertFrom-Json
$api = 'http://127.0.0.1:47615/api'
$script:failures = 0

function Check($name, $ok, $detail = '') {
  if ($ok) { Write-Output "OK     $name" }
  else { $script:failures++; Write-Output "ÉCHEC  $name $detail"; Write-Output "::error::$name $detail" }
}
function Wait-Api($seconds) {
  for ($i = 0; $i -lt $seconds; $i++) {
    try { Invoke-RestMethod "$api/tags" -TimeoutSec 2 | Out-Null; return $true } catch { Start-Sleep 1 }
  }
  return $false
}
function Stop-App { Get-Process FragmentsInstants -ErrorAction SilentlyContinue | Stop-Process -Force; Start-Sleep 2 }

# Le Store signera le vrai paquet. Ici, on signe une copie avec un certificat d'essai.
$copy = Join-Path $env:RUNNER_TEMP 'essai.msix'
Copy-Item $msix $copy
$cert = New-SelfSignedCertificate -Type Custom -Subject $identity.publisher -KeyUsage DigitalSignature `
  -CertStoreLocation Cert:\CurrentUser\My -TextExtension @('2.5.29.37={text}1.3.6.1.5.5.7.3.3', '2.5.29.19={text}')
$public = Join-Path $env:RUNNER_TEMP 'essai.cer'
Export-Certificate -Cert $cert -FilePath $public | Out-Null
Import-Certificate -FilePath $public -CertStoreLocation Cert:\LocalMachine\TrustedPeople | Out-Null
$signtool = Get-ChildItem "${env:ProgramFiles(x86)}/Windows Kits/10/bin/10.*/x64/signtool.exe" | Select-Object -Last 1
& $signtool sign /fd SHA256 /sha1 $cert.Thumbprint $copy
if ($LASTEXITCODE) { throw 'La signature d''essai a échoué.' }

Import-Module Appx -UseWindowsPowerShell -WarningAction SilentlyContinue
Add-AppxPackage -Path $copy
$package = Get-AppxPackage -Name $identity.name
Check 'le paquet s''installe' ($null -ne $package)
$launch = "shell:AppsFolder\$($package.PackageFamilyName)!App"
$private = "$env:LOCALAPPDATA\Packages\$($package.PackageFamilyName)"

Start-Process explorer.exe $launch
Check 'l''application démarre depuis le menu' (Wait-Api 90)
$window = $null
for ($i = 0; $i -lt 15 -and -not $window; $i++) {
  $window = Get-Process FragmentsInstants | Where-Object MainWindowTitle -like 'Les Fragments*'; Start-Sleep 1
}
Check 'la petite fenêtre s''affiche' ($null -ne $window)
$page = Invoke-WebRequest 'http://127.0.0.1:47615/tasks'
Check 'les pages s''affichent' ($page.Content -match '<app-root')

$body = [Text.Encoding]::UTF8.GetBytes('{"title":"Été à la mer","estimatedMinutes":80,"tagIds":[]}')
Invoke-RestMethod "$api/tasks" -Method Post -ContentType 'application/json' -Body $body | Out-Null
Stop-App
Start-Process explorer.exe $launch
Check 'l''application redémarre' (Wait-Api 90)
$tasks = @(Invoke-RestMethod "$api/tasks?filter=all")
Check 'la tâche est toujours là' ($tasks[0].title -eq 'Été à la mer') ($tasks | ConvertTo-Json -Compress)
Stop-App

$database = Get-ChildItem $private -Recurse -Filter fragments-instants.db -ErrorAction SilentlyContinue | Select-Object -First 1
$usual = Test-Path "$env:APPDATA\FragmentsInstants\fragments-instants.db"
$place = if ($database) { $database.FullName.Substring($private.Length) } else { 'aucune base privée' }
Write-Output "::notice::Données du Store : dossier privé = $place ; dossier habituel = $usual"
Check 'les données sont dans le dossier privé du Store' ($null -ne $database)

Remove-AppxPackage -Package $package.PackageFullName
Start-Sleep 3
Check 'la désinstallation enlève l''application' ($null -eq (Get-AppxPackage -Name $identity.name))
Write-Output "::notice::Après désinstallation : données encore là = $(Test-Path $private)"
if ($script:failures) { exit 1 }
Write-Output 'Tout fonctionne'
