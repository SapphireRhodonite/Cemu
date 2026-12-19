@file:OptIn(ExperimentalMaterial3Api::class)

package info.cemu.cemu.games.list

import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.AnimatedVisibility
import android.content.Context
import android.content.Intent
import android.provider.DocumentsContract
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import info.cemu.cemu.R
import info.cemu.cemu.common.ui.components.BigIcon
import info.cemu.cemu.common.ui.components.HintBar
import info.cemu.cemu.common.ui.components.MelonCard
import info.cemu.cemu.common.ui.components.MetaText
import info.cemu.cemu.common.ui.components.PillButton
import info.cemu.cemu.common.ui.components.SearchToolbarInput
import info.cemu.cemu.common.ui.components.TvInfo
import info.cemu.cemu.common.ui.components.TvPanel
import info.cemu.cemu.common.ui.components.WatermelonChip
import info.cemu.cemu.common.ui.components.WatermelonRow
import info.cemu.cemu.common.ui.components.WatermelonSwitch
import info.cemu.cemu.common.ui.components.Wordmark
import info.cemu.cemu.common.ui.extensions.showMessage
import info.cemu.cemu.common.ui.localization.regionToString
import info.cemu.cemu.common.ui.localization.tr
import info.cemu.cemu.common.ui.theme.Watermelon
import info.cemu.cemu.nativeinterface.NativeActiveSettings
import info.cemu.cemu.nativeinterface.NativeGameTitles
import info.cemu.cemu.nativeinterface.NativeGameTitles.Game
import info.cemu.cemu.provider.DocumentsProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

private enum class GameFilter { All, Favorites, Recent }

private fun Game.lastPlayedKey(): Int = lastPlayedYear * 10000 + lastPlayedMonth * 100 + lastPlayedDay

@Composable
fun playTimeText(minutes: Int): String = when {
    minutes <= 0 -> tr("New")
    minutes < 60 -> tr("{0} min", minutes)
    minutes % 60 == 0 -> tr("{0} h", minutes / 60)
    else -> tr("{0} h {1} min", minutes / 60, minutes % 60)
}

@Composable
fun gameTvInfo(game: Game): TvInfo {
    val facts = buildList {
        add("v" + game.version)
        add(regionToString(game.region))
        if (game.dlc > 0) add(tr("DLC") + " " + game.dlc)
        if (game.isFavorite) add(tr("Favorite"))
    }
    return TvInfo(title = game.name ?: "", eyebrow = playTimeText(game.minutesPlayed), game = game, facts = facts)
}

