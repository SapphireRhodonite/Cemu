@file:OptIn(ExperimentalFoundationApi::class)

package info.cemu.cemu.common.ui.components

import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import androidx.compose.runtime.produceState
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.requiredSize
import info.cemu.cemu.common.ui.localization.tr
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.annotation.DrawableRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import info.cemu.cemu.R
import info.cemu.cemu.common.ui.theme.MelonFlesh
import info.cemu.cemu.common.ui.theme.MelonRind
import info.cemu.cemu.common.ui.theme.MelonWhite
import info.cemu.cemu.common.ui.theme.Watermelon
import info.cemu.cemu.nativeinterface.NativeGameTitles
import info.cemu.cemu.nativeinterface.NativeGameTitles.Game
import kotlinx.coroutines.flow.MutableStateFlow

data class TvInfo(
    val title: String,
    val eyebrow: String? = null,
    val body: String? = null,
    val value: String? = null,
    @param:DrawableRes val icon: Int? = null,
    val iconVector: ImageVector? = null,
    val choices: List<String> = emptyList(),
    val game: Game? = null,
    val facts: List<String> = emptyList(),
    val preview: TvPreview? = null,
)

sealed interface TvPreview {
    data class Overlay(val position: Int) : TvPreview
    data class InputOverlay(val alpha: Int) : TvPreview
    data class GamePad(val highlight: String?) : TvPreview
}

val LocalTvPreview = compositionLocalOf<TvPreview?> { null }

object TvPanel {
    val content = MutableStateFlow<TvInfo?>(null)

    fun show(info: TvInfo?) {
        content.value = info
    }
}

class SettingsRail(val selected: Int, val isRoot: Boolean, val onSelect: (Int) -> Unit, val exit: () -> Unit)

val LocalSettingsRail = compositionLocalOf<SettingsRail?> { null }
val LocalScreenTitle = compositionLocalOf<String?> { null }

@Composable
fun KeyCap(key: String) {
    val colors = Watermelon.colors
    val round = key.length <= 1
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(22.dp)
            .defaultMinSize(minWidth = if (round) 22.dp else 32.dp)
            .border(1.5.dp, colors.ink3, RoundedCornerShape(11.dp))
            .padding(horizontal = 6.dp),
    ) {
        Text(text = key, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = colors.ink, maxLines = 1)
    }
}

@Composable
fun Hint(key: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        KeyCap(key)
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Watermelon.colors.ink2, maxLines = 1)
    }
}

@Composable
fun HintBar(hints: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    if (hints.isEmpty()) return
    val colors = Watermelon.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .drawBehind { drawLine(colors.line, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
            .padding(horizontal = 18.dp),
    ) {
        hints.forEach { (key, label) -> Hint(key, label) }
    }
}

@Composable
fun MelonLogo(size: Dp, modifier: Modifier = Modifier) {
    val seed = Color(0xFF141317)
    androidx.compose.foundation.Canvas(modifier = modifier.size(size)) {
        val u = this.size.width / 32f
        fun half(r: Float, color: Color) = drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset((16f - r) * u, (11f - r) * u),
            size = Size(2 * r * u, 2 * r * u),
        )
        half(14f, MelonRind)
        half(12f, MelonWhite)
        half(10f, MelonFlesh)
        listOf(11.5f to 14.5f, 16f to 16.5f, 20.5f to 14.5f).forEach { (x, y) ->
            drawLine(seed, Offset(x * u, y * u), Offset(x * u, (y + 2.4f) * u), 1.8f * u, StrokeCap.Round)
        }
    }
}

@Composable
fun Wordmark(fontSize: TextUnit = 20.sp, logoSize: Dp = 30.dp) {
    val colors = Watermelon.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        if (logoSize > 0.dp) MelonLogo(logoSize)
        Text(
            text = buildAnnotatedString {
                append("Watermelon")
                withStyle(SpanStyle(color = colors.green)) { append("U") }
            },
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            color = colors.ink,
            maxLines = 1,
        )
    }
}

