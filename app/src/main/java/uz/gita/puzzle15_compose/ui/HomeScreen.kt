package uz.gita.puzzle15_compose.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import uz.gita.puzzle15_compose.App
import uz.gita.puzzle15_compose.R
import uz.gita.puzzle15_compose.SIZES
import uz.gita.puzzle15_compose.ads.Ads
import uz.gita.puzzle15_compose.ads.BannerAd
import uz.gita.puzzle15_compose.ads.findActivity
import uz.gita.puzzle15_compose.app
import uz.gita.puzzle15_compose.ui.kit.BigButton
import uz.gita.puzzle15_compose.ui.kit.Tile

@Composable
fun HomeScreen(onPlay: (size: Int, art: Art) -> Unit, onDaily: (Art) -> Unit) {
    val ctx = LocalContext.current
    val st by ctx.app.stats.collectAsState()
    val scope = rememberCoroutineScope()
    var settings by remember { mutableStateOf(false) }
    val art = runCatching { Art.valueOf(st.art) }.getOrDefault(Art.Classic)

    Column(Modifier.fillMaxSize().background(Paper)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 22.dp)) {
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displayLarge, modifier = Modifier.weight(1f))
                IconButton({ settings = true }) { Icon(Icons.Rounded.Settings, null, tint = Ink) }
            }
            Text(stringResource(R.string.tagline), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(22.dp))

            // Daily puzzle card.
            Tile({ onDaily(art) }, Modifier.fillMaxWidth(), color = Ink, corner = 28.dp) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CalendarToday, null, tint = Mustard, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.daily).uppercase(), color = Mustard, style = MaterialTheme.typography.labelMedium)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(if (st.dailyDone) R.string.daily_done else R.string.daily_sub), color = Paper, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocalFireDepartment, null, tint = Clay, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.streak_n, st.liveStreak), color = Paper.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Box(Modifier.size(60.dp).clip(CircleShape).background(if (st.dailyDone) Sage else Clay), contentAlignment = Alignment.Center) {
                        Icon(if (st.dailyDone) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(34.dp))
                    }
                }
            }

            Spacer(Modifier.height(26.dp))
            SectionLabel(stringResource(R.string.board_size))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SIZES.forEach { n ->
                    val sel = n == st.size
                    val best = st.best[n]
                    Tile(
                        { scope.launch { ctx.app.set(App.SIZE, n) } }, Modifier.weight(1f).height(84.dp),
                        color = if (sel) Clay else Card, border = if (sel) ClayDeep else Sand, corner = 20.dp,
                    ) {
                        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text("$n×$n", style = MaterialTheme.typography.titleLarge, color = if (sel) Color.White else Ink)
                            Text(
                                if (best?.exists == true) fmt(best.timeMs) else "—",
                                style = MaterialTheme.typography.labelMedium, color = if (sel) Color.White.copy(alpha = 0.85f) else InkSoft,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionLabel(stringResource(R.string.style))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Art.entries.forEach { a ->
                    val sel = a == art
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Tile({ scope.launch { ctx.app.set(App.ART, a.name) } }, Modifier.size(78.dp), color = Card, border = if (sel) Ink else Color.Transparent, corner = 20.dp) {
                            Box(Modifier.fillMaxSize().padding(if (sel) 4.dp else 0.dp).clip(RoundedCornerShape(16.dp))) {
                                Canvas(Modifier.fillMaxSize()) { drawArt(a, size) }
                                if (a == Art.Classic) Text("15", Modifier.align(Alignment.Center), color = Color.White, style = MaterialTheme.typography.headlineMedium)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(a.title), style = MaterialTheme.typography.labelMedium, color = if (sel) Ink else InkSoft)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat(stringResource(R.string.solved_total), "${st.solved}", Modifier.weight(1f))
                Stat(stringResource(R.string.best_moves), st.best[st.size]?.moves?.takeIf { it > 0 }?.toString() ?: "—", Modifier.weight(1f))
            }
            Spacer(Modifier.height(22.dp))
            BigButton(stringResource(R.string.play), Modifier.fillMaxWidth(), color = Clay, icon = Icons.Rounded.PlayArrow, height = 62.dp) { onPlay(st.size, art) }
            Spacer(Modifier.height(20.dp))
        }
        BannerAd(Modifier.navigationBarsPadding())
    }
    if (settings) SettingsDialog { settings = false }
}

val Art.title: Int
    get() = when (this) {
        Art.Classic -> R.string.art_classic
        Art.Sunset -> R.string.art_sunset
        Art.Ocean -> R.string.art_ocean
        Art.Aurora -> R.string.art_aurora
        Art.Mosaic -> R.string.art_mosaic
    }

@Composable
private fun SectionLabel(text: String) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelMedium, color = InkSoft, modifier = Modifier.padding(bottom = 10.dp))
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(20.dp)).border(1.5.dp, Sand, RoundedCornerShape(20.dp)).padding(16.dp)) {
        Text(value, style = MaterialTheme.typography.headlineLarge)
        Text(label, style = MaterialTheme.typography.labelMedium, color = InkSoft)
    }
}

@Composable
private fun SettingsDialog(onClose: () -> Unit) {
    val ctx = LocalContext.current
    val st by ctx.app.stats.collectAsState()
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = { TextButton(onClose) { Text(stringResource(R.string.ok)) } },
        title = { Text(stringResource(R.string.settings)) },
        containerColor = Card,
        text = {
            Column {
                ToggleRow(Icons.AutoMirrored.Rounded.VolumeUp, stringResource(R.string.sound), st.sound) { scope.launch { ctx.app.set(App.SOUND, it) } }
                ToggleRow(Icons.Rounded.Vibration, stringResource(R.string.haptics), st.haptics) { scope.launch { ctx.app.set(App.HAPTICS, it) } }
                if (Ads.privacyOptionsRequired(ctx)) TextButton({ ctx.findActivity()?.let(Ads::showPrivacyOptions) }) {
                    Icon(Icons.Rounded.PrivacyTip, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.privacy_ads))
                }
            }
        },
    )
}

@Composable
private fun ToggleRow(icon: ImageVector, title: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Icon(icon, null, tint = Clay)
        Spacer(Modifier.width(12.dp))
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Switch(value, onChange)
    }
}
