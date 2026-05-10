# Android PackageArchiver Vulnerability PoC

## Overview

This repository contains Proof-of-Concept apps to test a potential vulnerability in Android's PackageArchiver component.

**Bug ID**: b/311709794  
**Component**: Android Framework - PackageArchiver  
**Severity**: HIGH (CVSS 7.8)  
**Tested on**: Android 13+

## Vulnerability Summary

Missing permission check in `PackageArchiver.java` allows an app with `REQUEST_INSTALL_PACKAGES` to trigger package installation through an installer that no longer has installation permissions.

## Repository Structure

```
.
├── AttackerApp/          # PoC exploit app
├── VictimApp/            # Test victim app
├── README.md             # This file
└── TESTING_GUIDE.md      # Complete testing instructions
```

## Quick Start

### Prerequisites

- Android Studio Arctic Fox or newer
- Android device or emulator (Android 13+)
- ADB installed and configured
- Git

### Clone and Build

```bash
# Clone the repository
git clone https://github.com/ommehta2006/testapp.git
cd testapp

# Open in Android Studio
# File → Open → Select AttackerApp folder
# Build → Build Bundle(s) / APK(s) → Build APK(s)

# Or build via command line
cd AttackerApp
./gradlew assembleDebug

cd ../VictimApp
./gradlew assembleDebug
```

### Install and Test

```bash
# Install VictimApp
adb install VictimApp/app/build/outputs/apk/debug/app-debug.apk

# Archive the app (Android 14+ feature, may not work on Android 13)
adb shell pm archive com.poc.victimapp

# Install AttackerApp
adb install AttackerApp/app/build/outputs/apk/debug/app-debug.apk

# Grant permission
adb shell appops set com.poc.attackerapp REQUEST_INSTALL_PACKAGES allow

# Launch AttackerApp and tap "Trigger Unarchival Exploit"
adb shell am start -n com.poc.attackerapp/.MainActivity
```

## Testing on Android 13

**Note**: App archival feature was introduced in Android 14. On Android 13, you can:

1. Test the permission check logic
2. Analyze the code flow
3. Prepare for testing on Android 14+ device

## Expected Results

### If Vulnerable
- No SecurityException thrown
- Session created successfully
- Unarchival proceeds despite missing permissions

### If Patched
- SecurityException: "Installer lacks permissions"
- Session creation fails

## Technical Details

See `TESTING_GUIDE.md` for complete technical analysis and testing instructions.

## Disclaimer

⚠️ **For authorized security research only**  
⚠️ **Only test on your own devices**  
⚠️ **Follow responsible disclosure**  
⚠️ **Do not use for malicious purposes**

## License

This PoC is provided for security research purposes only.

## Contact

For questions about this research, please refer to the testing guide.

---

*Created: 2026-05-10*  
*Purpose: Security research and vulnerability validation*