@Composable
fun ValueText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Watermelon.colors.flesh,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun MetaText(text: String, modifier: Modifier = Modifier, fontSize: TextUnit = 13.sp) {
    Text(text = text, modifier = modifier, fontSize = fontSize, fontWeight = FontWeight.Bold, color = Watermelon.colors.ink3)
}

@Composable
fun WatermelonSwitch(checked: Boolean, enabled: Boolean = true) {
    val colors = Watermelon.colors
    Box(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.45f)
            .size(width = 40.dp, height = 24.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (checked) Modifier.background(colors.green)
                else Modifier.border(2.dp, colors.edge, RoundedCornerShape(12.dp))
            ),
    ) {
        if (checked) {
            Box(
                Modifier
                    .padding(start = 19.dp, top = 3.dp)
                    .size(18.dp)
                    .background(Color.White, CircleShape)
            )
        } else {
            Box(
                Modifier
                    .padding(start = 6.dp, top = 6.dp)
                    .size(12.dp)
                    .background(colors.edge, CircleShape)
            )
        }
    }
}

fun Modifier.watermelonFocus(focused: Boolean, red: Color, surface: Color, radius: Dp = 12.dp): Modifier {
    if (!focused) return this
    val shape = RoundedCornerShape(radius)
    return this
        .background(surface, shape)
        .border(2.dp, red, shape)
}

@Composable
fun IconTile(@DrawableRes icon: Int, highlighted: Boolean, size: Dp = 28.dp) {
    val colors = Watermelon.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .background(if (highlighted) colors.greenSoft else colors.surf, RoundedCornerShape(9.dp)),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = if (highlighted) colors.greenText else colors.ink2,
            modifier = Modifier.size(size * 0.6f),
        )
    }
}

@Composable
fun IconTile(icon: ImageVector, highlighted: Boolean, size: Dp = 28.dp) {
    val colors = Watermelon.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .background(if (highlighted) colors.greenSoft else colors.surf, RoundedCornerShape(9.dp)),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlighted) colors.greenText else colors.ink2,
            modifier = Modifier.size(size * 0.62f),
        )
    }
}

@Composable
fun WatermelonRow(
    label: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    tvValue: String? = null,
    @DrawableRes icon: Int? = null,
    iconVector: ImageVector? = null,
    tvChoices: List<String> = emptyList(),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    compact: Boolean = false,
    alwaysShowDescription: Boolean = false,
    tvFacts: List<String> = emptyList(),
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val colors = Watermelon.colors
    val touchMode = LocalInputModeManager.current.inputMode == InputMode.Touch
    val eyebrow = LocalScreenTitle.current
    val preview = LocalTvPreview.current
    val focused by interactionSource.collectIsFocusedAsState()
    val pressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(focused, pressed, tvValue, label, description, tvFacts, preview, tvChoices) {
        if (focused || pressed) {
            TvPanel.show(
                TvInfo(
                    title = label,
                    eyebrow = eyebrow,
                    body = description,
                    value = tvValue,
                    icon = icon,
                    iconVector = iconVector,
                    choices = tvChoices,
                    facts = tvFacts,
                    preview = preview,
                )
            )
        }
    }

    val clickModifier = when {
        onClick != null -> Modifier.combinedClickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onLongClick = onLongClick,
            onClick = onClick,
        )

        else -> Modifier
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (compact) 36.dp else 46.dp)
            .watermelonFocus(focused, colors.red, colors.surf)
            .then(
                if (focused) Modifier
                else Modifier.drawBehind {
                    drawLine(colors.line, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
                }
            )
            .then(clickModifier)
            .alpha(if (enabled) 1f else 0.45f)
            .padding(horizontal = 12.dp, vertical = if (compact) 3.dp else 8.dp),
    ) {
        if (iconVector != null) IconTile(iconVector, focused, if (compact) 24.dp else 28.dp)
        else if (icon != null) IconTile(icon, focused, if (compact) 24.dp else 28.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                fontSize = if (compact) 14.sp else 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
            )
            if (description != null && (focused || touchMode || alwaysShowDescription)) {
                Text(text = description, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = colors.ink3, lineHeight = 16.sp)
            }
        }
        CompositionLocalProvider(LocalContentColor provides colors.ink2) {
            trailing()
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
        fontSize = 13.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Watermelon.colors.greenText,
    )
}

