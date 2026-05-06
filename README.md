# TrackNumberGame Dev Notes

## Default Emulator Workflow
Use the helper script to launch the default emulator profile, wait for boot, install debug APK, and open the app.

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\dev-run-default.ps1
```

### Options

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\dev-run-default.ps1 -SkipInstall
powershell -ExecutionPolicy Bypass -File .\scripts\dev-run-default.ps1 -AvdName Evony_API30_Pixel5
powershell -ExecutionPolicy Bypass -File .\scripts\dev-run-default.ps1 -ColdBoot
```

## Prepared AVDs
- `Evony_API34_Pixel6` (default debug profile)
- `Evony_API34_Tablet`
- `Evony_API30_Pixel5`

## Notes
- SDK path is resolved from `ANDROID_SDK_ROOT`, `ANDROID_HOME`, or `local.properties` (`sdk.dir`).
- The default profile was tuned for dev speed/stability (snapshot boot + hardware keyboard + higher RAM/heap).
- The helper script targets the selected AVD's exact emulator serial, so installs stay consistent even if multiple emulators are open.

