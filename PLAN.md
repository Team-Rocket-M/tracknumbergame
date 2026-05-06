# Evony Runner — Game Development Plan
**Project:** tracknumbergame  
**Package:** com.example.tracknumbergame  
**Date Started:** May 2026  
**Language:** Kotlin | **Platform:** Android | **Min SDK:** 24

---

## Overview
A mobile runner game inspired by the "Evony" style ads. The player commands a growing army
marching through a gauntlet of gates and enemies. Choices at gates multiply or reduce unit counts.
Battles happen automatically at the end of each level.

---

## Phases

### Phase 0 — Planning ✅
- Define screen list, folder structure, class names, build order
- Create this plan document

---

### Phase 1 — Prep (Framework) ✅
Goal: A stable, compileable, runnable app skeleton.

#### Tasks (in order)
1. ✅ Finalize plan file content
2. ✅ Create app entry framework (MainActivity, AppState, GameConfig)
3. ✅ Add menu shells (SimpleMenuActivity + subclasses, layouts)
4. ✅ Add gameplay placeholder (GameView, GameState, GameActivity)
5. ✅ Verify compile/run in emulator — **BUILD SUCCESSFUL, APK generated**
6. ⬜ Begin runner mechanics

#### Folder Structure
```
app/src/main/
├── AndroidManifest.xml
├── java/com/example/tracknumbergame/
│   ├── MainActivity.kt              ← Launcher, routes to menus
│   ├── app/
│   │   ├── AppState.kt              ← Global singleton state (settings, progress)
│   │   └── GameConfig.kt            ← Constants (lane count, speed, etc.)
│   ├── data/
│   │   └── ProgressData.kt          ← Serializable progress save data
│   ├── game/
│   │   ├── GameActivity.kt          ← Hosts the SurfaceView
│   │   ├── GameView.kt              ← Game loop, draw, touch input
│   │   ├── GameState.kt             ← Live game state (progress, lane, score)
│   │   ├── PlayerState.kt           ← Player units, power
│   │   ├── LevelState.kt            ← Level index, enemies defeated
│   │   ├── EnemyState.kt            ← Enemy unit count, health, active flag
│   │   └── GateState.kt             ← Gate label and modifier value
│   └── menu/
│       ├── SimpleMenuActivity.kt    ← Base class for all simple menus
│       ├── LevelSelectActivity.kt
│       ├── TutorialActivity.kt
│       ├── SettingsActivity.kt
│       ├── ShopActivity.kt
│       └── ResultsActivity.kt
└── res/
    ├── layout/
    │   ├── activity_main_menu.xml   ← Main menu buttons
    │   ├── activity_game.xml        ← FrameLayout container for GameView
    │   └── activity_simple_menu.xml ← Reusable title/subtitle/back template
    └── values/
        ├── strings.xml
        ├── colors.xml
        └── themes.xml
```

---

### Phase 2 — Runner Mechanics 🚧
Goal: A playable vertical slice with real gameplay.

#### Milestones
| # | Feature | Key Classes |
|---|---------|-------------|
| 2.1 | Lane system (3 lanes, tap to switch) | GameView, GameState |
| 2.2 | Scrolling road / track drawn in GameView | GameView |
| 2.3 | Player sprite / unit icon on screen | GameView, PlayerState |
| 2.4 | Gates that spawn and scroll toward player | GateState, GameState |
| 2.5 | Gate collision → multiply or reduce units | GameState, GateState |
| 2.6 | Enemy wave at end of lane | EnemyState, GameState |
| 2.7 | Simple battle resolution (units vs enemy) | GameState, EnemyState |
| 2.8 | Win/lose detection → ResultsActivity | GameActivity, ResultsActivity |

#### Status
- ✅ 2.1 Lane system (3 lanes, tap lane to switch)
- ✅ 2.2 Scrolling road / track rendering
- ✅ 2.3 Player icon rendered in lane
- ✅ 2.4 Gate spawn + scroll
- ✅ 2.5 Gate collision rules (+ / - / x)
- ✅ 2.6 Enemy wave trigger at finish
- ✅ 2.7 Battle resolution pass
- ✅ 2.8 Results routing

