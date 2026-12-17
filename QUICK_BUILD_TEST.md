# Quick Build & Test Guide

## 1. Build Release APK
```bash
./gradlew :androidApp:assembleRelease
```

## 2. Check Native Libraries
Verify that the APK contains properly aligned .so files:
```bash
unzip -l androidApp/build/outputs/apk/release/androidApp-release.apk | grep "\.so$"
```

You should see:
- `libsqliteJni.so` (Room/SQLite)
- `libdatastore_shared_counter.so` (DataStore)
- Other AndroidX native libraries

## 3. Test on 16 KB Device

### Option A: Create 16 KB Emulator
1. Open Android Studio
2. **Device Manager** → **Create Device**
3. Select a device (e.g., Pixel 6)
4. Choose **Android 15** or higher system image
5. Click **Advanced Settings**
6. Find **"Kernel Page Size"** → Select **16KB**
7. Finish and start the emulator

### Option B: Use ADB to Check Device
```bash
# Check if device supports 16 KB
adb shell getprop ro.product.cpu.pagesize.max

# If returns 16384, the device uses 16 KB pages
```

## 4. Install & Test
```bash
# Install the APK
adb install -r androidApp/build/outputs/apk/release/androidApp-release.apk

# Monitor for crashes
adb logcat | grep -i "native\|crash\|fatal"
```

## 5. Test These Features
Since the 16 KB issue affects native libraries, specifically test:

- [x] App launches successfully
- [x] Database operations (Room)
  - Login/Logout
  - Any data fetching from local database
  - Profile operations
- [x] Image loading (Coil uses native libraries)
- [x] DataStore preferences
  - Settings changes
  - User preferences

## Expected Results

### ✅ Success Indicators
- App installs without errors
- No "dlopen failed" errors in logcat
- Database reads/writes work
- Images load correctly
- App doesn't crash on startup

### ❌ If Issues Occur

**Check logcat for:**
```bash
adb logcat | grep "dlopen"
```

Common error patterns:
```
dlopen failed: couldn't map "/data/app/.../lib/arm64/libXXX.so"
```

This would indicate that a specific .so file isn't properly aligned.

## Verification Commands

### Check APK alignment
```bash
# Extract and check a .so file
unzip -p androidApp/build/outputs/apk/release/androidApp-release.apk \
  lib/arm64-v8a/libsqliteJni.so | hexdump -C | head -20
```

### Check all dependencies with native code
```bash
./gradlew :androidApp:dependencies > deps.txt
grep -i "\.so\|native\|jni" deps.txt
```

## Quick Fix if Build Fails

### Clear all caches:
```bash
./gradlew --stop
rm -rf .gradle
rm -rf build
rm -rf androidApp/build
rm -rf shared/build
rm -rf ~/.gradle/caches/
./gradlew clean
./gradlew :androidApp:assembleRelease
```

### If Room/SQLite issues persist:
Check that you're using alpha versions for KMP:
```bash
grep -A 2 "room\|sqlite" gradle/libs.versions.toml
```

Should show:
```
room = "2.7.0-alpha13"
sqlite = "2.5.0-alpha13"
```

**NOT** stable 2.8.x versions (those are Android-only).