@Composable
fun GamesListScreen(
    gamesListViewModel: GamesListViewModel = viewModel(),
    goToGameDetails: (Game) -> Unit,
    goToGameEditProfile: (Game) -> Unit,
    startGame: (Game) -> Unit,
    goToSettings: () -> Unit,
    goToTitleManager: () -> Unit,
    goToGraphicPacks: () -> Unit,
    goToAboutCemu: () -> Unit,
    tryCreateShortcut: (Game) -> Boolean,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var refreshing by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val gameSearchQuery by gamesListViewModel.filterText.collectAsStateWithLifecycle()
    val allGames by gamesListViewModel.games.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = Watermelon.colors

    var filter by rememberSaveable { mutableStateOf(GameFilter.All) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var focusedPath by rememberSaveable { mutableStateOf<String?>(null) }
    var focusTick by remember { mutableStateOf(0) }
    var optionsFor by remember { mutableStateOf<Game?>(null) }
    var showAppMenu by rememberSaveable { mutableStateOf(false) }
    var shaderDialogFor by remember { mutableStateOf<Game?>(null) }

    val games = when (filter) {
        GameFilter.All -> allGames
        GameFilter.Favorites -> allGames.filter { it.isFavorite }
        GameFilter.Recent -> allGames.filter { it.lastPlayedYear > 0 }.sortedByDescending { it.lastPlayedKey() }
    }
    val focusedGame = games.firstOrNull { it.path == focusedPath } ?: games.firstOrNull()
    val focusedInfo = focusedGame?.let { gameTvInfo(it) }

    LaunchedEffect(focusedInfo, focusTick) {
        TvPanel.show(focusedInfo)
    }

    val state = rememberPullToRefreshState()

    LaunchedEffect(lifecycleState) {
        if (lifecycleState == Lifecycle.State.RESUMED && gamesListViewModel.gamePathsHaveChanged())
            gamesListViewModel.refreshGames()
    }

    DisposableEffect(lifecycleOwner) {
        onDispose {
            gamesListViewModel.setFilterText("")
        }
    }

    val openCemuFolder = {
        if (!tryOpenCemuFolder(context)) {
            snackbarHostState.showMessage(coroutineScope, tr("Failed to open Cemu folder"))
        }
    }
    val shareLogFile = shareLogFile@{
        if (!logFileExists()) {
            snackbarHostState.showMessage(coroutineScope, tr("Log file doesn't exist"))
            return@shareLogFile
        }
        if (!tryShareLogFile(context)) {
            snackbarHostState.showMessage(coroutineScope, tr("Failed to open log file"))
        }
    }

    Scaffold(
        containerColor = colors.bg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = Modifier.onPreviewKeyEvent { event ->
            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            when (event.key) {
                Key.ButtonY -> {
                    focusedGame?.let { optionsFor = it }
                    focusedGame != null
                }

                Key.ButtonX -> {
                    showAppMenu = true
                    true
                }

                Key.ButtonStart -> {
                    focusedGame?.let(startGame)
                    focusedGame != null
                }

                else -> false
            }
        },
    ) { scaffoldPadding ->
        Row(
            modifier = Modifier
                .padding(scaffoldPadding)
                .fillMaxSize()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (searching) {
                    LibrarySearchBar(
                        query = gameSearchQuery,
                        onValueChange = gamesListViewModel::setFilterText,
                        close = {
                            gamesListViewModel.setFilterText("")
                            searching = false
                        },
                    )
                } else {
                    LibraryHeader(
                        search = { searching = true },
                        openMenu = { showAppMenu = true },
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 4.dp),
                ) {
                    WatermelonChip(tr("All"), filter == GameFilter.All) { filter = GameFilter.All }
                    WatermelonChip(tr("Favorites"), filter == GameFilter.Favorites) { filter = GameFilter.Favorites }
                    WatermelonChip(tr("Recent"), filter == GameFilter.Recent) { filter = GameFilter.Recent }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .pullToRefresh(
                            isRefreshing = refreshing,
                            state = state,
                            onRefresh = {
                                coroutineScope.launch {
                                    refreshing = true
                                    gamesListViewModel.refreshGames()
                                    delay(1500)
                                    refreshing = false
                                }
                            },
                        ),
                ) {
                    if (allGames.isEmpty() && gameSearchQuery.isEmpty()) {
                        EmptyLibrary(goToSettings = goToSettings)
                    } else {
                        GameGrid(
                            games = games,
                            onFocused = {
                                focusedPath = it.path
                                focusTick++
                            },
                            startGame = startGame,
                            openOptions = { optionsFor = it },
                        )
                    }
                    PullToRefreshDefaults.Indicator(
                        modifier = Modifier.align(Alignment.TopCenter),
                        isRefreshing = refreshing,
                        state = state,
                        containerColor = colors.surf,
                        color = colors.fill,
                    )
                }
                HintBar(
                    buildList {
                        if (focusedGame != null) {
                            add("A" to tr("Play"))
                            add("Y" to tr("Options"))
                        }
                        add("X" to tr("Menu"))
                    }
                )
            }
        }
    }

    optionsFor?.let { game ->
        GameOptionsSheet(
            game = game,
            onDismissRequest = { optionsFor = null },
            setFavorite = { gamesListViewModel.setGameTitleFavorite(game, it) },
            editProfile = { goToGameEditProfile(game) },
            removeShaderCaches = { shaderDialogFor = game },
            aboutTitle = { goToGameDetails(game) },
            createShortcut = {
                if (!tryCreateShortcut(game)) {
                    snackbarHostState.showMessage(coroutineScope, tr("Couldn't create shortcut for game"))
                }
            },
        )
    }

    if (showAppMenu) {
        AppMenuSheet(
            onDismissRequest = { showAppMenu = false },
            goToSettings = goToSettings,
            goToGraphicPacks = goToGraphicPacks,
            goToTitleManager = goToTitleManager,
            openCemuFolder = openCemuFolder,
            shareLogFile = shareLogFile,
            goToAboutCemu = goToAboutCemu,
        )
    }

    shaderDialogFor?.let { game ->
        ShaderCachesConfirmationDialog(
            gameName = game.name ?: "",
            onDismissRequest = { shaderDialogFor = null },
            onConfirm = {
                gamesListViewModel.removeShadersForGame(game)
                snackbarHostState.showMessage(coroutineScope, tr("Shader caches removed"))
                shaderDialogFor = null
            },
        )
    }
}