@Composable
fun PillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    key: String? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
    small: Boolean = false,
) {
    val colors = Watermelon.colors
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val height = if (small) 34.dp else 40.dp
    val shape = RoundedCornerShape(height / 2)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .height(height)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(if (primary) colors.redFill else colors.surf2, shape)
            .border(
                if (focused) 2.dp else 1.dp,
                if (focused) (if (primary) colors.ink else colors.red) else if (primary) colors.redFill else colors.edge,
                shape
            )
            .combinedClickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(start = if (key != null) 6.dp else 16.dp, end = 16.dp),
    ) {
        if (key != null) {
            if (primary) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(height - 10.dp)
                        .defaultMinSize(minWidth = height - 10.dp)
                        .background(Color.White.copy(alpha = 0.22f), RoundedCornerShape((height - 10.dp) / 2))
                        .padding(horizontal = 8.dp),
                ) {
                    Text(key, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            } else {
                KeyCap(key)
            }
        }
        if (icon != null) {
            Icon(painterResource(icon), null, tint = if (primary) Color.White else colors.ink2, modifier = Modifier.size(16.dp))
        }
        Text(
            text = label,
            fontSize = if (small) 13.sp else 15.sp,
            fontWeight = if (primary) FontWeight.ExtraBold else FontWeight.Bold,
            color = if (primary) Color.White else colors.ink,
            maxLines = 1,
        )
    }
}

@Composable
fun WatermelonChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = Watermelon.colors
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = RoundedCornerShape(15.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(30.dp)
            .clip(shape)
            .background(if (selected) colors.redFill else colors.surf2, shape)
            .border(
                if (focused) 2.dp else 1.dp,
                if (focused) (if (selected) colors.ink else colors.red) else if (selected) colors.redFill else colors.edge,
                shape
            )
            .combinedClickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp),
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else colors.ink2,
            maxLines = 1,
        )
    }
}

@Composable
fun BigIcon(icon: ImageVector, size: Dp = 96.dp) {
    val colors = Watermelon.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .background(colors.greenSoft, RoundedCornerShape(size / 3.4f)),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = colors.greenText, modifier = Modifier.size(size * 0.55f))
    }
}

@Composable
fun BigIcon(@DrawableRes icon: Int, warning: Boolean = false, size: Dp = 54.dp) {
    val colors = Watermelon.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .background(if (warning) colors.warnSoft else colors.greenSoft, RoundedCornerShape(16.dp)),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = if (warning) colors.warn else colors.greenText,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

@Composable
fun MelonCard(
    game: Game,
    width: Dp,
    focused: Boolean,
    modifier: Modifier = Modifier,
    showTitle: Boolean = true,
) {
    val colors = Watermelon.colors
    val shape = RoundedCornerShape(12.dp)
    val rind = (width.value / 21f).coerceAtLeast(4f).dp
    val white = (width.value / 34f).coerceAtLeast(3f).dp
    Column(
        modifier = modifier
            .width(width)
            .then(
                if (focused) Modifier.border(3.dp, colors.red, RoundedCornerShape(15.dp)).padding(5.dp)
                else Modifier.padding(5.dp)
            )
            .clip(shape)
            .background(colors.surf)
            .drawBehind {
                drawRect(MelonRind, Offset(0f, size.height - rind.toPx()), Size(size.width, rind.toPx()))
                drawRect(MelonWhite, Offset(0f, size.height - rind.toPx() - white.toPx()), Size(size.width, white.toPx()))
            },
    ) {
        val icon = game.icon
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(width - 10.dp),
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(width - 10.dp)
                    .background(colors.surf2),
            ) {
                Icon(painterResource(R.drawable.ic_question_mark), null, tint = colors.ink3, modifier = Modifier.size(width / 3))
            }
        }
        if (showTitle) {
            Text(
                text = game.name ?: "",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, top = 6.dp, bottom = rind + white + 6.dp),
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 15.sp,
                color = colors.ink,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Spacer(Modifier.height(rind + white))
        }
    }
}

@Composable
fun SeedBullet(text: String) {
    val colors = Watermelon.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier
                .size(width = 7.dp, height = 10.dp)
                .background(colors.seed, RoundedCornerShape(percent = 50))
        )
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.ink2)
    }
}

