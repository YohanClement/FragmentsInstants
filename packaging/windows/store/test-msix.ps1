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
$steps = Join-Path $env:RUNNER_TEMP 'etapes.txt' # relu par paquets.yml si l'essai est interrompu

function Step($text) { Write-Output "--- $text"; Add-Content $steps "$(Get-Date -Format HH:mm:ss) $text" }
# Les commandes Appx n'existent vraiment que dans l'ancien PowerShell de Windows.
function Invoke-Appx($command) {
  $text = powershell.exe -NoProfile -NonInteractive -Command "`$ProgressPreference='SilentlyContinue'; `$ErrorActionPreference='Stop'; $command"
  if ($LASTEXITCODE) { throw "$command : $text" }
  return "$text".Trim()
}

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

# En cas d'échec : les programmes lancés, le port, le journal et ce que fait Java.
function Show-State($folder) {
  $lines = @(Get-CimInstance Win32_Process -Filter "Name='FragmentsInstants.exe'" |
    ForEach-Object { "$($_.ProcessId) parent $($_.ParentProcessId) session $($_.SessionId) $($_.ExecutablePath)" })
  $lines += netstat -ano | Select-String ':47615 '
  $log = Get-ChildItem $folder -Recurse -Filter fragments-instants.log -ErrorAction SilentlyContinue | Select-Object -First 1
  if ($log) { $lines += Get-Content $log.FullName -Tail 12 } else { $lines += "aucun journal dans $folder" }
  Write-Output "::error::État : $($lines -join '%0A')"
  foreach ($process in Get-Process FragmentsInstants -ErrorAction SilentlyContinue) {
    $stack = & "$env:JAVA_HOME/bin/jstack.exe" $process.Id 2>&1 | Out-String
    $at = $stack.IndexOf('"main"'); if ($at -lt 0) { $at = 0 }
    $part = $stack.Substring($at, [Math]::Min(3000, $stack.Length - $at))
    Write-Output "::error::Java $($process.Id) : $($part -replace '\r?\n', '%0A')"
  }
}
function Get-Window {
  for ($i = 0; $i -lt 15; $i++) {
    $found = Get-Process FragmentsInstants -ErrorAction SilentlyContinue | Where-Object MainWindowTitle -like 'Les Fragments*'
    if ($found) { return $found }
    Start-Sleep 1
  }
}

Step 'version .zip avec sa fenêtre'
Stop-App
$env:FRAGMENTS_DATA = Join-Path $env:RUNNER_TEMP 'zip-fenetre'
Start-Process "$out/app/FragmentsInstants/FragmentsInstants.exe"
$started = Wait-Api 20
Check 'le .zip démarre avec sa fenêtre : serveur' $started
Check 'le .zip démarre avec sa fenêtre : fenêtre' ($null -ne (Get-Window))
if (-not $started) { Show-State $env:FRAGMENTS_DATA }
Stop-App
Remove-Item Env:FRAGMENTS_DATA

Step 'certificat d''essai'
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

Step 'installation'
Invoke-Appx "Add-AppxPackage -Path '$copy'" | Out-Null
$family = Invoke-Appx "(Get-AppxPackage -Name '$($identity.name)').PackageFamilyName"
Check 'le paquet s''installe' ($family -ne '')
$launch = "shell:AppsFolder\$family!App"
$private = "$env:LOCALAPPDATA\Packages\$family"

Step 'premier démarrage'
Start-Process explorer.exe $launch
$started = Wait-Api 25
Check 'l''application démarre depuis le menu' $started
Step 'fenêtre'
Check 'la petite fenêtre s''affiche' ($null -ne (Get-Window))
if (-not $started) { Show-State $private; exit 1 }
Step 'pages et tâche'
$page = Invoke-WebRequest 'http://127.0.0.1:47615/tasks' -TimeoutSec 20
Check 'les pages s''affichent' ($page.Content -match '<app-root')

$body = [Text.Encoding]::UTF8.GetBytes('{"title":"Été à la mer","estimatedMinutes":80,"tagIds":[]}')
Invoke-RestMethod "$api/tasks" -Method Post -ContentType 'application/json' -Body $body -TimeoutSec 20 | Out-Null
Step 'arrêt et redémarrage'
Stop-App
Start-Process explorer.exe $launch
Check 'l''application redémarre' (Wait-Api 90)
$tasks = @(Invoke-RestMethod "$api/tasks?filter=all")
Check 'la tâche est toujours là' ($tasks[0].title -eq 'Été à la mer') ($tasks | ConvertTo-Json -Compress)
Stop-App

Step 'dossier des données'
$database = Get-ChildItem $private -Recurse -Filter fragments-instants.db -ErrorAction SilentlyContinue | Select-Object -First 1
$usual = Test-Path "$env:APPDATA\FragmentsInstants\fragments-instants.db"
$place = if ($database) { $database.FullName.Substring($private.Length) } else { 'aucune base privée' }
Write-Output "::notice::Données du Store : dossier privé = $place ; dossier habituel = $usual"
Check 'les données sont dans le dossier privé du Store' ($null -ne $database)

Step 'désinstallation'
Invoke-Appx "Get-AppxPackage -Name '$($identity.name)' | Remove-AppxPackage" | Out-Null
Start-Sleep 3
Check 'la désinstallation enlève l''application' ((Invoke-Appx "(Get-AppxPackage -Name '$($identity.name)').PackageFamilyName") -eq '')
Write-Output "::notice::Après désinstallation : données encore là = $(Test-Path $private)"
if ($script:failures) { exit 1 }
Write-Output 'Tout fonctionne'
