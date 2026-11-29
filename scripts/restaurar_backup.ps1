<#
.SYNOPSIS
    Restaura un archivo de respaldo lógico (.sql) en la base de datos MySQL 8.4
    alojada en Docker.
#>
[CmdletBinding()]
param (
    [Parameter(Mandatory = $true)]
    [ValidateNotNullOrEmpty()]
    [string]$ArchivoSql,

    [string]$ContainerName = 'mysql_container',
    [string]$DatabaseName  = 'control_proyectos_academicos',
    [string]$DbUser        = 'root',
    [string]$DbPassword    = 'rootpassword'
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

function Assert-ValidBackupFile {
    param (
        [Parameter(Mandatory = $true)]
        [string]$Path
    )

    if (-not (Test-Path -LiteralPath $Path -PathType Leaf)) {
        throw "El archivo SQL especificado no existe: $Path"
    }

    $fileInfo = Get-Item -LiteralPath $Path
    if ($fileInfo.Length -le 0) {
        throw "El archivo SQL especificado está vacío: $($fileInfo.FullName)"
    }

    return $fileInfo
}

function Invoke-MySqlRestoreFromFile {
    param (
        [Parameter(Mandatory = $true)][string]$Container,
        [Parameter(Mandatory = $true)][string]$User,
        [Parameter(Mandatory = $true)][string]$Password,
        [Parameter(Mandatory = $true)][string]$Database,
        [Parameter(Mandatory = $true)][string]$InputFilePath
    )

    $psi = New-Object System.Diagnostics.ProcessStartInfo
    $psi.FileName = 'docker'
    $psi.Arguments = "exec -i -e MYSQL_PWD=$Password $Container mysql --default-character-set=utf8mb4 -u$User $Database"
    $psi.UseShellExecute = $false
    $psi.RedirectStandardInput = $true
    $psi.RedirectStandardOutput = $true
    $psi.RedirectStandardError = $true
    $psi.CreateNoWindow = $true

    $process = New-Object System.Diagnostics.Process
    $process.StartInfo = $psi

    try {
        if (-not $process.Start()) {
            throw 'No se pudo iniciar el proceso docker para restaurar la base de datos.'
        }

        $stderrTask = $process.StandardError.ReadToEndAsync()
        $stdoutTask = $process.StandardOutput.ReadToEndAsync()

        $fileStream = [System.IO.File]::Open(
            $InputFilePath,
            [System.IO.FileMode]::Open,
            [System.IO.FileAccess]::Read,
            [System.IO.FileShare]::Read
        )
        try {
            $fileStream.CopyTo($process.StandardInput.BaseStream)
        }
        finally {
            $fileStream.Dispose()
            $process.StandardInput.Close()
        }

        $process.WaitForExit()
        $stderrContent = $stderrTask.GetAwaiter().GetResult()
        $null = $stdoutTask.GetAwaiter().GetResult()

        if ($process.ExitCode -ne 0) {
            throw "La restauración en MySQL falló con código $($process.ExitCode): $($stderrContent.Trim())"
        }
    }
    finally {
        $process.Dispose()
    }
}

# =============================================================================
# Ejecución principal
# =============================================================================
$backupFile = Assert-ValidBackupFile -Path $ArchivoSql

$stopwatch = [System.Diagnostics.Stopwatch]::StartNew()
Invoke-MySqlRestoreFromFile `
    -Container $ContainerName `
    -User $DbUser `
    -Password $DbPassword `
    -Database $DatabaseName `
    -InputFilePath $backupFile.FullName
$stopwatch.Stop()

$sizeKb = [Math]::Round($backupFile.Length / 1KB, 2)
Write-Host '====================================================================' -ForegroundColor Cyan
Write-Host '  RESTAURACIÓN MYSQL COMPLETADA EXITOSAMENTE (Universidad NUR - BD1)' -ForegroundColor Green
Write-Host '====================================================================' -ForegroundColor Cyan
Write-Host "  Base de datos destino : $DatabaseName ($ContainerName)"
Write-Host "  Archivo restaurado    : $($backupFile.FullName)"
Write-Host "  Tamaño                : $sizeKb KB ($($backupFile.Length) bytes)"
Write-Host "  Duración              : $($stopwatch.ElapsedMilliseconds) ms"
Write-Host '====================================================================' -ForegroundColor Cyan
