package com.petalworks.verdance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.petalworks.verdance.attribution.AttributionRoot
import com.petalworks.verdance.audio.Sfx
import com.petalworks.verdance.audio.SoundManager
import com.petalworks.verdance.data.GameStorage
import com.petalworks.verdance.data.UpgradeId
import com.petalworks.verdance.telemetry.Telemetry
import com.petalworks.verdance.ui.screens.GameScreen
import com.petalworks.verdance.ui.screens.HowToScreen
import com.petalworks.verdance.ui.screens.MenuScreen
import com.petalworks.verdance.ui.screens.ScoresScreen
import com.petalworks.verdance.ui.screens.SettingsScreen
import com.petalworks.verdance.ui.screens.ShopScreen
import com.petalworks.verdance.ui.screens.SplashScreen
import com.petalworks.verdance.ui.theme.VerdanceTheme

private sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data object Game : Screen
    data object Shop : Screen
    data object Scores : Screen
    data object HowTo : Screen
    data object Settings : Screen
}

class MainActivity : ComponentActivity() {

    private lateinit var sound: SoundManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()

        val storage = GameStorage(applicationContext)
        Telemetry.init(applicationContext, BuildConfig.VERSION_NAME)

        // Crashlytics smoke test, debug builds only:
        // adb shell am start -n com.petalworks.verdance/.MainActivity --ez crashNow true
        if (BuildConfig.DEBUG && intent?.getBooleanExtra("crashNow", false) == true) {
            throw RuntimeException("Crashlytics smoke test")
        }

        sound = SoundManager(applicationContext).apply {
            applySettings(storage.sfxEnabled, storage.vibrationEnabled)
        }

        setContent {
            VerdanceTheme {
                AttributionRoot { VerdanceApp(storage = storage, sound = sound) }
            }
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onDestroy() {
        super.onDestroy()
        sound.release()
    }
}

@Composable
private fun VerdanceApp(storage: GameStorage, sound: SoundManager) {
    var screen by remember { mutableStateOf<Screen>(Screen.Splash) }

    var bestScore by remember { mutableIntStateOf(storage.bestScore) }
    var coins by remember { mutableIntStateOf(storage.coins) }
    var tiers by remember { mutableStateOf(storage.upgrades().asMap()) }
    var history by remember { mutableStateOf(storage.loadHistory()) }
    var totalRuns by remember { mutableIntStateOf(storage.totalRuns) }
    var totalCoinsEver by remember { mutableIntStateOf(storage.totalCoinsEver) }
    var sfx by remember { mutableStateOf(storage.sfxEnabled) }
    var vibration by remember { mutableStateOf(storage.vibrationEnabled) }
    var difficulty by remember { mutableStateOf(storage.difficulty) }

    fun refreshFromStorage() {
        bestScore = storage.bestScore
        coins = storage.coins
        tiers = storage.upgrades().asMap()
        history = storage.loadHistory()
        totalRuns = storage.totalRuns
        totalCoinsEver = storage.totalCoinsEver
    }

    BackHandler(enabled = screen !is Screen.Menu && screen !is Screen.Splash) {
        refreshFromStorage()
        screen = Screen.Menu
    }

    when (screen) {
        Screen.Splash -> SplashScreen(onContinue = { screen = Screen.Menu })

        Screen.Menu -> MenuScreen(
            bestScore = bestScore,
            coins = coins,
            difficulty = difficulty,
            onPlay = { screen = Screen.Game },
            onShop = { screen = Screen.Shop },
            onScores = { refreshFromStorage(); screen = Screen.Scores },
            onHowTo = { storage.seenHowTo = true; screen = Screen.HowTo },
            onSettings = { screen = Screen.Settings },
        )

        Screen.Game -> GameScreen(
            storage = storage,
            sound = sound,
            onExit = { refreshFromStorage(); screen = Screen.Menu },
            onShop = { refreshFromStorage(); screen = Screen.Shop },
        )

        Screen.Shop -> ShopScreen(
            coins = coins,
            tiers = tiers,
            onBuy = { id: UpgradeId ->
                if (storage.buy(id)) {
                    sound.play(Sfx.BLOOM)
                    sound.vibrate(20)
                    Telemetry.event("upgrade_purchased", "upgrade_id" to id.name.lowercase(), "coins_left" to storage.coins)
                    refreshFromStorage()
                }
            },
            onBack = { refreshFromStorage(); screen = Screen.Menu },
        )

        Screen.Scores -> ScoresScreen(
            bestScore = bestScore,
            totalRuns = totalRuns,
            totalCoinsEver = totalCoinsEver,
            history = history,
            onBack = { screen = Screen.Menu },
        )

        Screen.HowTo -> HowToScreen(onBack = { screen = Screen.Menu })

        Screen.Settings -> SettingsScreen(
            sfx = sfx,
            vibration = vibration,
            difficulty = difficulty,
            onToggleSfx = {
                sfx = !sfx
                storage.sfxEnabled = sfx
                sound.applySettings(sfx, vibration)
                Telemetry.event("settings_changed", "key" to "sfx", "value" to sfx.toString())
            },
            onToggleVibration = {
                vibration = !vibration
                storage.vibrationEnabled = vibration
                sound.applySettings(sfx, vibration)
                sound.vibrate(30)
                Telemetry.event("settings_changed", "key" to "vibration", "value" to vibration.toString())
            },
            onCycleDifficulty = {
                difficulty = difficulty.next()
                storage.difficulty = difficulty
                Telemetry.event("settings_changed", "key" to "difficulty", "value" to difficulty.name)
            },
            onBack = { screen = Screen.Menu },
        )
    }
}
