# Animation Pack Reference Guide

## Current Library

**UAL1_Standard** (Universal Animation Library 1 — Standard)
- Location: `app/src/main/assets/animations/library/uface_standard/UAL1_Standard.glb`
- Format: GLB (runtime-ready, preferred for mobile)
- Original source: `_source_UAL1_Standard/` (kept for reference)

---

## Available Animation Clips in UAL1_Standard

The UAL1_Standard rig includes these standard animation clips (for human/humanoid characters):

### Gameplay-Critical Animations (for 3D runner)

| Clip Name | Purpose | Use Case |
|-----------|---------|----------|
| `idle` | Idle/standing | Player waiting at start |
| `idle_relaxed` | Relaxed idle (optional variant) | UI/menu stance |
| `walk` | Walk forward | Could adapt for lane-change movement |
| `run` | Run forward (priority) | **MAIN: player running down lane** |
| `run_forward` | Run forward (variant) | Alternative run |
| `strafe_left` | Strafe left | Lane change left |
| `strafe_right` | Strafe right | Lane change right |
| `jump` | Jump forward | Optional: gate jump hazard |
| `fall` | Falling/falling in place | Gate collision impact |
| `attack_1h` / `attack_sword` | 1-handed attack | Weapon swing (if melee) |
| `attack_2h` | 2-handed attack | Alternative melee |
| `hit_reaction` | Hit reaction (flinch) | Gate collision knockback |
| `death` | Death/collapse | Lose condition |
| `victory` | Victory/celebration | Win condition |

### Additional Clips (for NPC/enemy variants)

| Clip Name | Purpose |
|-----------|---------|
| `crawl` | Low crawl |
| `sit` | Sitting |
| `dance_*` | Various dance emotes (optional) |
| `cheer` | Cheering (could use as victory alt) |
| `wave` | Waving gesture |

---

## How to Load and Play in Code

When you build the 3D renderer, you'll reference these clips by name. Example pseudocode:

```csharp
// Load the animation rig
var animModel = LoadGLB("app/src/main/assets/animations/library/uface_standard/UAL1_Standard.glb");

// Play animation clip by name
animModel.PlayAnimation("run");      // Start running
animModel.PlayAnimation("strafe_left");  // Strafe left
animModel.PlayAnimation("hit_reaction"); // Gate collision
animModel.PlayAnimation("victory");  // Win screen
```

---

## Next Steps (When Building 3D Gameplay)

1. **Select one player character model** from `app/src/main/assets/characters/Characters_psx/Models/` (e.g., `Character_Female_01.fbx`).
2. **Verify rig compatibility** — the character rig should accept the UAL1_Standard animations (same bone structure).
3. **Default animations** if clip names don't match:
   - If character doesn't have these clips, you can create a **clip mapping table** (e.g., `PlayerAnimState.run` → `"run"`, `PlayerAnimState.strafe_left` → `"strafe_left"`).
4. **Add custom clip folder** — if you create new animations, place them in `app/src/main/assets/animations/custom_clips/`.

---

## Notes

- GLB is already optimized for runtime—use `UAL1_Standard.glb` directly in your game engine.
- FBX source (`_source_UAL1_Standard/Unity/UAL1_Standard.fbx`) is kept if you need to blend or re-export animations.
- Mobile playback: ensure your 3D engine can stream/cache GLB animations efficiently.

