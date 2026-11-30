package com.example.ui

import android.app.Activity
import android.app.DownloadManager
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import com.example.viewmodel.BrowserTab
import com.example.viewmodel.BrowserViewModel
import com.example.viewmodel.Screen
import com.example.viewmodel.WarningInfo
import com.example.viewmodel.WarningType
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import kotlinx.coroutines.delay

private val IosBlue = Color(0xFF007AFF)

private fun glassDomain(url: String): String {
    if (url.isBlank() || url == "about:blank") return ""
    return url.removePrefix("https://").removePrefix("http://").removePrefix("www.")
        .substringBefore("/").substringBefore("?")
}

/** Colours + style for every floating control (picked in Settings > Surface style). */
private class GlassLook(val style: String, val surface: Color, val solid: Color)

private fun Modifier.glass(backdrop: Backdrop, look: GlassLook): Modifier = when (look.style) {
    "solid" -> this
        .shadow(6.dp, RoundedCornerShape(percent = 50))
        .background(look.solid, RoundedCornerShape(percent = 50))
    "frosted" -> this.drawBackdrop(
        backdrop = backdrop,
        shape = { RoundedCornerShape(percent = 50) },
        effects = {
            vibrancy()
            blur(16f.dp.toPx())
        },
        onDrawSurface = { drawRect(look.surface.copy(alpha = 0.6f)) }
    )
    else -> this.drawBackdrop(
        backdrop = backdrop,
        shape = { RoundedCornerShape(percent = 50) },
        effects = {
            vibrancy()
            blur(6f.dp.toPx())
            lens(10f.dp.toPx(), 20f.dp.toPx())
        },
        onDrawSurface = { drawRect(look.surface) }
    )
}

/** Springy press-down scale (iOS-style squish) driven by an interaction source. */
@Composable
private fun pressScale(source: MutableInteractionSource, pressedScale: Float): Float {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring<Float>(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "pressScale"
    )
    return scale
}

/** Fades + slides its content up, one after another (index * 70 ms). */
@Composable
private fun Reveal(index: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 70L)
        shown = true
    }
    AnimatedVisibility(
        visible = shown,
        modifier = modifier,
        enter = fadeIn(tween(450)) + slideInVertically(
            animationSpec = tween(500, easing = FastOutSlowInEasing),
            initialOffsetY = { it / 4 }
        )
    ) {
        content()
    }
}