@Composable
fun TvScreen() {
    val colors = Watermelon.colors
    val info by TvPanel.content.collectAsState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .then(
                if (colors.isDark) Modifier
                else Modifier.drawBehind {
                    drawRect(MelonFlesh, Offset.Zero, Size(size.width, 13.dp.toPx()))
                    drawRect(MelonWhite, Offset.Zero, Size(size.width, 10.dp.toPx()))
                    drawRect(MelonRind, Offset.Zero, Size(size.width, 6.dp.toPx()))
                }
            ),
    ) {
        val current = info
        when {
            current == null -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MelonLogo(96.dp)
                Wordmark(fontSize = 34.sp, logoSize = 0.dp)
            }

            current.game != null -> TvGame(current)
            current.preview != null -> TvWithPreview(current, current.preview)
            else -> TvDetails(current)
        }
    }
}

object GameArt {
    private val cache = android.util.LruCache<Long, ImageBitmap>(4)
    private val missing = mutableSetOf<Long>()

    suspend fun bootImage(titleId: Long): ImageBitmap? {
        cache.get(titleId)?.let { return it }
        if (titleId in missing) return null
        val image = withContext(Dispatchers.IO) {
            val data = runCatching { NativeGameTitles.getBootImage(titleId) }.getOrNull() ?: return@withContext null
            if (data.size < 3) return@withContext null
            val width = data[0]
            val height = data[1]
            runCatching {
                android.graphics.Bitmap.createBitmap(data, 2, width, width, height, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
            }.getOrNull()
        }
        if (image == null) missing.add(titleId) else cache.put(titleId, image)
        return image
    }
}

@Composable
fun rememberBootImage(game: Game?): ImageBitmap? {
    val image by produceState<ImageBitmap?>(null, game?.titleId) {
        value = game?.let { GameArt.bootImage(it.titleId) }
    }
    return image
}

@Composable
fun GameBackdrop(game: Game, modifier: Modifier = Modifier, dim: Float = 0.5f, blur: Dp = 10.dp) {
    val colors = Watermelon.colors
    val boot = rememberBootImage(game)
    Box(modifier = modifier.background(colors.bg)) {
        when {
            boot != null -> Image(
                bitmap = boot,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(blur),
            )

            game.icon != null -> Image(
                bitmap = game.icon!!,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(28.dp),
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(colors.bg.copy(alpha = dim))
        )
    }
}

@Composable
private fun TvGame(info: TvInfo) {
    val game = info.game!!
    val colors = Watermelon.colors
    Box(modifier = Modifier.fillMaxSize()) {
        GameBackdrop(game, Modifier.fillMaxSize())
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp),
        ) {
            MelonCard(game = game, width = 170.dp, focused = false, showTitle = false)
            Text(
                text = game.name ?: "",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 38.sp,
                color = colors.ink,
                textAlign = TextAlign.Center,
            )
            val line = (listOfNotNull(info.eyebrow) + info.facts).joinToString(" · ")
            if (line.isNotEmpty()) {
                Text(line, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = colors.ink2, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun TvDetails(info: TvInfo) {
    val colors = Watermelon.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 56.dp),
    ) {
        when {
            info.iconVector != null -> BigIcon(info.iconVector)
            info.icon != null -> BigIcon(info.icon, size = 96.dp)
        }
        if (info.eyebrow != null) MetaText(info.eyebrow, fontSize = 14.sp)
        Text(
            text = info.title,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 35.sp,
            color = colors.ink,
            textAlign = TextAlign.Center,
        )
        if (info.body != null) {
            Text(info.body, fontSize = 16.sp, lineHeight = 23.sp, color = colors.ink2, textAlign = TextAlign.Center)
        }
        if (info.choices.isNotEmpty()) {
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 6.dp),
            ) {
                info.choices.forEach { choice ->
                    val selected = choice == info.value
                    Text(
                        text = choice,
                        modifier = Modifier
                            .background(if (selected) colors.redFill else colors.surf2, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else colors.ink2,
                    )
                }
            }
        } else if (info.value != null) {
            Text(
                text = info.value,
                modifier = Modifier
                    .background(colors.surf2, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.flesh,
            )
        }
        info.facts.forEach { SeedBullet(it) }
    }
}

@Composable
fun SettingsRailView(rail: SettingsRail, selectedFocus: FocusRequester) {
    val colors = Watermelon.colors
    val items = listOf(
        R.drawable.wmu_gear to tr("General"),
        R.drawable.wmu_pad to tr("Input"),
        R.drawable.wmu_display to tr("Graphics"),
        R.drawable.wmu_speaker to tr("Audio"),
        R.drawable.wmu_gauge to tr("Overlay"),
        R.drawable.wmu_usb to tr("USB devices"),
        R.drawable.wmu_user to tr("Account"),
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .width(210.dp)
            .fillMaxHeight()
            .background(colors.surf)
            .drawBehind { drawLine(colors.outline, Offset(size.width, 0f), Offset(size.width, size.height), 1.dp.toPx()) }
            .padding(start = 10.dp, end = 10.dp, top = 18.dp),
    ) {
        items.forEachIndexed { index, (icon, label) ->
            val selected = index == rail.selected
            val interactionSource = remember { MutableInteractionSource() }
            val focused by interactionSource.collectIsFocusedAsState()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (selected) colors.greenSoft else Color.Transparent)
                    .then(if (focused) Modifier.border(2.dp, colors.red, RoundedCornerShape(11.dp)) else Modifier)
                    .then(if (selected) Modifier.focusRequester(selectedFocus) else Modifier)
                    .combinedClickable(interactionSource = interactionSource, indication = null) {
                        if (!selected) rail.onSelect(index)
                    }
                    .padding(horizontal = 12.dp),
            ) {
                Icon(painterResource(icon), null, tint = if (selected) colors.ink else colors.ink2, modifier = Modifier.size(17.dp))
                Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (selected) colors.ink else colors.ink2, maxLines = 1)
            }
        }
    }
}

