$ErrorActionPreference = "Stop"

$root = $PSScriptRoot
$outMain = Join-Path $root "out\main"
$outTest = Join-Path $root "out\test"
$libGlob = Join-Path $root "lib\*"

New-Item -ItemType Directory -Force -Path $outMain | Out-Null
New-Item -ItemType Directory -Force -Path $outTest | Out-Null

$mainSources = Get-ChildItem -Path (Join-Path $root "src\main\java") -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
if ($mainSources.Count -eq 0) {
    throw "No se encontraron archivos fuente en src\main\java"
}

Write-Host "Compilando codigo principal ($($mainSources.Count) archivos)..." -ForegroundColor Cyan
javac -encoding UTF-8 -cp $libGlob -d $outMain $mainSources

if (Test-Path (Join-Path $root "resources")) {
    Copy-Item -Path (Join-Path $root "resources\*") -Destination $outMain -Recurse -Force
}

$testRoot = Join-Path $root "src\test\java"
if (Test-Path $testRoot) {
    $testSources = Get-ChildItem -Path $testRoot -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
    if ($testSources.Count -gt 0) {
        Write-Host "Compilando pruebas ($($testSources.Count) archivos)..." -ForegroundColor Cyan
        javac -encoding UTF-8 -cp "$outMain;$libGlob" -d $outTest $testSources
    }
}

Write-Host "Compilacion finalizada correctamente." -ForegroundColor Green
