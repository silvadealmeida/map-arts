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

    # Limpa adb para evitar conexoes stale
    Write-Host "=== Preparando adb... ===" -ForegroundColor Cyan
    & $adb kill-server 2>$null
    Start-Sleep -Seconds 1
    & $adb start-server 2>$null
    Start-Sleep -Seconds 1

    # Verifica se o emulador ja esta rodando e online
    $deviceLine = & $adb devices 2>$null | Select-String "emulator-.*device"

    if ($deviceLine) {
        Write-Host "Emulador ja esta rodando e online." -ForegroundColor Green
    } else {
        # Mata emulador zombie se existir
        $emulatorProc = Get-Process -Name "qemu-system*" -ErrorAction SilentlyContinue
        if ($emulatorProc) {
            Write-Host "Matando emulador zombie..." -ForegroundColor Yellow
            $emulatorProc | Stop-Process -Force
            Start-Sleep -Seconds 2
        }

        Write-Host "=== Iniciando emulador ($avdName)... ===" -ForegroundColor Cyan
        Start-Process -FilePath $emulatorExe -ArgumentList "-avd", $avdName, "-gpu", "auto", "-no-snapshot-load"

        # Espera o emulador aparecer no adb devices (ate 60s)
        Write-Host "Aguardando emulador conectar ao adb..." -ForegroundColor Yellow
        $found = $false
        for ($i = 0; $i -lt 30; $i++) {
            Start-Sleep -Seconds 2
            $devs = & $adb devices 2>$null | Select-String "emulator-"
            if ($devs) {
                $found = $true
                Write-Host "Emulador detectado no adb." -ForegroundColor Green
                break
            }
            Write-Host "  ...aguardando ($($i*2)s)" -ForegroundColor DarkGray
        }

        if (-not $found) {
            Write-Host "ERRO: Emulador nao apareceu no adb apos 60s. Abortando." -ForegroundColor Red
            exit 1
        }

        # Agora espera o boot completar
        Write-Host "Aguardando boot completo..." -ForegroundColor Yellow
        $booted = ""
        for ($i = 0; $i -lt 90; $i++) {
            Start-Sleep -Seconds 2
            try {
                $result = & $adb shell getprop sys.boot_completed 2>$null
                if ($result) { $booted = $result.ToString().Trim() }
            } catch { }
            if ($booted -eq "1") { break }
            if ($i % 5 -eq 0) {
                Write-Host "  ...bootando ($($i*2)s)" -ForegroundColor DarkGray
            }
        }

        if ($booted -eq "1") {
            Write-Host "Emulador pronto!" -ForegroundColor Green
            # Pequena pausa extra para UI estabilizar
            Start-Sleep -Seconds 3
        } else {
            Write-Host "Timeout esperando boot. Tentando continuar..." -ForegroundColor Yellow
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

    # Verifica que o emulador ainda esta la
    $devCheck = & $adb devices 2>$null | Select-String "emulator-.*device"
    if (-not $devCheck) {
        Write-Host "Emulador sumiu. Reiniciando adb..." -ForegroundColor Yellow
        & $adb kill-server 2>$null
        Start-Sleep -Seconds 2
        & $adb start-server 2>$null
        Start-Sleep -Seconds 3
    }

    # Tenta instalar com retry (adb protocol fault pode acontecer)
    $installOk = $false
    for ($attempt = 1; $attempt -le 3; $attempt++) {
        Write-Host "  Tentativa $attempt de 3..." -ForegroundColor DarkGray
        & $adb install -r $apk
        if ($LASTEXITCODE -eq 0) {
            $installOk = $true
            break
        }
        Write-Host "  Tentativa $attempt falhou. Reiniciando adb..." -ForegroundColor Yellow
        & $adb kill-server 2>$null
        Start-Sleep -Seconds 2
        & $adb start-server 2>$null
        Start-Sleep -Seconds 3
        # Espera device reaparecer
        for ($w = 0; $w -lt 10; $w++) {
            $d = & $adb devices 2>$null | Select-String "emulator-.*device"
            if ($d) { break }
            Start-Sleep -Seconds 2
        }
    }

    if ($installOk) {
        Write-Host "Instalado com sucesso!" -ForegroundColor Green
        Write-Host "=== Abrindo app... ===" -ForegroundColor Yellow
        & $adb shell am start -n $launcherActivity
        Write-Host "App aberto!" -ForegroundColor Green
    } else {
        Write-Host "Falha na instalacao apos 3 tentativas." -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "=== CONCLUIDO ===" -ForegroundColor Green
