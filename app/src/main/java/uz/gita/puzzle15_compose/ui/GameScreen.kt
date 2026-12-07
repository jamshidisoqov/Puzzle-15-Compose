package uz.gita.puzzle15_compose.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.gita.puzzle15_compose.R
import uz.gita.puzzle15_compose.ads.Ads
import uz.gita.puzzle15_compose.ads.findActivity
import uz.gita.puzzle15_compose.game.Board
import uz.gita.puzzle15_compose.game.Dir
import uz.gita.puzzle15_compose.ui.kit.BigButton
import uz.gita.puzzle15_compose.ui.kit.Chip
import uz.gita.puzzle15_compose.ui.kit.LocalHaptics
import uz.gita.puzzle15_compose.ui.kit.SoftButton
import uz.gita.puzzle15_compose.ui.kit.TopBar
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun GameScreen(vm: GameViewModel, onHome: () -> Unit) {
    val s by vm.ui.collectAsState()
    val ctx = LocalContext.current
    var peek by remember { mutableStateOf(false) }
    val title = if (vm.daily) stringResource(R.string.daily) else "${vm.size}×${vm.size}"
    val total = vm.size * vm.size - 1

    Box(Modifier.fillMaxSize().background(Paper)) {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            TopBar(title, onHome)
            Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(fmt(s.elapsedMs), Clay, icon = Icons.Rounded.Timer)
                Chip(stringResource(R.string.moves_n, s.board.moves), Sage, icon = Icons.Rounded.SwapHoriz)
            }
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { s.board.correct / total.toFloat() },
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(6.dp).clip(CircleShape),
                color = Sage, trackColor = Sand, strokeCap = StrokeCap.Round, drawStopIndicator = {},
            )
            Box(Modifier.weight(1f).fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                BoardView(s.board, vm.art, peek, onTap = vm::tap, onSwipe = vm::swipe)
            }
            Row(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SoftButton(stringResource(R.string.shuffle), Modifier.weight(1f), Icons.Rounded.Refresh) { vm.restart() }
                // Hold to look at the finished picture.
                Box(
                    Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(18.dp)).background(Ink)
                        .pointerInput(Unit) { detectTapGestures(onPress = { peek = true; tryAwaitRelease(); peek = false }) },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Visibility, null, tint = Paper)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.peek), color = Paper, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        AnimatedVisibility(s.won, enter = fadeIn(), exit = fadeOut()) {
            WinSheet(s, vm, onNext = { Ads.onBreak(ctx.findActivity()) { vm.restart() } }, onHome = { Ads.onBreak(ctx.findActivity(), onHome) })
        }
    }
}

@Composable
private fun BoardView(board: Board, art: Art, peek: Boolean, onTap: (Int) -> Unit, onSwipe: (Dir) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val haptics = LocalHaptics.current
    BoxWithConstraints(
        Modifier.fillMaxWidth().aspectRatio(1f).shadow(10.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
            .background(Sand).padding(8.dp)
            .pointerInput(board.size) {
                var acc = Offset.Zero
                detectDragGestures(
                    onDragStart = { acc = Offset.Zero },
                    onDragEnd = {
                        if (maxOf(abs(acc.x), abs(acc.y)) > 40f) {
                            onSwipe(if (abs(acc.x) > abs(acc.y)) (if (acc.x > 0) Dir.Right else Dir.Left) else (if (acc.y > 0) Dir.Down else Dir.Up))
                            if (haptics) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                ) { change, amount -> change.consume(); acc += amount }
            },
    ) {
        val n = board.size
        val gap = 6.dp
        val cell = (maxWidth - gap * (n - 1)) / n
        val density = LocalDensity.current
        val cellPx = with(density) { (cell + gap).toPx() }
        val boardPx = with(density) { maxWidth.toPx() }
        val cellDraw = with(density) { cell.toPx() }

        for (v in 1 until n * n) {
            val idx = board.tiles.indexOf(v)
            val home = v - 1
            val target = IntOffset(((idx % n) * cellPx).roundToInt(), ((idx / n) * cellPx).roundToInt())
            val pos by animateIntOffsetAsState(target, spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow), label = "t$v")
            val inPlace = idx == home
            Box(
                Modifier.offset { pos }.size(cell).clip(RoundedCornerShape(if (n >= 6) 8.dp else 12.dp))
                    .drawBehind {
                        if (art == Art.Classic) {
                            drawRect(if (inPlace) Sage else Clay)
                            drawRect(Color.White.copy(alpha = 0.10f), size = Size(size.width, size.height * 0.45f))
                        } else {
                            // Each tile shows its own slice of the full picture.
                            translate(-(home % n) * cellPx, -(home / n) * cellPx) { drawArt(art, Size(boardPx, boardPx)) }
                        }
                    }
                    .clickable(remember { MutableInteractionSource() }, indication = null) {
                        onTap(idx)
                        if (haptics) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                contentAlignment = if (art == Art.Classic) Alignment.Center else Alignment.TopStart,
            ) {
                if (art == Art.Classic) {
                    Text("$v", color = Color.White, fontSize = (cellDraw / density.density * 0.38f).sp, style = MaterialTheme.typography.headlineMedium)
                } else {
                    // Small number badge so picture mode stays solvable.
                    Text(
                        "$v", color = Color.White, style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(4.dp).clip(RoundedCornerShape(6.dp)).background(Ink.copy(alpha = 0.45f)).padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
        }
        if (peek) {
            Box(
                Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp)).background(Ink.copy(alpha = 0.9f)).drawBehind {
                    if (art != Art.Classic) drawArt(art, size)
                },
                contentAlignment = Alignment.Center,
            ) {
                if (art == Art.Classic) GoalGrid(n)
            }
        }
    }
}

@Composable
private fun GoalGrid(n: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (r in 0 until n) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (c in 0 until n) {
                val v = r * n + c + 1
                Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(if (v == n * n) Color.Transparent else Clay), contentAlignment = Alignment.Center) {
                    if (v < n * n) Text("$v", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun WinSheet(s: GameUi, vm: GameViewModel, onNext: () -> Unit, onHome: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Ink.copy(alpha = 0.55f)), contentAlignment = Alignment.Center) {
        AnimatedVisibility(true, enter = scaleIn(initialScale = 0.8f) + fadeIn()) {
            Column(
                Modifier.padding(28.dp).clip(RoundedCornerShape(32.dp)).background(Card).padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Rounded.EmojiEvents, null, tint = Mustard, modifier = Modifier.size(64.dp))
                Text(stringResource(R.string.solved), style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.result_line, fmt(s.elapsedMs), s.board.moves), color = InkSoft, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (s.saved?.newBest == true) Chip(stringResource(R.string.new_best), Mustard, icon = Icons.Rounded.EmojiEvents)
                    if (vm.daily && (s.saved?.streak ?: 0) > 0) Chip(stringResource(R.string.streak_n, s.saved!!.streak), Clay, icon = Icons.Rounded.LocalFireDepartment)
                }
                Spacer(Modifier.height(20.dp))
                if (!vm.daily) {
                    BigButton(stringResource(R.string.next_puzzle), Modifier.fillMaxWidth(), color = Clay, icon = Icons.Rounded.GridView, onClick = onNext)
                    Spacer(Modifier.height(10.dp))
                }
                SoftButton(stringResource(R.string.home), Modifier.fillMaxWidth(), Icons.Rounded.Home, onClick = onHome)
            }
        }
    }
}
