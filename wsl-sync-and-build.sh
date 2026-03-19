#!/bin/bash
set -e

WSL_PROJECT="/root/projects/map-arts"
WIN_PROJECT="/mnt/c/Users/almeida/AndroidStudioProjects/map-arts"
SDK_DIR="/opt/android-sdk"
JAVA_HOME_DIR="/usr/lib/jvm/java-17-openjdk-amd64"

echo "=== [1/5] Sincronizando fontes Windows -> WSL ==="
cp -r "$WIN_PROJECT/app/src" "$WSL_PROJECT/app/"
cp "$WIN_PROJECT/app/build.gradle" "$WSL_PROJECT/app/build.gradle"
cp "$WIN_PROJECT/app/google-services.json" "$WSL_PROJECT/app/google-services.json"
cp "$WIN_PROJECT/build.gradle" "$WSL_PROJECT/build.gradle"
cp "$WIN_PROJECT/settings.gradle" "$WSL_PROJECT/settings.gradle"
cp "$WIN_PROJECT/gradle/wrapper/gradle-wrapper.properties" "$WSL_PROJECT/gradle/wrapper/gradle-wrapper.properties"

echo "=== [2/5] Ajustando paths para Linux ==="
sed -i "s|sdk.dir=.*|sdk.dir=$SDK_DIR|" "$WSL_PROJECT/local.properties"
sed -i "s|org.gradle.java.home=.*|org.gradle.java.home=$JAVA_HOME_DIR|" "$WSL_PROJECT/gradle.properties"

echo "=== [3/5] Garantindo permissoes ==="
chmod +x "$WSL_PROJECT/gradlew"
sed -i 's/\r$//' "$WSL_PROJECT/gradlew"

echo "=== [4/5] Compilando ==="
export JAVA_HOME="$JAVA_HOME_DIR"
export ANDROID_HOME="$SDK_DIR"
cd "$WSL_PROJECT"

TASK="${1:-assembleDebug}"
./gradlew $TASK --no-daemon

echo "=== [5/5] Copiando APK para Windows ==="
if [ -f "$WSL_PROJECT/app/build/outputs/apk/debug/app-debug.apk" ]; then
    cp "$WSL_PROJECT/app/build/outputs/apk/debug/app-debug.apk" "$WIN_PROJECT/app-debug.apk"
    echo "APK copiado para: C:\\Users\\almeida\\AndroidStudioProjects\\map-arts\\app-debug.apk"
fi

echo "=== BUILD CONCLUIDO ==="

