# Android Studio Quick Configuration - map-arts new_ui

## 🎯 STEP-BY-STEP SETUP IN ANDROID STUDIO

### Step 1: Open Project
```
File → Open → C:\Users\almeida\AndroidStudioProjects\map-arts
```

### Step 2: Wait for Gradle Sync (Important!)
- Android Studio will show a prompt to sync Gradle
- Click "Sync Now" and wait for it to complete
- This may take 1-2 minutes the first time

### Step 3: Select Emulator/Device
- Click the device selector dropdown (next to Run button in top toolbar)
- Either:
  - Create a new emulator (AVD Manager → Create Device)
  - OR connect a physical Android device via USB
- Select it as your target device

### Step 4: Click Run!
- Click the green **Run** button (Shift+F10)
- Or go to: Run → Run 'app'
- The "app (Run)" configuration should be pre-selected
- Wait for the build and deployment (may take 1-3 minutes first time)

---

## ⚙️ IDE Settings (Auto-Configured, but verify if needed):

### File → Settings → Build, Execution, Deployment → Gradle
- ✅ Gradle JVM: `Use JAVA_HOME from Android Studio bundled JBR`
- ✅ Gradle user home: Leave default
- ✅ Use offline work: OFF
- ✅ Run tests with Gradle: ON

### File → Settings → Build, Execution, Deployment → Compiler
- ✅ Save as you type: OFF
- ✅ Use external build: ON

### File → Settings → Editor → General
- ✅ Reformat code on save: OFF (optional)
- ✅ Auto-reformat: OFF (optional)

---

## 🚀 What You'll See When Running

1. **Gradle Sync** - building dependencies
2. **Kotlin Compilation** - compiling source code
3. **APK Assembly** - building the app package
4. **Deploy** - installing on emulator/device
5. **Launch** - app opens automatically

---

## ❌ If You See Errors

### Error: "Could not move temporary workspace"
- This is a known Windows Gradle issue (already mitigated in gradle.properties)
- **Solution**: Just run again - usually works on second attempt

### Error: "JAVA_HOME not set"
- Android Studio should handle this automatically
- If error persists:
  ```
  File → Settings → Build, Execution, Deployment → Gradle
  → Gradle JVM → Select "Use JAVA_HOME from Android Studio"
  ```

### Error: "Emulator not responding"
- Kill and restart the emulator via AVD Manager
- Or connect a physical device instead

### Build hangs on "Gradle Sync"
- Click "Stop" button to cancel
- File → Sync Now (to retry)
- If still hangs, restart Android Studio

---

## 📱 After App Launches

- ✅ You should see the new `new_ui` visual (Jetpack Compose based)
- ✅ Grant location permission when prompted
- ✅ The app will generate map arts using MapTiler API
- ✅ Try taking screenshots of the new design!

---

## 💾 Files Modified for IDE Integration

- `.idea/runConfigurations/app.xml` - Pre-configured Run configuration
- `.idea/gradle.xml` - Gradle IDE settings
- `gradle.properties` - Project Gradle settings (already optimized for Windows)
- `local.properties` - API key configuration (MAPTILER_API_KEY)

---

**Status**: ✅ All set! Just click Run.  
**Branch**: `new_ui`  
**API Provider**: MapTiler/MapLibre

