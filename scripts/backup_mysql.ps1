<#
.SYNOPSIS
    Genera un respaldo lógico consistente (mysqldump) de la base de datos MySQL 8.4
    en Docker, aplica rotación automática (últimos 7 archivos) y registra el evento
    en la tabla log_acceso_consulta.
#>
[CmdletBinding()]
param (
    [string]$ContainerName = 'mysql_container',
    [string]$DatabaseName  = 'control_proyectos_academicos',
    [string]$DbUser        = 'root',
    [string]$DbPassword    = 'rootpassword',
    [ValidateRange(1, 365)]
    [int]$MaxBackups       = 7
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

function Resolve-BackupDirectory {
    param (
        [Parameter(Mandatory = $true)]
        [string]$ProjectRoot
    )

    $backupDir = Join-Path -Path $ProjectRoot -ChildPath 'backups'
    if (-not (Test-Path -LiteralPath $backupDir -PathType Container)) {
        New-Item -ItemType Directory -Path $backupDir -Force | Out-Null
    }
    return $backupDir
}

function Invoke-MySqlDumpToFile {
    param (
        [Parameter(Mandatory = $true)][string]$Container,
        [Parameter(Mandatory = $true)][string]$User,
        [Parameter(Mandatory = $true)][string]$Password,
        [Parameter(Mandatory = $true)][string]$Database,
        [Parameter(Mandatory = $true)][string]$OutputFilePath
    )

    $psi = New-Object System.Diagnostics.ProcessStartInfo
    $psi.FileName = 'docker'
    $psi.Arguments = "exec -e MYSQL_PWD=$Password $Container mysqldump --single-transaction --routines --triggers --events --default-character-set=utf8mb4 -u$User $Database"
    $psi.UseShellExecute = $false
    $psi.RedirectStandardOutput = $true
    $psi.RedirectStandardError = $true
    $psi.CreateNoWindow = $true

    $process = New-Object System.Diagnostics.Process
    $process.StartInfo = $psi

    try {
        if (-not $process.Start()) {
            throw 'No se pudo iniciar el proceso docker para ejecutar mysqldump.'
        }

        $stderrTask = $process.StandardError.ReadToEndAsync()

        $fileStream = [System.IO.File]::Open(
            $OutputFilePath,
            [System.IO.FileMode]::Create,
            [System.IO.FileAccess]::Write,
            [System.IO.FileShare]::None
        )
        try {
            $process.StandardOutput.BaseStream.CopyTo($fileStream)
        }
        finally {
            $fileStream.Dispose()
        }

        $process.WaitForExit()
        $stderrContent = $stderrTask.GetAwaiter().GetResult()

        if ($process.ExitCode -ne 0) {
            if (Test-Path -LiteralPath $OutputFilePath) {
                Remove-Item -LiteralPath $OutputFilePath -Force -ErrorAction SilentlyContinue
            }
            throw "mysqldump finalizó con código $($process.ExitCode): $($stderrContent.Trim())"
        }

        $fileInfo = Get-Item -LiteralPath $OutputFilePath
        if ($fileInfo.Length -le 0) {
            Remove-Item -LiteralPath $OutputFilePath -Force -ErrorAction SilentlyContinue
            throw 'El archivo de respaldo generado está vacío.'
        }

        return $fileInfo
    }
    finally {
        $process.Dispose()
    }
}

function Invoke-BackupRotation {
    param (
        [Parameter(Mandatory = $true)][string]$BackupDirectory,
        [Parameter(Mandatory = $true)][int]$RetentionLimit
    )

    $allBackups = @(
        Get-ChildItem -LiteralPath $BackupDirectory -Filter 'backup_nur_*.sql' -File |
            Sort-Object -Property LastWriteTime -Descending
    )

    $obsoleteBackups = @($allBackups | Select-Object -Skip $RetentionLimit)
    foreach ($oldBackup in $obsoleteBackups) {
        Remove-Item -LiteralPath $oldBackup.FullName -Force
    }

    return [PSCustomObject]@{
        RetainedCount = [Math]::Min($allBackups.Count, $RetentionLimit)
        DeletedCount  = $obsoleteBackups.Count
    }
}

function Register-BackupAuditLog {
    param (
        [Parameter(Mandatory = $true)][string]$Container,
        [Parameter(Mandatory = $true)][string]$User,
        [Parameter(Mandatory = $true)][string]$Password,
        [Parameter(Mandatory = $true)][string]$Database,
        [Parameter(Mandatory = $true)][string]$FileName,
        [Parameter(Mandatory = $true)][long]$SizeBytes,
        [Parameter(Mandatory = $true)][long]$DurationMs
    )

    $sizeKb = [Math]::Round($SizeBytes / 1KB, 2)
    $safeFileName = $FileName.Replace("'", "''")
    $detail = "Respaldo automatizado mysqldump: $safeFileName ($sizeKb KB)"

    $sql = @"
INSERT INTO log_acceso_consulta (
    id_usuario, usuario_app, tipo_evento, modulo, detalle_consulta, duracion_ms
) VALUES (
    (SELECT id_usuario FROM usuario_sistema WHERE username = 'coordinador' LIMIT 1),
    'backup_mysql.ps1',
    'BACKUP',
    'Respaldo MySQL',
    '$detail',
    $DurationMs
);
"@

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
            throw 'No se pudo iniciar docker exec mysql para registrar la bitácora.'
        }

        $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
        $sqlBytes = $utf8NoBom.GetBytes($sql)
        $process.StandardInput.BaseStream.Write($sqlBytes, 0, $sqlBytes.Length)
        $process.StandardInput.Close()

        $stderr = $process.StandardError.ReadToEnd()
        $process.WaitForExit()

        if ($process.ExitCode -ne 0) {
            throw "No se pudo insertar el evento BACKUP en log_acceso_consulta: $($stderr.Trim())"
        }
    }
    finally {
        $process.Dispose()
    }
}

