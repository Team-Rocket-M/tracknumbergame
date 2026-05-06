# ============================================================
# Evony Runner — ProGuard / R8 rules
# ============================================================

# Keep line numbers for readable crash stack-traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ── Android framework ────────────────────────────────────────
# Activities, Application, and Service subclasses are
# referenced by name from AndroidManifest.xml and must not
# be renamed or removed.
-keep public class com.example.tracknumbergame.EvonyRunnerApp { *; }
-keep public class com.example.tracknumbergame.MainActivity { *; }
-keep public class com.example.tracknumbergame.game.GameActivity { *; }
-keep public class com.example.tracknumbergame.menu.** extends androidx.appcompat.app.AppCompatActivity { *; }

# ── Data / state classes ─────────────────────────────────────
# These are accessed reflectively via SharedPreferences helpers
# and Kotlin serialisation — keep all public members.
-keep class com.example.tracknumbergame.data.** { *; }
-keep class com.example.tracknumbergame.app.AppState { *; }
-keep class com.example.tracknumbergame.app.AppStateManager { *; }
-keep class com.example.tracknumbergame.app.GameConfig { *; }

# ── Game state / level config ────────────────────────────────
-keep class com.example.tracknumbergame.game.** { *; }

# ── Kotlin metadata & coroutines ────────────────────────────
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions

# ── AndroidX / Jetpack ──────────────────────────────────────
-dontwarn androidx.**
-keep class androidx.** { *; }
-keep interface androidx.** { *; }

# ── WebView (not used, silence warning) ─────────────────────
-dontwarn android.webkit.**
