package info.cemu.cemu.common.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalWindowInfo
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.dropUnlessResumed
import info.cemu.cemu.R
import info.cemu.cemu.common.ui.localization.tr
import info.cemu.cemu.common.ui.theme.Watermelon

@Composable
fun defaultHints(): List<Pair<String, String>> = listOf("A" to tr("Select"), "B" to tr("Back"))

@Composable
fun ScreenContent(
    appBarText: String,
    snackbarHost: @Composable () -> Unit = {},
    navigateBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    contentModifier: Modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    contentVerticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(3.dp),
    contentHorizontalAlignment: Alignment.Horizontal = Alignment.Start,
    hints: List<Pair<String, String>> = defaultHints(),
    content: @Composable ColumnScope.() -> Unit,
) {
    ScreenContentGeneric(
        title = appBarText,
        appBarTitle = { DefaultAppBarTitle(appBarText) },
        snackbarHost = snackbarHost,
        navigateBack = navigateBack,
        actions = actions,
        hints = hints,
    ) {
        Column(
            verticalArrangement = contentVerticalArrangement,
            horizontalAlignment = contentHorizontalAlignment,
            modifier = contentModifier.verticalScroll(rememberScrollState()),
        ) {
            content()
        }
    }
}

@Composable
fun DefaultAppBarTitle(appBarText: String) {
    Text(
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        text = appBarText,
        fontSize = 20.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Watermelon.colors.ink,
    )
}

@Composable
fun ScreenContentLazy(
    appBarText: String,
    navigateBack: () -> Unit,
    snackbarHost: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    contentModifier: Modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    contentVerticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(3.dp),
    hints: List<Pair<String, String>> = defaultHints(),
    content: LazyListScope.() -> Unit,
) {
    ScreenContentGeneric(
        title = appBarText,
        snackbarHost = snackbarHost,
        appBarTitle = { DefaultAppBarTitle(appBarText) },
        navigateBack = navigateBack,
        actions = actions,
        hints = hints,
    ) {
        LazyColumn(
            verticalArrangement = contentVerticalArrangement,
            modifier = contentModifier,
        ) {
            content()
        }
    }
}

@Composable
fun ScreenContentLazy(
    appBarTitle: @Composable () -> Unit,
    navigateBack: () -> Unit,
    snackbarHost: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    contentModifier: Modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    contentVerticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(3.dp),
    title: String? = null,
    hints: List<Pair<String, String>> = defaultHints(),
    content: LazyListScope.() -> Unit,
) {
    ScreenContentGeneric(
        title = title,
        snackbarHost = snackbarHost,
        appBarTitle = appBarTitle,
        navigateBack = navigateBack,
        actions = actions,
        hints = hints,
    ) {
        LazyColumn(
            verticalArrangement = contentVerticalArrangement,
            modifier = contentModifier,
        ) {
            content()
        }
    }
}

@Composable
fun WatermelonHeader(
    title: @Composable () -> Unit,
    navigateBack: (() -> Unit)?,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = Watermelon.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 8.dp, end = 12.dp, top = 8.dp),
    ) {
        if (navigateBack != null) {
            IconButton(onClick = dropUnlessResumed { navigateBack() }, modifier = Modifier.size(40.dp)) {
                Icon(
                    painter = painterResource(R.drawable.wmu_back),
                    contentDescription = tr("Back"),
                    tint = colors.ink2,
                    modifier = Modifier.size(20.dp),
                )
            }
        } else {
            Spacer(Modifier.size(10.dp))
        }
        Box(modifier = Modifier.weight(1f)) { title() }
        CompositionLocalProvider(LocalContentColor provides colors.ink2) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                actions()
            }
        }
    }
}

@Composable
private fun ScreenContentGeneric(
    title: String?,
    navigateBack: () -> Unit,
    appBarTitle: @Composable () -> Unit,
    snackbarHost: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    hints: List<Pair<String, String>>,
    content: @Composable () -> Unit,
) {
    val colors = Watermelon.colors
    LaunchedEffect(title) {
        if (title != null) TvPanel.show(TvInfo(title = title))
    }
    val rail = LocalSettingsRail.current
    val showRail = rail != null && LocalConfiguration.current.screenWidthDp >= 700
    val railFocus = remember { FocusRequester() }
    var contentHasFocus by remember { mutableStateOf(false) }
    BackHandler(enabled = showRail && rail?.isRoot == true) {
        if (contentHasFocus && runCatching { railFocus.requestFocus() }.getOrDefault(false)) return@BackHandler
        rail?.exit?.invoke()
    }
    CompositionLocalProvider(LocalScreenTitle provides title) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bg)
        ) {
            if (showRail) SettingsRailView(rail!!, railFocus)
            Scaffold(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                containerColor = colors.bg,
                snackbarHost = snackbarHost,
                topBar = { WatermelonHeader(title = appBarTitle, navigateBack = navigateBack, actions = actions) },
                bottomBar = { HintBar(hints) },
            ) { scaffoldPadding ->
                val contentFocus = remember { FocusRequester() }
                val windowFocused = LocalWindowInfo.current.isWindowFocused
                var initialFocusDone by rememberSaveable { mutableStateOf(false) }
                LaunchedEffect(windowFocused) {
                    var attempts = 0
                    while (windowFocused && !initialFocusDone && attempts < 10) {
                        delay(150)
                        runCatching { contentFocus.requestFocus() }
                        attempts++
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(scaffoldPadding)
                        .onFocusChanged {
                            contentHasFocus = it.hasFocus
                            if (it.hasFocus) initialFocusDone = true
                        }
                        .focusRequester(contentFocus)
                        .focusGroup()
                ) {
                    content()
                }
            }
        }
    }
}
