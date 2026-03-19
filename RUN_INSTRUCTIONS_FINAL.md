# 🚀 FINAL RUN INSTRUCTIONS - map-arts new_ui

## ⚠️ I deleted the `.idea` folder to fix the Run button issue

The `.idea` folder sometimes gets corrupted. Android Studio will regenerate it automatically.

---

## 👉 EXACT STEPS TO GET RUN WORKING:

### Step 1: Close Android Studio Completely
- Press Alt+F4 or close via File menu
- Wait 5 seconds to ensure it fully closes

### Step 2: Delete Android Studio Cache (Windows)
```powershell
Remove-Item -Recurse -Force "$env:USERPROFILE\AppData\Local\JetBrains\AndroidStudio*" -ErrorAction SilentlyContinue
```

Or manually:
- Navigate to: `C:\Users\almeida\AppData\Local\JetBrains\`
- Delete the `AndroidStudio2024.x` or similar folder (the studio version you're using)

### Step 3: Reopen Project in Android Studio
```
File → Open → C:\Users\almeida\AndroidStudioProjects\map-arts
```

### Step 4: Wait for Gradle Sync
- Android Studio will ask to sync Gradle
- Click "Sync Now"
- **Wait for it to complete** (1-2 minutes)
- You should see checkmarks ✅ next to build.gradle files

### Step 5: Check the Modules
- Look at Project Explorer (left side)
- Expand the tree to see:
  ```
  map-arts (project)
    ├── app (module) ← This should be visible
  ```
- If `app` module is not visible, right-click on project → "Open Module Settings"

### Step 6: Select Run Configuration
- In the top toolbar, find the dropdown that says "app" (next to Run button)
- If it's not there, click the dropdown and select "Edit Configurations"
- Look for "app" configuration or create new one:
  - Name: `app`
  - Type: Android App
  - Module: `app`
  - Click OK

### Step 7: NOW Click RUN! ✨
- Green play button (Shift+F10)
- Select your emulator/device
- Done! App launches 🎉

---

## 🆘 If Run Button is STILL Disabled:

### Try This Nuclear Option:
1. Close Android Studio
2. Delete these folders:
   ```
   C:\Users\almeida\AndroidStudioProjects\map-arts\.idea
   C:\Users\almeida\AndroidStudioProjects\map-arts\.gradle
   C:\Users\almeida\AndroidStudioProjects\map-arts\build
   C:\Users\almeida\AndroidStudioProjects\map-arts\app\build
   ```

3. Reopen Android Studio
4. File → Sync Now (or wait for automatic sync)
5. Try Run again

---

## ✅ Verification Checklist

Before clicking Run, verify:
- [ ] Gradle Sync is complete (no errors in Build tab)
- [ ] `app` module is visible in Project Explorer
- [ ] Run dropdown shows "app" configuration
- [ ] Device/Emulator is selected in device dropdown
- [ ] Run button is **GREEN** and not greyed out

---

## 📱 Expected Result

When you click Run:
1. ✅ Project builds (may take 2-5 minutes first time)
2. ✅ APK is created
3. ✅ App installs on emulator/device
4. ✅ map-arts app launches with new `new_ui` visual
5. ✅ You see Jetpack Compose UI with MapTiler maps

---

**Status**: Ready to Run (just need IDE cache cleaned)  
**Branch**: `new_ui`  
**Next Step**: Follow steps above, then click Run!