@Composable
private fun LibraryHeader(
    search: () -> Unit,
    openMenu: () -> Unit,
) {
    val colors = Watermelon.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 18.dp, end = 10.dp, top = 12.dp),
    ) {
        Wordmark()
        Spacer(Modifier.weight(1f))
        IconButton(onClick = search) {
            Icon(painterResource(R.drawable.wmu_search), tr("Search games"), tint = colors.ink2, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = openMenu) {
            Icon(painterResource(R.drawable.wmu_grid), tr("Menu"), tint = colors.ink2, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun LibrarySearchBar(query: String, onValueChange: (String) -> Unit, close: () -> Unit) {
    val colors = Watermelon.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 14.dp, end = 10.dp, top = 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .background(colors.surf, RoundedCornerShape(20.dp))
                .padding(horizontal = 6.dp),
        ) {
            SearchToolbarInput(
                value = query,
                hint = tr("Search games"),
                onValueChange = onValueChange,
                trailingIcon = {
                    Icon(
                        painterResource(R.drawable.wmu_search),
                        null,
                        tint = colors.ink3,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(18.dp),
                    )
                },
            )
        }
        IconButton(onClick = close) {
            Icon(painterResource(R.drawable.wmu_close), tr("Close"), tint = colors.ink2, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun GameGrid(
    games: List<Game>,
    onFocused: (Game) -> Unit,
    startGame: (Game) -> Unit,
    openOptions: (Game) -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    val windowFocused = LocalWindowInfo.current.isWindowFocused
    var initialFocusDone by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(games.isNotEmpty(), windowFocused) {
        if (games.isNotEmpty() && windowFocused && !initialFocusDone) {
            delay(100)
            initialFocusDone = runCatching { firstFocus.requestFocus() }.isSuccess
        }
    }
    LazyVerticalGrid(
        modifier = Modifier.fillMaxSize(),
        columns = GridCells.Adaptive(132.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        itemsIndexed(items = games, key = { _, game -> game.path }) { index, game ->
            val interactionSource = remember { MutableInteractionSource() }
            val focused by interactionSource.collectIsFocusedAsState()
            LaunchedEffect(focused) {
                if (focused) onFocused(game)
            }
            val bubble = remember { MutableTransitionState(false) }
            LaunchedEffect(focused) {
                if (focused) {
                    delay(5000)
                    bubble.targetState = true
                } else {
                    bubble.targetState = false
                }
            }
            Box(modifier = Modifier.animateItem()) {
                MelonCard(
                    game = game,
                    width = 132.dp,
                    focused = focused,
                    modifier = Modifier
                        .then(if (index == 0) Modifier.focusRequester(firstFocus) else Modifier)
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { startGame(game) },
                            onLongClick = { openOptions(game) },
                        ),
                )
                if (bubble.currentState || bubble.targetState) {
                    GameBubble(game = game, state = bubble)
                }
            }
        }
    }
}

@Composable
private fun GameBubble(game: Game, state: MutableTransitionState<Boolean>) {
    val bubbleHeight = 74.dp
    val offset = with(LocalDensity.current) { IntOffset(0, -(bubbleHeight - 6.dp).roundToPx()) }
    Popup(
        alignment = Alignment.TopCenter,
        offset = offset,
        properties = PopupProperties(focusable = false),
    ) {
        AnimatedVisibility(
            visibleState = state,
            enter = scaleIn(
                initialScale = 0.2f,
                transformOrigin = TransformOrigin(0.5f, 1f),
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 380f),
            ) + fadeIn(tween(160)),
            exit = scaleOut(
                targetScale = 0.5f,
                transformOrigin = TransformOrigin(0.5f, 1f),
                animationSpec = tween(110),
            ) + fadeOut(tween(110)),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .height(bubbleHeight - 12.dp)
                        .background(BubbleColor, RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    BubbleStat(playTimeText(game.minutesPlayed), tr("Played"))
                    BubbleStat("v" + game.version, tr("Version"))
                    BubbleStat(regionToString(game.region), tr("Region"))
                }
                androidx.compose.foundation.Canvas(modifier = Modifier.size(width = 22.dp, height = 12.dp)) {
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width / 2f, size.height)
                        close()
                    }
                    drawPath(path, BubbleColor)
                }
            }
        }
    }
}

private val BubbleColor = androidx.compose.ui.graphics.Color(0xFFFAFAF8)

@Composable
private fun BubbleStat(value: String, label: String) {
    Column {
        Text(value, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = androidx.compose.ui.graphics.Color(0xFFC8372F), maxLines = 1)
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color(0xFF5E6E60), maxLines = 1)
    }
}

@Composable
private fun EmptyLibrary(goToSettings: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 48.dp),
    ) {
        BigIcon(R.drawable.wmu_folder)
        Text(tr("No games yet"), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Watermelon.colors.ink)
        Text(
            tr("Add the folder where your Wii U games are in Settings › General › Add game path. Every folder inside it is scanned."),
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Watermelon.colors.ink2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        PillButton(label = tr("Settings"), key = "A", primary = true, onClick = goToSettings)
    }
}

