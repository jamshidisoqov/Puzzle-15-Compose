package uz.gita.puzzle15_compose

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import uz.gita.puzzle15_compose.ads.Ads
import uz.gita.puzzle15_compose.ui.Art
import uz.gita.puzzle15_compose.ui.GameScreen
import uz.gita.puzzle15_compose.ui.GameViewModel
import uz.gita.puzzle15_compose.ui.HomeScreen
import uz.gita.puzzle15_compose.ui.SlideTheme
import uz.gita.puzzle15_compose.ui.kit.LocalClickSound
import uz.gita.puzzle15_compose.ui.kit.LocalHaptics

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge(SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        Ads.start(this)
        setContent {
            val st by app.stats.collectAsState()
            SlideTheme {
                CompositionLocalProvider(LocalHaptics provides st.haptics, LocalClickSound provides { app.sounds.play(Sfx.Slide, 0.3f) }) {
                    val nav = rememberNavController()
                    NavHost(nav, "home", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) {
                        composable("home") {
                            HomeScreen(onPlay = { n, a -> nav.navigate("play/$n/${a.name}/false") }, onDaily = { a -> nav.navigate("play/4/${a.name}/true") })
                        }
                        composable(
                            "play/{n}/{art}/{daily}",
                            listOf(navArgument("n") { type = NavType.IntType }, navArgument("daily") { type = NavType.BoolType }),
                        ) { e ->
                            val n = e.arguments!!.getInt("n")
                            val art = Art.valueOf(e.arguments!!.getString("art")!!)
                            val daily = e.arguments!!.getBoolean("daily")
                            val application = LocalContext.current.applicationContext as Application
                            val vm: GameViewModel = viewModel(key = "$n-$art-$daily") { GameViewModel(application, n, daily, art) }
                            GameScreen(vm, onHome = { nav.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