@Composable
private fun TvWithPreview(info: TvInfo, preview: TvPreview) {
    val colors = Watermelon.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(36.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 56.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(0.42f)) {
            if (info.eyebrow != null) MetaText(info.eyebrow, fontSize = 14.sp)
            Text(info.title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 31.sp, color = colors.ink)
            if (info.body != null) Text(info.body, fontSize = 15.sp, lineHeight = 22.sp, color = colors.ink2)
            if (info.value != null) Text(info.value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.flesh)
        }
        Box(modifier = Modifier.weight(0.58f)) {
            when (preview) {
                is TvPreview.Overlay -> OverlayPreview(preview.position)
                is TvPreview.InputOverlay -> InputOverlayPreview(preview.alpha)
                is TvPreview.GamePad -> GamePadPreview(preview.highlight)
            }
        }
    }
}

@Composable
private fun SceneBox(content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF5DB7E8))
            .drawBehind {
                val ground = size.height * 0.28f
                drawRect(Color(0xFF3AA65A), Offset(0f, size.height - ground), Size(size.width, ground))
                drawRect(Color(0xFF2F8A48), Offset(0f, size.height - ground), Size(size.width, 4.dp.toPx()))
                drawRoundRect(
                    Color.White,
                    Offset(size.width * 0.12f, size.height * 0.16f),
                    Size(size.width * 0.22f, size.height * 0.12f),
                    androidx.compose.ui.geometry.CornerRadius(size.height * 0.06f),
                )
                drawRoundRect(
                    Color.White,
                    Offset(size.width * 0.6f, size.height * 0.26f),
                    Size(size.width * 0.26f, size.height * 0.14f),
                    androidx.compose.ui.geometry.CornerRadius(size.height * 0.07f),
                )
            },
        content = content,
    )
}