@Composable
fun GlassBrowserScreen(
    viewModel: BrowserViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    remember { GlassPrefs.load(context) }

    val activeTab by viewModel.activeTab.collectAsState()
    val isPrivate by viewModel.isPrivateMode.collectAsState()
    val tabsList by viewModel.tabs.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val urlInput by viewModel.urlInput.collectAsState()
    val suggestions by viewModel.searchSuggestions.collectAsState()
    val warningInfo by viewModel.warningInfo.collectAsState()
    val areBarsVisible by viewModel.areBarsVisible.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val isBookmarked by remember(activeTab?.url) { viewModel.isCurrentPageBookmarked() }
        .collectAsState(initial = false)

    val focusManager = LocalFocusManager.current
    val addressFocusRequester = remember { FocusRequester() }
    val backdrop = rememberLayerBackdrop()

    val isSystemDark = isSystemInDarkTheme()
    val isDarkTheme = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemDark
    }
    val isDark = isPrivate || isDarkTheme

    val bgPrimary = if (isDark) Color(0xFF151517) else Color(0xFFF2F2F7)
    val textPrimary = if (isDark) Color.White else Color.Black
    val textSecondary = if (isDark) Color(0xFF8E8E93) else Color(0xFF636366)

    val look = GlassLook(
        style = GlassPrefs.surfaceStyle,
        surface = if (isDark) Color(0xFF1C1C1E).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.35f),
        solid = if (isDark) Color(0xFF2C2C2E) else Color.White
    )

    LaunchedEffect(isSearching) {
        if (isSearching) {
            runCatching { addressFocusRequester.requestFocus() }
        }
    }

    val currentTab = activeTab
    val isStartPage = currentTab?.url == "about:blank" || currentTab?.url?.isBlank() == true
    val showFullBar = areBarsVisible || isSearching || isStartPage

    Box(modifier = modifier.fillMaxSize().background(bgPrimary)) {
        // Everything inside this Box is what the glass controls "see" through themselves.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
        ) {
            Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                if (currentTab != null) {
                    if (isStartPage) {
                        GlassStartPage(
                            viewModel = viewModel,
                            isDark = isDark,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        BrowserWebView(
                            tab = currentTab,
                            viewModel = viewModel,
                            onScrollChanged = { scrollY, oldScrollY ->
                                val delta = scrollY - oldScrollY
                                if (scrollY <= 5) {
                                    viewModel.areBarsVisible.value = true
                                } else if (delta > 15) {
                                    viewModel.areBarsVisible.value = false
                                } else if (delta < -15) {
                                    viewModel.areBarsVisible.value = true
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = IosBlue)
                    }
                }

                if (isSearching) {
                    AddressSuggestionsOverlay(
                        suggestions = suggestions,
                        isPrivate = isDark,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        bgPrimary = bgPrimary,
                        onSuggestionSelect = { query ->
                            viewModel.urlInput.value = query
                            viewModel.handleUrlSubmit(query)
                            focusManager.clearFocus()
                        }
                    )
                }
            }
        }

        // Full floating bar: springs up from the bottom, drifts away when you scroll down
        AnimatedVisibility(
            visible = showFullBar,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(
                animationSpec = spring<IntOffset>(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it }
            ) + fadeIn(tween(220)),
            exit = slideOutVertically(
                animationSpec = tween(260, easing = FastOutSlowInEasing),
                targetOffsetY = { it }
            ) + fadeOut(tween(180))
        ) {
            GlassBottomBar(
                viewModel = viewModel,
                backdrop = backdrop,
                look = look,
                tab = currentTab,
                tabCount = tabsList.size,
                isSearching = isSearching,
                urlInput = urlInput,
                isBookmarked = isBookmarked,
                textSecondary = textSecondary,
                textPrimary = textPrimary,
                focusRequester = addressFocusRequester
            )
        }

        // Collapsed state while scrolling a page: the "..." button pops in with a bounce
        AnimatedVisibility(
            visible = !showFullBar,
            modifier = Modifier.align(Alignment.BottomEnd),
            enter = scaleIn(
                animationSpec = spring<Float>(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
                initialScale = 0.3f
            ) + fadeIn(tween(150)),
            exit = scaleOut(
                animationSpec = tween(160),
                targetScale = 0.3f
            ) + fadeOut(tween(120))
        ) {
            Box(modifier = Modifier.navigationBarsPadding().padding(16.dp)) {
                GlassMoreButton(
                    viewModel = viewModel,
                    backdrop = backdrop,
                    look = look,
                    tab = currentTab,
                    tabCount = tabsList.size,
                    isBookmarked = isBookmarked
                )
            }
        }

        if (warningInfo.type != WarningType.NONE) {
            SafeBrowsingAlert(
                warningInfo = warningInfo,
                isPrivate = isDark,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                onDismiss = { viewModel.warningInfo.value = WarningInfo() }
            )
        }
    }
}

@Composable
private fun GlassCircleButton(
    backdrop: Backdrop,
    look: GlassLook,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction, 0.86f)
    Box(
        modifier = modifier
            .size(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .glass(backdrop, look)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun MenuTile(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 11.sp)
    }
}

/** The "..." button together with its popup menu (used in the full bar and the collapsed state). */
@Composable
private fun GlassMoreButton(
    viewModel: BrowserViewModel,
    backdrop: Backdrop,
    look: GlassLook,
    tab: BrowserTab?,
    tabCount: Int,
    isBookmarked: Boolean
) {
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }
    val url = tab?.url ?: ""
    val hasPage = url.isNotBlank() && url != "about:blank"
    val canForward = tab?.canGoForward == true

    Box {
        GlassCircleButton(
            backdrop = backdrop,
            look = look,
            onClick = { showMenu = true },
            modifier = Modifier.testTag("toolbar_more_button")
        ) {
            Icon(
                imageVector = Icons.Filled.MoreHoriz,
                contentDescription = "More",
                tint = IosBlue,
                modifier = Modifier.size(22.dp)
            )
        }
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            shape = RoundedCornerShape(24.dp)
        ) {
            DropdownMenuItem(
                text = { Text("New tab") },
                onClick = {
                    showMenu = false
                    viewModel.addNewTab("about:blank")
                },
                leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text("History") },
                onClick = {
                    showMenu = false
                    viewModel.currentScreen.value = Screen.BookmarksHistory
                },
                leadingIcon = { Icon(Icons.Filled.History, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text("Downloads") },
                onClick = {
                    showMenu = false
                    runCatching {
                        context.startActivity(
                            Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                },
                leadingIcon = { Icon(Icons.Filled.Download, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text("Forward") },
                enabled = canForward,
                onClick = {
                    showMenu = false
                    viewModel.goForward()
                },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text("Share") },
                enabled = hasPage,
                onClick = {
                    showMenu = false
                    val send = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, url)
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(send, "Share URL"))
                },
                leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text(if (isBookmarked) "Remove bookmark" else "Add bookmark") },
                enabled = hasPage,
                onClick = {
                    showMenu = false
                    viewModel.toggleCurrentPageBookmark()
                },
                leadingIcon = {
                    Icon(
                        if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = null
                    )
                }
            )
            DropdownMenuItem(
                text = { Text("Close browser") },
                onClick = {
                    showMenu = false
                    (context as? Activity)?.finish()
                },
                leadingIcon = { Icon(Icons.Filled.Close, contentDescription = null) }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MenuTile(Icons.Filled.Tab, "Tabs ($tabCount)") {
                    showMenu = false
                    viewModel.currentScreen.value = Screen.TabSwitcher
                }
                MenuTile(Icons.Outlined.Book, "Bookmarks") {
                    showMenu = false
                    viewModel.currentScreen.value = Screen.BookmarksHistory
                }
                MenuTile(Icons.Outlined.Settings, "Settings") {
                    showMenu = false
                    viewModel.currentScreen.value = Screen.Settings
                }
            }
        }
    }
}

