# Build via WSL - script simplificado
# Uso:
#   .\build-wsl.ps1                  -> assembleDebug
#   .\build-wsl.ps1 -Install         -> assembleDebug + instalar no device/emulador
#   .\build-wsl.ps1 -Task "clean assembleDebug" -> clean + build
#   .\build-wsl.ps1 -Emulator        -> inicia o emulador, builda, instala e abre o app

param(
    [string]$Task = "assembleDebug",
    [switch]$Install,
    [switch]$Emulator
)

$adb = "C:\Users\almeida\AppData\Local\Android\Sdk\platform-tools\adb.exe"
$emulatorExe = "C:\Users\almeida\AppData\Local\Android\Sdk\emulator\emulator.exe"
$apk = "C:\Users\almeida\AndroidStudioProjects\map-arts\app-debug.apk"
$appPackage = "manoellribeiro.dev.martp"
$launcherActivity = "$appPackage/.scenes.gallery.GalleryActivity"
$avdName = "Medium_Phone_API_36.1"

# Se pediu emulador, liga ele e espera ficar pronto
if ($Emulator) {
    $Install = $true

    # Verifica se o emulador esta rodando E online
    $deviceLine = & $adb devices 2>$null | Select-String "emulator-"
    $isOnline = $deviceLine | Select-String "device$"

    if (-not $deviceLine) {
        Write-Host "=== Iniciando emulador ($avdName)... ===" -ForegroundColor Cyan
        Start-Process -FilePath $emulatorExe -ArgumentList "-avd", $avdName
    } elseif (-not $isOnline) {
        Write-Host "Emulador detectado mas offline/unauthorized. Reiniciando adb..." -ForegroundColor Yellow
        & $adb kill-server 2>$null
        Start-Sleep -Seconds 2
        & $adb start-server 2>$null
        Start-Sleep -Seconds 2
    } else {
        Write-Host "Emulador ja esta rodando e online." -ForegroundColor Green
    }

    if (-not $isOnline) {
        Write-Host "Aguardando emulador bootar..." -ForegroundColor Yellow
        & $adb wait-for-device 2>$null
        $retries = 0
        $booted = ""
        while ($booted -ne "1" -and $retries -lt 90) {
            Start-Sleep -Seconds 2
            try {
                $result = & $adb shell getprop sys.boot_completed 2>$null
                if ($result) { $booted = $result.ToString().Trim() }
            } catch {
                # device offline, keep waiting
            }
            $retries++
        }
        if ($booted -eq "1") {
            Write-Host "Emulador pronto!" -ForegroundColor Green
        } else {
            Write-Host "Timeout esperando emulador. Continuando mesmo assim..." -ForegroundColor Yellow
        }
    }
}

Write-Host "=== Build via WSL (Ubuntu-22.04) ===" -ForegroundColor Cyan

# Converter script para LF e rodar
wsl -d Ubuntu-22.04 -- bash -c "sed -i 's/\r$//' /mnt/c/Users/almeida/AndroidStudioProjects/map-arts/wsl-sync-and-build.sh && bash /mnt/c/Users/almeida/AndroidStudioProjects/map-arts/wsl-sync-and-build.sh $Task"

if ($LASTEXITCODE -ne 0) {
    Write-Host "BUILD FAILED!" -ForegroundColor Red
    exit 1
}

if ($Install) {
    Write-Host "=== Instalando APK... ===" -ForegroundColor Yellow

    # Tenta instalar com retry (adb protocol fault pode acontecer)
    $installOk = $false
    for ($attempt = 1; $attempt -le 3; $attempt++) {
        & $adb install -r $apk
        if ($LASTEXITCODE -eq 0) {
            $installOk = $true
            break
        }
        Write-Host "Tentativa $attempt falhou. Reiniciando adb e tentando novamente..." -ForegroundColor Yellow
        & $adb kill-server 2>$null
        Start-Sleep -Seconds 2
        & $adb start-server 2>$null
        Start-Sleep -Seconds 3
        & $adb wait-for-device 2>$null
        Start-Sleep -Seconds 2
    }

    if ($installOk) {
        Write-Host "Instalado com sucesso!" -ForegroundColor Green
        Write-Host "=== Abrindo app... ===" -ForegroundColor Yellow
        & $adb shell am start -n $launcherActivity
        Write-Host "App aberto!" -ForegroundColor Green
    } else {
        Write-Host "Falha na instalacao apos 3 tentativas. Dispositivo/emulador conectado?" -ForegroundColor Red
    }
}
