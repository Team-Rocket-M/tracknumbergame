# 3D Animation Integration Guide

**Player Character:** `Character_Female_01.fbx`  
**Animation Library:** `UAL1_Standard.glb`  
**Configuration:** `ANIMATION_MAPPING.json`

---

## Files You Now Have

1. **Character Model** → `characters/Characters_psx/Models/Female/Character_Female_01.fbx`
2. **Animation Kit** → `animations/library/uface_standard/UAL1_Standard.glb`
3. **Compatibility Report** → `characters/RIG_COMPATIBILITY_REPORT.md`
4. **Mapping Config** → `characters/ANIMATION_MAPPING.json`

---

## How to Use in Kotlin Code

When you build the 3D game view, load and use animations like this:

### Example 1: Load Animation Mapping

```kotlin
// In your GameView or 3D renderer class
import android.content.Context
import org.json.JSONObject
import java.io.BufferedReader

class PlayerAnimationController(context: Context) {
    private var animationMapping: JSONObject = JSONObject()
    
    init {
        // Load the mapping config from assets
        val inputStream = context.assets.open("characters/ANIMATION_MAPPING.json")
        val json = BufferedReader(inputStream.reader()).use { it.readText() }
        animationMapping = JSONObject(json)
    }
    
    fun getAnimationClip(gameState: String): String {
        // Example: gameState = "RUNNING", returns "run"
        return try {
            val stateConfig = animationMapping.getJSONObject("game_states")
                .getJSONObject(gameState)
            stateConfig.getString("animation")
        } catch (e: Exception) {
            "idle" // fallback
        }
    }
    
    fun getBlendInTime(gameState: String): Int {
        return try {
            animationMapping.getJSONObject("game_states")
                .getJSONObject(gameState)
                .getInt("blend_in_ms")
        } catch (e: Exception) {
            200 // default
        }
    }
}
```

### Example 2: Play Animation During Gameplay

```kotlin
// In your GameView update/draw loop
class GameView(context: Context) : SurfaceView(context) {
    private val animController = PlayerAnimationController(context)
    
    fun updatePlayerAnimation(currentGameState: GameState) {
        val stateKey = when {
            currentGameState.isRunning -> "RUNNING"
            currentGameState.currentLane == GameState.Lane.LEFT && 
                gameState.previousLane != GameState.Lane.LEFT -> "STRAFE_LEFT"
            currentGameState.currentLane == GameState.Lane.RIGHT && 
                gameState.previousLane != GameState.Lane.RIGHT -> "STRAFE_RIGHT"
            currentGameState.isHit -> "HIT"
            currentGameState.isDead -> "DEFEATED"
            currentGameState.isVictory -> "VICTORY"
            else -> "WAITING"
        }
        
        val clipName = animController.getAnimationClip(stateKey)
        val blendTime = animController.getBlendInTime(stateKey)
        
        // Pass to your 3D renderer
        playerModel.playAnimation(clipName, blendInMs = blendTime)
    }
}
```

### Example 3: Load Player Model

```kotlin
// In GameActivity or 3D initialization
class GameActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Load player character
        val playerFBX = assets.open("characters/Characters_psx/Models/Female/Character_Female_01.fbx")
        
        // Load animation library
        val animGLB = assets.open("animations/library/uface_standard/UAL1_Standard.glb")
        
        // Initialize 3D renderer with both
        gameView.initializePlayer(playerFBX, animGLB)
    }
}
```

### Example 4: Handle Gate Collision (Play Hit Reaction)

```kotlin
// In GameState or collision detection
fun onGateCollision(gate: GateState) {
    gameState.isHit = true
    playerAnimController.playAnimationBlocked("HIT") {
        // After hit reaction animation finishes, resume running
        gameState.isHit = false
        playerAnimController.playAnimation("RUNNING")
    }
}
```

---

## Animation State Machine (Simplified)

```
WAITING
  ├→ RUNNING (on level start)
  │
RUNNING (main loop)
  ├→ STRAFE_LEFT (on tap left)
  ├→ STRAFE_RIGHT (on tap right)
  ├→ HIT (on gate collision) → back to RUNNING
  ├→ DEFEATED (on life loss)
  └→ VICTORY (on reach finish)
  
DEFEATED / VICTORY (end states)
  └→ (show results screen)
```

---

## Troubleshooting

### "Animation clip 'run' not found"
- **Cause:** Skeleton rig mismatch between Character_Female_01 and UAL1_Standard
- **Fix:** Open both FBX files in Blender, check if bone names match
- **Alternative:** Use fallback animation name in ANIMATION_MAPPING.json

### "Model loads but doesn't animate"
- **Cause:** Character is imported as static mesh, not skinned mesh
- **Fix:** Re-export Character_Female_01 with "Skins" checkbox enabled in Blender

### "Animations are too fast/slow"
- **Cause:** Playback speed or frame rate mismatch
- **Fix:** Adjust `blend_in_ms` and `blend_out_ms` in ANIMATION_MAPPING.json

### "rig rotated/flipped wrong way"
- **Cause:** FBX export orientation mismatch
- **Fix:** Check Y-up vs Z-up axis in export settings; rotate model 90° in code if needed

---

## What's Next?

1. **Pick a 3D engine** for Android (Godot, Unreal Engine, Three.js + WebGL wrapper, or custom OpenGL).
2. **Write FBX/GLB loader** that respects skeleton + animations.
3. **Connect GameState → animation playback** using the mapping above.
4. **Test on Android emulator** to verify animations play smoothly.

---

## Reference Files

- Animation clips: `animations/ANIMATION_REFERENCE.md`
- Gameplay mapping: `characters/ANIMATION_MAPPING.json`
- Rig notes: `characters/RIG_COMPATIBILITY_REPORT.md`

