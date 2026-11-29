$ErrorActionPreference = "Stop"

$root = $PSScriptRoot
& (Join-Path $root "build.ps1")

$classpath = "$(Join-Path $root 'out\main');$(Join-Path $root 'resources');$(Join-Path $root 'lib\*')"
Write-Host "Iniciando Sistema de Control de Proyectos Academicos (Java Swing)..." -ForegroundColor Green
java -cp $classpath edu.nur.proyectos.App
