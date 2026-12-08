New-Item -ItemType Directory -Force -Path "out" | Out-Null
$files = Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
javac -d out $files
if ($LASTEXITCODE -eq 0) {
    Write-Host "FloodLine Desktop App Compiled! Launching Window..." -ForegroundColor Green
    java -cp out floodline.ui.FloodLineDesktopApp
} else {
    Write-Host "Compilation Failed!" -ForegroundColor Red
}