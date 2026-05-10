# Android PackageArchiver Vulnerability PoC

[![Build APKs](https://github.com/ommehta2006/testapp/actions/workflows/build.yml/badge.svg)](https://github.com/ommehta2006/testapp/actions/workflows/build.yml)

## 📥 Download Pre-Built APKs

**No need to build manually!** GitHub Actions automatically builds APKs on every commit.

### Option 1: Download from Releases (Recommended)
1. Go to [Releases](https://github.com/ommehta2006/testapp/releases)
2. Download latest release:
   - `AttackerApp-debug.apk`
   - `VictimApp-debug.apk`

### Option 2: Download from Actions
1. Go to [Actions](https://github.com/ommehta2006/testapp/actions)
2. Click on latest successful build
3. Download artifacts:
   - `AttackerApp-debug`
   - `VictimApp-debug`

---

## Overview

This repository contains Proof-of-Concept apps to test a potential vulnerability in Android's PackageArchiver component.

**Bug ID**: b/311709794  
**Component**: Android Framework - PackageArchiver  
**Severity**: HIGH (CVSS 7.8)  
**Requires**: Android 14+ for full testing

## Vulnerability Summary

Missing permission check in `PackageArchiver.java` allows an app with `REQUEST_INSTALL_PACKAGES` to trigger package installation through an installer that no longer has installation permissions.

---

## 🚀 Quick Start (Using Pre-Built APKs)

### Step 1: Download APKs
Download from [Releases](https://github.com/ommehta2006/testapp/releases/latest):
- AttackerApp-debug.apk
- VictimApp-debug.apk

### Step 2: Set Up Android 14+ Emulator

**In Android Studio:**
```
1. Tools → Device Manager
2. Create Device → Select Pixel 6 or newer
3. System Image → Select Android 14 (API 34) or Android 15
4. Click Download if needed
5. Finish and Start emulator
```

### Step 3: Install APKs on Emulator

```bash
# Verify emulator is running
adb devices

# Install both apps
adb install AttackerApp-debug.apk
adb install VictimApp-debug.apk

# Grant permission to AttackerApp
adb shell appops set com.poc.attackerapp REQUEST_INSTALL_PACKAGES allow
```

### Step 4: Test the Vulnerability

```bash
# Install VictimApp (if not already installed)
adb shell pm list packages | grep victim

# Archive VictimApp
adb shell pm archive com.poc.victimapp

# Verify it's archived
adb shell pm list packages --show-archived | grep victim

# Launch AttackerApp
adb shell am start -n com.poc.attackerapp/.MainActivity

# In the app, tap "Trigger Unarchival Exploit"

# Monitor logs
adb logcat | grep -i "AttackerApp\|archive\|permission\|security"
```

---

## 📊 Expected Results

### ✅ If Vulnerable (Bug Exists)

**Logs will show:**
```
AttackerApp: [+] Unarchival intent sent!
PackageManager: Creating draft session for unarchival
PackageInstaller: Session created successfully
```

**Result**: 🎉 **VULNERABILITY CONFIRMED!**
- No SecurityException thrown
- Session created despite missing permissions
- Unarchival proceeds

### ❌ If Patched (Bug Fixed)

**Logs will show:**
```
AttackerApp: [!] Error sending intent
PackageManager: SecurityException: Installer lacks permissions
PackageInstaller: Permission check failed
```

**Result**: Vulnerability is patched in this Android version

---

## 🔨 Building from Source (Optional)

If you want to build manually instead of using pre-built APKs:

### Prerequisites
- Android Studio Arctic Fox or newer
- JDK 17
- Android SDK

### Build Steps

```bash
# Clone repository
git clone https://github.com/ommehta2006/testapp.git
cd testapp

# Build AttackerApp
cd AttackerApp
chmod +x gradlew
./gradlew assembleDebug

# Build VictimApp
cd ../VictimApp
chmod +x gradlew
./gradlew assembleDebug
```

**APK Locations:**
- `AttackerApp/app/build/outputs/apk/debug/app-debug.apk`
- `VictimApp/app/build/outputs/apk/debug/app-debug.apk`

---

## 📱 Testing on Android 13

**Important**: App archival feature requires Android 14+

On Android 13:
- ✅ Apps will install and run
- ⚠️ Archival commands won't work (expected)
- ⚠️ Cannot fully test vulnerability

**Recommendation**: Use Android 14+ emulator for complete testing.

---

## 📝 Documentation

- **TESTING_GUIDE.md** - Complete testing instructions
- **Technical Analysis** - See repository documentation

---

## 🎯 What to Document

If vulnerability is confirmed:

1. **Android Version**
   ```bash
   adb shell getprop ro.build.version.release
   ```

2. **Complete Logs**
   ```bash
   adb logcat -d > vulnerability_logs.txt
   ```

3. **Screenshots/Video**
   - Record exploitation
   - Screenshot of successful unarchival
   - Screenshot of logs

4. **Session Details**
   ```bash
   adb shell pm list sessions
   ```

---

## 🏆 Next Steps After Confirmation

### If Vulnerable

1. ✅ Document everything (version, logs, screenshots, video)
2. ✅ Prepare detailed VRP report
3. ✅ Submit to Google: https://bughunters.google.com/report
4. ✅ Wait for triage (2-7 days)
5. ✅ Potential reward: $6,000-$10,000

### VRP Report Template

```
Title: Android PackageArchiver Permission Bypass via Missing Installer Validation

Summary:
Missing permission check in PackageArchiver.java allows privilege escalation
through unarchival of apps when installer permissions have been revoked.

Severity: High (CVSS 7.8)
Component: Android Framework - PackageManager
Affected Versions: Android 14+ [specify version tested]

Technical Details:
[Include code analysis and exploitation steps]

Proof-of-Concept:
[Attach APKs, logs, screenshots, video]

Impact:
Privilege escalation - allows unprivileged app to install packages

Suggested Fix:
Add permission validation before Binder.withCleanCallingIdentity()
```

---

## ⚠️ Disclaimer

**For authorized security research only**

- ✅ Only test on your own devices/emulators
- ✅ Follow responsible disclosure
- ✅ Do NOT publicly disclose before Google's fix
- ✅ Do NOT use for malicious purposes

---

## 📊 Repository Structure

```
.
├── .github/workflows/
│   └── build.yml              # Automated APK building
├── AttackerApp/               # PoC exploit app
│   ├── app/
│   │   ├── build.gradle
│   │   └── src/main/
│   │       ├── AndroidManifest.xml
│   │       └── java/com/poc/attackerapp/
│   │           └── MainActivity.java
│   ├── build.gradle
│   ├── settings.gradle
│   └── gradlew
├── VictimApp/                 # Test victim app
│   ├── app/
│   │   ├── build.gradle
│   │   └── src/main/
│   │       ├── AndroidManifest.xml
│   │       └── java/com/poc/victimapp/
│   │           └── MainActivity.java
│   ├── build.gradle
│   ├── settings.gradle
│   └── gradlew
├── README.md                  # This file
└── TESTING_GUIDE.md          # Detailed testing instructions
```

---

## 🔄 Automated Builds

Every push to `main` triggers:
1. ✅ Build AttackerApp APK
2. ✅ Build VictimApp APK
3. ✅ Upload as artifacts
4. ✅ Create GitHub release with APKs

**No manual building required!**

---

## 📞 Support

For questions about testing, see `TESTING_GUIDE.md`

---

## 📜 License

This PoC is provided for security research purposes only.

---

**Created**: 2026-05-10  
**Purpose**: Security research and vulnerability validation  
**Bug ID**: b/311709794  
**Estimated Reward**: $6,000-$10,000 (if confirmed)

---

**⭐ Star this repo if you find it useful for security research!**