@Composable
private fun GlassBottomBar(
    viewModel: BrowserViewModel,
    backdrop: Backdrop,
    look: GlassLook,
    tab: BrowserTab?,
    tabCount: Int,
    isSearching: Boolean,
    urlInput: String,
    isBookmarked: Boolean,
    textPrimary: Color,
    textSecondary: Color,
    focusRequester: FocusRequester
) {
    val focusManager = LocalFocusManager.current
    val url = tab?.url ?: ""
    val hasPage = url.isNotBlank() && url != "about:blank"
    val canBack = tab?.canGoBack == true

    val pillInteraction = remember { MutableInteractionSource() }
    val pillScale = pressScale(pillInteraction, 0.96f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button slides away while typing, so the pill smoothly grows
        AnimatedVisibility(
            visible = !isSearching,
            enter = fadeIn(tween(220)) + expandHorizontally(),
            exit = fadeOut(tween(140)) + shrinkHorizontally()
        ) {
            Row {
                GlassCircleButton(
                    backdrop = backdrop,
                    look = look,
                    enabled = canBack,
                    onClick = { viewModel.goBack() },
                    modifier = Modifier.testTag("toolbar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (canBack) IosBlue else textSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }
        }

        // Address pill
        val pillBase = Modifier
            .weight(1f)
            .height(52.dp)
            .graphicsLayer {
                val s = if (isSearching) 1f else pillScale
                scaleX = s
                scaleY = s
            }
            .glass(backdrop, look)
        val pillModifier = if (isSearching) {
            pillBase
        } else {
            pillBase.clickable(
                interactionSource = pillInteraction,
                indication = null
            ) {
                viewModel.urlInput.value = if (hasPage) url else ""
                viewModel.isSearching.value = true
            }
        }

        Row(
            modifier = pillModifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (hasPage || isSearching) Icons.Filled.Language else Icons.Filled.Explore,
                contentDescription = "Site",
                tint = textSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))

            if (isSearching) {
                BasicTextField(
                    value = urlInput,
                    onValueChange = { viewModel.urlInput.value = it },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .testTag("address_text_input"),
                    textStyle = TextStyle(color = textPrimary, fontSize = 15.sp),
                    cursorBrush = SolidColor(IosBlue),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Go
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            viewModel.handleUrlSubmit(urlInput)
                            focusManager.clearFocus()
                        }
                    ),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (urlInput.isEmpty()) {
                                Text(
                                    text = "Search or enter website",
                                    color = textSecondary,
                                    fontSize = 15.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                if (urlInput.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = "Clear",
                        tint = textSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { viewModel.urlInput.value = "" }
                    )
                }
            } else {
                Text(
                    text = if (hasPage) glassDomain(url) else "Search or enter...",
                    fontSize = 15.sp,
                    color = if (hasPage) textPrimary else textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                if (hasPage) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Reload",
                        tint = textSecondary,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { viewModel.reload() }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // "..." and "Cancel" swap with a pop + fade
        AnimatedContent(
            targetState = isSearching,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.8f)) togetherWith
                    (fadeOut(tween(120)) + scaleOut(targetScale = 0.8f))
            },
            label = "trailingControl"
        ) { searching ->
            if (searching) {
                Text(
                    text = "Cancel",
                    color = IosBlue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            viewModel.isSearching.value = false
                            viewModel.urlInput.value = url
                            focusManager.clearFocus()
                        }
                        .testTag("search_cancel_button")
                )
            } else {
                GlassMoreButton(
                    viewModel = viewModel,
                    backdrop = backdrop,
                    look = look,
                    tab = tab,
                    tabCount = tabCount,
                    isBookmarked = isBookmarked
                )
            }
        }
    }
}