@Composable
private fun OverlayPreview(position: Int) {
    SceneBox {
        val alignment = when (position) {
            1 -> Alignment.TopStart
            2 -> Alignment.TopCenter
            3 -> Alignment.TopEnd
            4 -> Alignment.BottomStart
            5 -> Alignment.BottomCenter
            6 -> Alignment.BottomEnd
            else -> null
        }
        if (alignment != null) {
            Text(
                text = "FPS 30\nCPU 41%",
                modifier = Modifier
                    .align(alignment)
                    .padding(10.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 16.sp,
            )
        }
    }
}

@Composable
private fun InputOverlayPreview(alpha: Int) {
    val a = (alpha / 255f).coerceIn(0.08f, 1f)
    @Composable
    fun androidx.compose.foundation.layout.BoxScope.OverlayButton(label: String, x: Dp, y: Dp, size: Dp = 34.dp, end: Boolean = true) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(if (end) Alignment.TopEnd else Alignment.TopStart)
                .padding(top = y, end = if (end) x else 0.dp, start = if (end) 0.dp else x)
                .size(size)
                .alpha(a)
                .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                .border(2.dp, Color.White, CircleShape),
        ) {
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
    SceneBox {
        OverlayButton("X", 52.dp, 92.dp)
        OverlayButton("A", 16.dp, 128.dp)
        OverlayButton("Y", 88.dp, 128.dp)
        OverlayButton("B", 52.dp, 164.dp)
        OverlayButton("R", 16.dp, 12.dp, 30.dp)
        OverlayButton("L", 16.dp, 12.dp, 30.dp, end = false)
        OverlayButton("", 20.dp, 120.dp, 70.dp, end = false)
    }
}

@Composable
private fun GamePadPreview(highlight: String?) {
    val colors = Watermelon.colors
    val key = highlight?.trim()?.uppercase()
    @Composable
    fun androidx.compose.foundation.layout.BoxScope.PadButton(label: String, x: Dp, y: Dp, size: Dp = 24.dp, shape: androidx.compose.ui.graphics.Shape = CircleShape, show: String = label) {
        val on = key == label
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(start = x, top = y)
                .size(width = if (shape == CircleShape) size else size * 2.4f, height = size)
                .background(if (on) colors.redFill else colors.padKey, shape),
        ) {
            if (show.isNotEmpty()) Text(show, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
    androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val k = (maxWidth / 380.dp).coerceAtMost(1.2f)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp * k),
        ) {
            Box(
                modifier = Modifier
                    .requiredSize(380.dp, 210.dp)
                    .graphicsLayer {
                        scaleX = k
                        scaleY = k
                    }
                    .background(colors.surf, RoundedCornerShape(40.dp))
                    .border(2.dp, colors.edge, RoundedCornerShape(40.dp)),
            ) {
                Box(
                    Modifier
                        .padding(start = 96.dp, top = 32.dp)
                        .size(width = 170.dp, height = 130.dp)
                        .background(colors.bg, RoundedCornerShape(10.dp))
                        .border(2.dp, colors.edge, RoundedCornerShape(10.dp))
                )
                PadButton("ZL", 28.dp, 6.dp, 16.dp, RoundedCornerShape(8.dp))
                PadButton("ZR", 276.dp, 6.dp, 16.dp, RoundedCornerShape(8.dp))
                PadButton("L", 24.dp, 30.dp, 40.dp, show = "L")
                PadButton("R", 314.dp, 30.dp, 40.dp, show = "R")
                val dpad = key in setOf("UP", "DOWN", "LEFT", "RIGHT")
                Box(
                    Modifier
                        .padding(start = 26.dp, top = 112.dp)
                        .size(width = 40.dp, height = 12.dp)
                        .background(if (dpad && (key == "LEFT" || key == "RIGHT")) colors.redFill else colors.padKey, RoundedCornerShape(3.dp))
                )
                Box(
                    Modifier
                        .padding(start = 40.dp, top = 98.dp)
                        .size(width = 12.dp, height = 40.dp)
                        .background(if (dpad && (key == "UP" || key == "DOWN")) colors.redFill else colors.padKey, RoundedCornerShape(3.dp))
                )
                PadButton("X", 306.dp, 96.dp)
                PadButton("A", 330.dp, 120.dp)
                PadButton("Y", 282.dp, 120.dp)
                PadButton("B", 306.dp, 144.dp)
                PadButton("+", 290.dp, 176.dp, 18.dp)
                PadButton("-", 76.dp, 176.dp, 18.dp)
            }
        }
    }
}
