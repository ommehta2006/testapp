# Complete Testing Guide for Android PackageArchiver Vulnerability

## Vulnerability Details

**Component**: Android PackageArchiver  
**File**: `services/core/java/com/android/server/pm/PackageArchiver.java`  
**Line**: 831-833  
**Bug ID**: b/311709794  
**Severity**: HIGH (CVSS 7.8)

## The Bug

When unarchiving an app, Android:
1. ✅ Checks the CALLER's permissions
2. ❌ Does NOT check the INSTALLER's current permissions (missing check)
3. ⚠️ Uses `Binder.withCleanCallingIdentity()` to run with system privileges
4. ⚠️ Creates installation session without validating installer's permissions

## Testing on Android 13

**Important**: App archival feature was introduced in Android 14. On Android 13:
- Archival commands may not work
- You can still test the permission logic
- Consider testing on Android 14+ emulator

## Setup Instructions

### 1. Build the Apps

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

### 2. Install on Device

```bash
# Connect your Android 13 device
adb devices

# Install VictimApp
adb install VictimApp/app/build/outputs/apk/debug/app-debug.apk

# Install AttackerApp
adb install AttackerApp/app/build/outputs/apk/debug/app-debug.apk

# Grant REQUEST_INSTALL_PACKAGES to AttackerApp
adb shell appops set com.poc.attackerapp REQUEST_INSTALL_PACKAGES allow
```

### 3. Test the Vulnerability

```bash
# Try to archive VictimApp (may not work on Android 13)
adb shell pm archive com.poc.victimapp

# If archival doesn't work, you can still:
# 1. Launch AttackerApp
adb shell am start -n com.poc.attackerapp/.MainActivity

# 2. Tap "Trigger Unarchival Exploit" button

# 3. Monitor logs
adb logcat | grep -i "AttackerApp\|archive\|permission"
```

## Expected Behavior

### On Android 13
- Archival feature may not be available
- App will show error or fallback behavior
- Can still analyze permission checks

### On Android 14+
- If vulnerable: Session created without SecurityException
- If patched: SecurityException thrown

## Alternative Testing

If archival doesn't work on Android 13:

1. **Code Analysis**: Review the source code in Android Framework
2. **Emulator**: Use Android 14+ emulator in Android Studio
3. **Permission Testing**: Test REQUEST_INSTALL_PACKAGES behavior

## Troubleshooting

### "pm archive" command not found
- This is expected on Android 13
- Feature requires Android 14+
- Use Android 14+ emulator for full testing

### Cannot grant REQUEST_INSTALL_PACKAGES
```bash
# Try with root
adb root
adb shell appops set com.poc.attackerapp REQUEST_INSTALL_PACKAGES allow
```

### App crashes on launch
- Check logcat: `adb logcat | grep AndroidRuntime`
- Verify Android version compatibility
- Ensure proper permissions in manifest

## Building from Source

### Using Android Studio

1. Open Android Studio
2. File → Open → Select `AttackerApp` folder
3. Wait for Gradle sync
4. Build → Build Bundle(s) / APK(s) → Build APK(s)
5. Repeat for `VictimApp`

### Using Command Line

```bash
# Make gradlew executable
chmod +x AttackerApp/gradlew
chmod +x VictimApp/gradlew

# Build debug APKs
cd AttackerApp && ./gradlew assembleDebug
cd ../VictimApp && ./gradlew assembleDebug
```

## What to Look For

### Vulnerable System
```
AttackerApp: [+] Unarchival intent sent!
PackageManager: Creating draft session
PackageInstaller: Session created successfully
```

### Patched System
```
AttackerApp: [!] Error sending intent
PackageManager: SecurityException: Installer lacks permissions
```

## Next Steps

1. Test on Android 13 (limited functionality)
2. If possible, test on Android 14+ device/emulator
3. Document results (logs, screenshots)
4. If vulnerability confirmed, report to Google VRP

## Important Notes

⚠️ **This is for security research only**  
⚠️ **Only test on your own devices**  
⚠️ **Follow responsible disclosure**  
⚠️ **Do not use maliciously**

## Contact

For questions about this research, refer to the main README.md

---

*Testing Guide - Updated: 2026-05-10*