---

### Phase 3 — Content & Levels ✅
Goal: Multiple levels with progression.

#### Milestones
| # | Feature | Notes |
|---|---------|-------|
| 3.1 | Level config data class | Difficulty, gate count, enemy strength |
| 3.2 | LevelSelectActivity shows real levels | Unlock logic from ProgressData |
| 3.3 | 5 starter levels | Increasing difficulty |
| 3.4 | Star rating on ResultsActivity | 1–3 stars by units remaining |

#### Status
- ✅ 3.1 `LevelConfig` + `LevelRegistry` — 5 levels with gate rows, speed, enemy strength
- ✅ 3.2 `LevelSelectActivity` — real buttons, lock/unlock state, star display
- ✅ 3.3 5 starter levels (Vanguard → Valley → Gauntlet → Siege → Final Stand)
- ✅ 3.4 1–3 star rating on `ResultsActivity`, saved to SharedPreferences via `AppStateManager`

---

### Phase 4 — Polish & UX ✅
Goal: Feels like a real game.

#### Milestones
| # | Feature |
|---|---------|
| 4.1 | Animated unit count on gates |
| 4.2 | Camera shake / flash on hit |
| 4.3 | Sound effects (simple beeps to start) |
| 4.4 | Background scroll / parallax |
| 4.5 | High score persistence (SharedPreferences) |

#### Status
- ✅ 4.1 Floating +/- text popups on gate collision
- ✅ 4.2 Camera shake (negative gate, each battle tick) + colour flash overlay
- ✅ 4.3 ToneGenerator sound effects (gate good/bad, battle tick, victory/defeat)
- ✅ 4.4 Parallax scrolling side strips + finish line preview on road
- ✅ 4.5 High score shown on Main Menu via AppStateManager (SharedPreferences)

---

### Phase 5 — Build & Release Prep ✅
| # | Task | Status |
|---|------|--------|
| 5.1 | ProGuard rules review | ✅ Full keep rules + minification + resource shrinking enabled |
| 5.2 | App icon finalized | ✅ Custom shield-and-sword vector icon (gold on dark-green) |
| 5.3 | Release build signed | ✅ `evony_runner_release.jks` keystore; signing config in build.gradle.kts |
| 5.4 | Emulator + device testing | ✅ `assembleRelease` BUILD SUCCESSFUL — `app-release.apk` (2.6 MB) generated |

---

## Screen List (All Activities)
| Screen | Class | Layout |
|--------|-------|--------|
| Main Menu | MainActivity | activity_main_menu.xml |
| Gameplay | GameActivity | activity_game.xml |
| Level Select | LevelSelectActivity | activity_simple_menu.xml |
| Tutorial | TutorialActivity | activity_simple_menu.xml |
| Settings | SettingsActivity | activity_simple_menu.xml |
| Shop | ShopActivity | activity_simple_menu.xml |
| Results | ResultsActivity | activity_simple_menu.xml |

---

## Build Order (Phase 1 → 2 recommended sequence)
1. `ProgressData.kt` (fixes compile error in AppState)
2. Layout XMLs (activity_main_menu, activity_game, activity_simple_menu)
3. Verify Gradle builds cleanly
4. Run on emulator — confirm Main Menu shows
5. Confirm all menu buttons navigate without crash
6. Begin Phase 2.1 — lane switching in GameView

---

## Notes / Decisions
- GameView uses a raw `SurfaceView` + `Thread` game loop (~60fps target)
- No third-party game engine — keeps it lightweight and educational
- `SimpleMenuActivity` as base class avoids duplicating layout/back logic
- `AppState` is a plain data class (no DI) — upgrade to ViewModel later if needed
- All Phase 2+ content should NOT break Phase 1 compile by adding stubs first

