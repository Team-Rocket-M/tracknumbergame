# Asset Audit (May 4, 2026)

## Organized Folder Layout

- `_archives/`
- `animations/`
- `audio/`
- `characters/`
- `environment/`
- `textures/`
- `ui/`
- `vfx/`
- `weapons/`

## What Was Organized

- Moved `brackeys_vfx_bundle` into `vfx/`.
- Moved `Fantasy RPG Music Vol. 2` into `audio/`.
- Moved `Free Icon Pack v3.1 (Basic)` into `ui/`.
- Moved `SBS - Tiny Texture Pack - 512x512` into `textures/`.
- Moved `Free 3D Modular Game Assets For Prototyping` into `environment/`.
- Moved `Universal Animation Library[Standard]` into `animations/`.
- Moved `Characters_psx.rar` into `_archives/`.
- Flattened extra nested directory inside `weapons/Styloo Guns Asset Pack GLTF FBX V1.1`.
- Removed macOS metadata artifacts (`__MACOSX`, `.DS_Store`, `._*`).

## Current Inventory Snapshot

- Models: `181 .fbx`, `41 .glb`, `1 .blend`
- Textures/images: `2450 .png`, `14 .tga`
- Audio: `29 .mp3`, `29 .ogg`, `29 .wav`

## Category Coverage

- `characters`: strong model count (`79 .fbx`) and textures present.
- `weapons`: strong model count (`40 .glb`, `20 .fbx`) with runtime-friendly GLB included.
- `environment`: strong modular piece coverage (`81 .fbx`).
- `animations`: only one library file pair (`UAL1_Standard.fbx` / `UAL1_Standard.glb`) detected.
- `vfx`, `audio`, `ui`, `textures`: all present and usable.

## Likely Gaps for 3D Runner Integration

1. Character animation clips mapped to gameplay states (run, strafe, attack, hit, death, victory) are not clearly separated by filename.
2. Dedicated gate/finish-line models are not explicitly named; likely need custom gate props from modular pieces.
3. Enemy animation set compatibility with player rig is unverified.
4. Mobile-optimized texture compression (ETC2/ASTC pipeline) and LOD policy are not yet prepared.

## Recommended Next Pass

1. Select one player model + one enemy model + one weapon as "golden path" assets.
2. Verify animation clips from `animations/Universal Animation Library[Standard]/` on the chosen rig.
3. Build a minimal prop set for gameplay (`gate_plus`, `gate_minus`, `gate_multiply`, `finish_line`).
4. Convert primary runtime assets to GLB where possible and keep source FBX in place.
5. Add a small runtime manifest file later (`asset_manifest.json`) for stable loading paths.