@Composable
private fun SheetRow(
    label: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailing: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
) {
    WatermelonRow(label = label, modifier = modifier, icon = icon, onClick = onClick, enabled = enabled, trailing = trailing)
}

@Composable
private fun WatermelonSheet(title: String, onDismissRequest: () -> Unit, content: @Composable (Modifier) -> Unit) {
    val colors = Watermelon.colors
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.bg,
        scrimColor = colors.scrim,
        sheetMaxWidth = Dp.Unspecified,
        dragHandle = null,
    ) {
        val firstRow = remember { FocusRequester() }
        LaunchedEffect(Unit) {
            delay(150)
            runCatching { firstRow.requestFocus() }
        }
        Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 16.dp)) {
            Text(
                title,
                modifier = Modifier.padding(start = 6.dp, bottom = 6.dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.ink,
            )
            content(Modifier.focusRequester(firstRow))
            HintBar(listOf("A" to tr("Select"), "B" to tr("Close")))
        }
    }
}

@Composable
private fun GameOptionsSheet(
    game: Game,
    onDismissRequest: () -> Unit,
    setFavorite: (Boolean) -> Unit,
    editProfile: () -> Unit,
    removeShaderCaches: () -> Unit,
    aboutTitle: () -> Unit,
    createShortcut: () -> Unit,
) {
    val hasCaches = rememberSaveable(game.titleId) { NativeGameTitles.titleHasShaderCacheFiles(game.titleId) }
    var favorite by remember(game) { mutableStateOf(game.isFavorite) }
    fun then(block: () -> Unit) = {
        onDismissRequest()
        block()
    }
    WatermelonSheet(title = game.name ?: "", onDismissRequest = onDismissRequest) { first ->
        SheetRow(tr("Favorite"), R.drawable.wmu_heart, modifier = first, onClick = {
            favorite = !favorite
            setFavorite(favorite)
        }) { WatermelonSwitch(favorite) }
        SheetRow(tr("Edit game profile"), R.drawable.wmu_sliders, then(editProfile))
        SheetRow(tr("Remove shader caches"), R.drawable.wmu_broom, then(removeShaderCaches), enabled = hasCaches)
        SheetRow(tr("About title"), R.drawable.wmu_info, then(aboutTitle))
        SheetRow(tr("Create shortcut"), R.drawable.wmu_shortcut, then(createShortcut))
    }
}