@Composable
private fun GlassStartPage(
    viewModel: BrowserViewModel,
    isDark: Boolean,
    textPrimary: Color,
    textSecondary: Color,
    modifier: Modifier = Modifier
) {
    val gradient = if (isDark) {
        listOf(Color(0xFF1E1428), Color(0xFF111726), Color(0xFF1A151F))
    } else {
        listOf(Color(0xFFFBE5E5), Color(0xFFFFF0E6), Color(0xFFEBE3F5), Color(0xFFE1F5FE))
    }
    // Opaque card colours (a translucent colour + shadow made an ugly inner box before)
    val cardBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFFAF7F7)
    val cardBorder = if (isDark) Color.White.copy(alpha = 0.1f) else Color(0xFFE6E0E0)

    Column(
        modifier = modifier
            .background(Brush.verticalGradient(gradient))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 56.dp, bottom = 140.dp)
    ) {
        Reveal(index = 0) {
            Text(
                text = "Surfora",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        Reveal(index = 1) {
            Text(
                text = "Favorites",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        val favorites = listOf(
            Triple("Google", "https://www.google.com", "G"),
            Triple("Wikipedia", "https://www.wikipedia.org", "W"),
            Triple("YouTube", "https://www.youtube.com", "Y"),
            Triple("9to5Mac", "https://9to5mac.com", "9"),
            Triple("GitHub", "https://github.com", "H")
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            favorites.forEachIndexed { i, fav ->
                var loaded by remember { mutableStateOf(false) }
                val tileInteraction = remember { MutableInteractionSource() }
                val tileScale = pressScale(tileInteraction, 0.88f)
                Reveal(index = 2 + i, modifier = Modifier.weight(1f)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = tileScale
                                scaleY = tileScale
                            }
                            .clickable(
                                interactionSource = tileInteraction,
                                indication = null
                            ) {
                                viewModel.urlInput.value = fav.second
                                viewModel.handleUrlSubmit(fav.second)
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(cardBg)
                                .border(1.dp, cardBorder, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!loaded) {
                                Text(
                                    text = fav.third,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else Color(0xFF037EEB)
                                )
                            }
                            AsyncImage(
                                model = "https://www.google.com/s2/favicons?sz=128&domain=${glassDomain(fav.second)}",
                                contentDescription = fav.first,
                                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(6.dp)),
                                onState = { state -> loaded = state is AsyncImagePainter.State.Success }
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = fav.first,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = textPrimary.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Reveal(index = 7) {
            Text(
                text = "Privacy Report",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        Reveal(index = 8) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(cardBg)
                    .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF1C1C1E) else Color(0xFFE5E5EA)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Shield",
                        tint = Color(0xFF34C759),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Safe Browsing on",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Surfora warns you about unsecured and known malicious sites.",
                        fontSize = 13.sp,
                        color = textSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}
