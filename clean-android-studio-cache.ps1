# Clean Android Studio Cache - Windows PowerShell Script
# This script removes all Android Studio cache and IDE configuration
# helping to fix common issues like disabled Run button

Write-Output "================================"
Write-Output "Android Studio Cache Cleaner"
Write-Output "================================"
Write-Output ""

# Step 1: Close Android Studio
Write-Output "❌ Please close Android Studio completely before continuing"
Write-Output "Press Enter when done..."
Read-Host

Write-Output ""
Write-Output "🧹 Cleaning cache..."
Write-Output ""

# Step 2: Remove Android Studio cache
$asPath = "$env:USERPROFILE\AppData\Local\JetBrains"
if (Test-Path $asPath) {
    Write-Output "Cleaning: $asPath"
    Get-ChildItem -Path $asPath -Filter "AndroidStudio*" -Directory | ForEach-Object {
        Write-Output "  Removing: $($_.Name)"
        Remove-Item -Recurse -Force $_.FullName -ErrorAction SilentlyContinue
    }
} else {
    Write-Output "⚠️  JetBrains folder not found (might be OK)"
}

# Step 3: Remove project-specific .idea folder
$ideaPath = "C:\Users\almeida\AndroidStudioProjects\map-arts\.idea"
if (Test-Path $ideaPath) {
    Write-Output "Removing: .idea folder"
    Remove-Item -Recurse -Force $ideaPath -ErrorAction SilentlyContinue
} else {
    Write-Output ".idea folder already removed"
}

# Step 4: Remove .gradle folder
$gradlePath = "C:\Users\almeida\AndroidStudioProjects\map-arts\.gradle"
if (Test-Path $gradlePath) {
    Write-Output "Removing: .gradle folder"
    Remove-Item -Recurse -Force $gradlePath -ErrorAction SilentlyContinue
}

# Step 5: Remove build folders
$buildPaths = @(
    "C:\Users\almeida\AndroidStudioProjects\map-arts\build",
    "C:\Users\almeida\AndroidStudioProjects\map-arts\app\build"
)

foreach ($path in $buildPaths) {
    if (Test-Path $path) {
        Write-Output "Removing: build folder"
        Remove-Item -Recurse -Force $path -ErrorAction SilentlyContinue
    }
}

Write-Output ""
Write-Output "✅ Cache cleaning complete!"
Write-Output ""
Write-Output "Next steps:"
Write-Output "1. Open Android Studio"
Write-Output "2. File → Open → C:\Users\almeida\AndroidStudioProjects\map-arts"
Write-Output "3. Wait for Gradle Sync (click 'Sync Now' if prompted)"
Write-Output "4. Click Run (Shift+F10)"
Write-Output ""
Write-Output "Press Enter to exit..."
Read-Host

