# 🚀 Local Setup - Running the `new_ui` Branch

## ✅ Current Configuration

The migration from **Mapbox to MapTiler/MapLibre** has been completed and committed.

### Branches and Commits
- **Current Branch**: `new_ui`
- **Migration Commit**: `cdc6afa` - "feat: migrate map provider from Mapbox to MapTiler/MapLibre"
- **API Key Configured**: `MAPTILER_API_KEY` in `local.properties`

### ✅ What's Already Done
- ✅ Migration of `MapboxApiService` → `MaplibreApiService`
- ✅ Dependency Injection updates (`NetworkModule`, `ViewModelModule`)
- ✅ Unit tests updated
- ✅ Documentation updated (README.md)
- ✅ Gradle properties optimized for Windows
- ✅ Build configuration for `MAPTILER_API_KEY`

---

## 🎯 How to Run on Simulator

### Option 1: Android Studio (Recommended - More Stable)

1. **Open the Project**
   ```
   File → Open → C:\Users\almeida\AndroidStudioProjects\map-arts
   ```

2. **Wait for Gradle Sync**
   - Android Studio will sync dependencies automatically
   - Most Gradle cache issues are handled automatically by the IDE

3. **Configure an Emulator (or connect a device)**
   - Click on `AVD Manager` (top menu)
   - Create a new emulator or select an existing one
   - Start the emulator

4. **Click "Run" (Shift+F10)**
   - Select the emulator/device
   - The app will be installed and run automatically
   - You'll see the new `new_ui` visual in action!

### Option 2: Terminal (If needed)
```powershell
Set-Location "C:\Users\almeida\AndroidStudioProjects\map-arts"
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat :app:installDebug --no-daemon
```

---

## 🔑 Required Configuration

### `local.properties` (already configured)
```properties
MAPTILER_API_KEY=7JPIBLM72YSpzs7BgOAv
```
✅ Already configured at `C:\Users\almeida\AndroidStudioProjects\map-arts\local.properties`

### `gradle.properties` (Optimized for Windows)
```properties
org.gradle.vfs.watch=false
org.gradle.daemon=false
org.gradle.caching=false
org.gradle.parallel=false
org.gradle.workers.max=1
android.suppressUnsupportedCompileSdk=36
```
✅ Already configured to prevent file locking issues on Windows

---

## 📱 Validate the New Visual

When the app runs, you should see:
- ✅ New UI with Jetpack Compose
- ✅ MapTiler integration for static maps
- ✅ Geolocation working
- ✅ Arts being generated with the new reactive engine

---

## 🐛 Troubleshooting

### Issue: "Could not move temporary workspace"
- This is a known bug in Gradle 8.x on Windows
- **Solution**: Use Android Studio IDE (it automatically handles this)
- If it persists: clear `~/.gradle/caches` and try again in the IDE

### Issue: API Key not working
- Verify that `MAPTILER_API_KEY` is in `local.properties`
- Confirm the value doesn't have extra quotes

### Issue: App can't find MapTiler
- Verify internet connection is available in the emulator
- Check the app with `Logcat` (View → Tool Windows → Logcat)

---

## 📝 Next Steps

After seeing the app running:
1. Test geolocation flows
2. Capture screenshots of the new visual
3. Commit any improvements/adjustments if needed
4. Prepare for merge/release

---

**Status**: ✅ Ready to Run  
**Date**: 2026-03-19  
**Branch**: `new_ui`  
**API Provider**: MapTiler/MapLibre


