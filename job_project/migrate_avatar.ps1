# Avatar Directory Migration Script
# Migrate from D:\job\avatar to D:\job\job_project\avatar

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Avatar Directory Migration Tool" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$sourceDir = "D:\job\avatar"
$targetDir = "D:\job\job_project\avatar"

# Check if source directory exists
if (-Not (Test-Path $sourceDir)) {
    Write-Host "[X] Source directory not found: $sourceDir" -ForegroundColor Red
    Write-Host "    If avatars are already in project directory, no migration needed." -ForegroundColor Yellow
    Write-Host ""
    Read-Host "Press Enter to exit"
    exit
}

Write-Host "Source: $sourceDir" -ForegroundColor Green
Write-Host "Target: $targetDir" -ForegroundColor Green
Write-Host ""

# Count files
$files = Get-ChildItem -Path $sourceDir -File -ErrorAction SilentlyContinue
$fileCount = $files.Count

if ($fileCount -eq 0) {
    Write-Host "No files found in source directory. Skip migration." -ForegroundColor Yellow
    Write-Host ""
    Read-Host "Press Enter to exit"
    exit
}

Write-Host "Found $fileCount files to migrate" -ForegroundColor Yellow
Write-Host ""

# Show file list
Write-Host "File List:" -ForegroundColor Cyan
$files | Select-Object -First 10 | ForEach-Object {
    $sizeKB = [math]::Round($_.Length / 1KB, 2)
    Write-Host "  - $($_.Name) ($sizeKB KB)"
}

if ($fileCount -gt 10) {
    Write-Host "  ... and $($fileCount - 10) more files" -ForegroundColor Gray
}
Write-Host ""

# Confirm operation
$confirm = Read-Host "Confirm migration? (Y to continue, any other key to cancel)"

if ($confirm -ne 'Y' -and $confirm -ne 'y') {
    Write-Host "Migration cancelled." -ForegroundColor Yellow
    exit
}

Write-Host ""
Write-Host "Starting migration..." -ForegroundColor Cyan

# Create target directory
if (-Not (Test-Path $targetDir)) {
    New-Item -ItemType Directory -Path $targetDir -Force | Out-Null
    Write-Host "[OK] Created target directory: $targetDir" -ForegroundColor Green
}

# Copy files
$successCount = 0
$failCount = 0

foreach ($file in $files) {
    try {
        $targetFile = Join-Path $targetDir $file.Name
        Copy-Item -Path $file.FullName -Destination $targetFile -Force
        $successCount++
        Write-Host "[OK] Copied: $($file.Name)" -ForegroundColor Green
    } catch {
        $failCount++
        Write-Host "[FAIL] $($file.Name) - $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Migration Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Success: $successCount files" -ForegroundColor Green
if ($failCount -gt 0) {
    Write-Host "Failed: $failCount files" -ForegroundColor Red
} else {
    Write-Host "Failed: 0 files" -ForegroundColor Gray
}
Write-Host ""

# Ask to delete source directory
if ($successCount -gt 0 -and $failCount -eq 0) {
    Write-Host "All files successfully copied to project directory." -ForegroundColor Green
    $deleteConfirm = Read-Host "Delete original directory $sourceDir? (Y to delete, any other key to keep)"
    
    if ($deleteConfirm -eq 'Y' -or $deleteConfirm -eq 'y') {
        try {
            Remove-Item -Path $sourceDir -Recurse -Force
            Write-Host "[OK] Original directory deleted" -ForegroundColor Green
        } catch {
            Write-Host "[FAIL] Delete failed: $($_.Exception.Message)" -ForegroundColor Red
            Write-Host "Please manually delete: $sourceDir" -ForegroundColor Yellow
        }
    } else {
        Write-Host "Keeping original directory: $sourceDir" -ForegroundColor Yellow
    }
} else {
    Write-Host "Please check failed files. Original directory kept." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Next Steps:" -ForegroundColor Cyan
Write-Host "1. Restart backend service" -ForegroundColor White
Write-Host "2. Check startup log for path: 'Avatar path configured: D:\job\job_project\avatar'" -ForegroundColor White
Write-Host "3. Visit profile page and verify avatars display correctly" -ForegroundColor White
Write-Host ""

Read-Host "Press Enter to exit"
