# Habo 1.1.3 runtime fix

## Crash diagnosed

The fatal exception was caused by `MainActivity` hosting Hilt ViewModels without being a Hilt entry point:

`MainActivity does not implement GeneratedComponent or GeneratedComponentManager`

## Fix

- Added `@AndroidEntryPoint` to `MainActivity`.
- Added the official `dagger.hilt.android.AndroidEntryPoint` import.
- Verified `HabitApp` uses `@HiltAndroidApp`.
- Verified the manifest uses `.HabitApp` as the application class.
- Verified the Hilt Gradle plugin, Android runtime, compiler, and navigation-compose dependencies.
- Verified all ViewModels use `@HiltViewModel` and injectable constructors.
- Re-ran the complete 22-point source audit.
- Updated the app to version 1.1.3 (version code 5).

The emulator CPU, EGL, ashmem, and Compose lock-verification messages in the supplied log are warnings. They did not cause the crash.

## Required clean reinstall

Because Hilt generates Android classes during compilation, remove the older APK and rebuild cleanly:

```bash
./gradlew --stop
./gradlew clean testDebugUnitTest assembleDebug
adb uninstall com.hostel.habo_minimalhabittracker || true
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Alternatively, use **Build > Clean Project**, **Build > Rebuild Project**, uninstall the old emulator app, and press Run.