# =============================================================================
# Ejecución principal
# =============================================================================
$projectRoot = Split-Path -Parent $PSScriptRoot
$backupDir   = Resolve-BackupDirectory -ProjectRoot $projectRoot
$timestamp   = Get-Date -Format 'yyyyMMdd_HHmmss'
$backupName  = "backup_nur_$timestamp.sql"
$backupPath  = Join-Path -Path $backupDir -ChildPath $backupName

$stopwatch = [System.Diagnostics.Stopwatch]::StartNew()
$backupFile = Invoke-MySqlDumpToFile `
    -Container $ContainerName `
    -User $DbUser `
    -Password $DbPassword `
    -Database $DatabaseName `
    -OutputFilePath $backupPath
$stopwatch.Stop()

$rotation = Invoke-BackupRotation -BackupDirectory $backupDir -RetentionLimit $MaxBackups

Register-BackupAuditLog `
    -Container $ContainerName `
    -User $DbUser `
    -Password $DbPassword `
    -Database $DatabaseName `
    -FileName $backupFile.Name `
    -SizeBytes $backupFile.Length `
    -DurationMs $stopwatch.ElapsedMilliseconds

$sizeKb = [Math]::Round($backupFile.Length / 1KB, 2)
Write-Host '====================================================================' -ForegroundColor Cyan
Write-Host '  RESPALDO MYSQL COMPLETADO EXITOSAMENTE (Universidad NUR - BD1)' -ForegroundColor Green
Write-Host '====================================================================' -ForegroundColor Cyan
Write-Host "  Base de datos      : $DatabaseName ($ContainerName)"
Write-Host "  Archivo generado   : $($backupFile.FullName)"
Write-Host "  Tamaño             : $sizeKb KB ($($backupFile.Length) bytes)"
Write-Host "  Duración           : $($stopwatch.ElapsedMilliseconds) ms"
Write-Host "  Rotación aplicada  : $($rotation.RetainedCount) retenidos | $($rotation.DeletedCount) eliminados (máx. $MaxBackups)"
Write-Host '  Bitácora           : Evento BACKUP registrado en log_acceso_consulta'
Write-Host '====================================================================' -ForegroundColor Cyan