@Composable
private fun AppMenuSheet(
    onDismissRequest: () -> Unit,
    goToSettings: () -> Unit,
    goToGraphicPacks: () -> Unit,
    goToTitleManager: () -> Unit,
    openCemuFolder: () -> Unit,
    shareLogFile: () -> Unit,
    goToAboutCemu: () -> Unit,
) {
    fun then(block: () -> Unit) = {
        onDismissRequest()
        block()
    }
    WatermelonSheet(title = tr("Menu"), onDismissRequest = onDismissRequest) { first ->
        SheetRow(tr("Settings"), R.drawable.wmu_gear, then(goToSettings), modifier = first)
        SheetRow(tr("Graphic packs"), R.drawable.wmu_package, then(goToGraphicPacks))
        SheetRow(tr("Title manager"), R.drawable.wmu_box, then(goToTitleManager))
        SheetRow(tr("Open WatermelonU folder"), R.drawable.wmu_folder, then(openCemuFolder))
        SheetRow(tr("Share log file"), R.drawable.wmu_share, then(shareLogFile))
        SheetRow(tr("About WatermelonU"), R.drawable.wmu_info, then(goToAboutCemu))
    }
}

@Composable
private fun ShaderCachesConfirmationDialog(
    gameName: String,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        title = { Text(tr("Remove shader caches")) },
        text = { Text(tr("Remove the shader caches for {0}?", gameName)) },
        dismissButton = { TextButton(onClick = onDismissRequest) { Text(tr("No")) } },
        onDismissRequest = onDismissRequest,
        confirmButton = { TextButton(onClick = onConfirm) { Text(tr("Yes")) } },
    )
}

private const val LOG_FILE_NAME = "log.txt"

private fun logFileExists(): Boolean {
    return File(NativeActiveSettings.getUserDataPath()).resolve(LOG_FILE_NAME).isFile
}

private fun tryShareLogFile(context: Context): Boolean {
    try {
        val fileUri = DocumentsContract.buildDocumentUri(
            DocumentsProvider.AUTHORITY,
            DocumentsProvider.ROOT_ID + "/$LOG_FILE_NAME"
        )

        val documentFile = DocumentFile.fromSingleUri(context, fileUri)!!

        val intent = Intent(Intent.ACTION_SEND)
            .setDataAndType(documentFile.uri, "text/plain")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .putExtra(Intent.EXTRA_STREAM, documentFile.uri)

        context.startActivity(Intent.createChooser(intent, null))

        return true
    } catch (_: Exception) {
        return false
    }
}

private fun tryOpenCemuFolder(context: Context): Boolean {
    try {
        val intent = Intent(Intent.ACTION_VIEW)
            .addCategory(Intent.CATEGORY_DEFAULT)
            .addFlags(
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                        or Intent.FLAG_GRANT_READ_URI_PERMISSION
                        or Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
                        or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        intent.data = DocumentsContract.buildRootUri(
            DocumentsProvider.AUTHORITY,
            DocumentsProvider.ROOT_ID
        )
        context.startActivity(intent)

        return true
    } catch (_: Exception) {
        return false
    }
}
