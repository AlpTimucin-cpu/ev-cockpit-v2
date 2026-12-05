$ErrorActionPreference="Stop"
$repoPath="$env:USERPROFILE\Documents\ev-cockpit-v2"
Set-Location $repoPath
$navFiles=Get-ChildItem -Path "$repoPath\app\src\main\kotlin\app\evcockpit\ui" -Recurse -Filter "*.kt" | ForEach-Object { $c=Get-Content $_.FullName -Raw; if($c -match 'when\s*\(' -and $c -match '->.*Screen\(\)'){ $_.FullName } }
$navFile=$navFiles|Select-Object -First 1
Write-Host "Navigasyon dosyası: $navFile"
if($navFile){
    $c=Get-Content $navFile -Raw
    if($c -notmatch 'import app\.evcockpit\.ui\.MolaTabScreen'){ $c=$c -replace '(^package app\.evcockpit\.ui)',"`$1`nimport app.evcockpit.ui.MolaTabScreen" }
    if($c -notmatch 'MolaTabScreen\(\)'){ $c=$c -replace '(else -> [^\n\(]+\(\))',"    3 -> MolaTabScreen()`n    $1" }
    if($c -notmatch 'Text\("Mola"\)'){ $c=$c -replace '(Button\(onClick = \{ selected = \d \}) \{ Text\(".*?"\) \})',"`$1`n                Button(onClick = { selected = 3 }) { Text("Mola") }" }
    Set-Content $navFile $c -Encoding UTF8
    git add .
    git commit -m "feat: Mola sekmesi navigasyona bağlandı"
    git push origin main
} else { Write-Host "Navigasyon dosyası bulunamadı!" -ForegroundColor Red }
