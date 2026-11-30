package com.example.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

private val IosBlue = Color(0xFF007AFF)

private fun glassDomain(url: String): String {
    if (url.isBlank() || url == "about:blank") return ""
    return url.removePrefix("https://").removePrefix("http://").removePrefix("www.")
        .substringBefore("/").substringBefore("?")
}

/** Liquid glass surface: blur + refraction of whatever is behind it (see layerBackdrop). */
private fun Modifier.glass(backdrop: Backdrop, surface: Color): Modifier =
    drawBackdrop(
        backdrop = backdrop,
        shape = { RoundedCornerShape(percent = 50) },
        effects = {
            vibrancy()
            blur(6f.dp.toPx())
            lens(10f.dp.toPx(), 20f.dp.toPx())
        },
        onDrawSurface = { drawRect(surface) }
    )

@Composable
fun GlassBrowserScreen(
    viewModel: BrowserViewModel,
    modifier: Modifier = Modifier
) {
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

    LaunchedEffect(isSearching) {
        if (isSearching) {
            runCatching { addressFocusRequester.requestFocus() }
        }
    }

    val currentTab = activeTab
    val isStartPage = currentTab?.url == "about:blank" || currentTab?.url?.isBlank() == true

    Box(modifier = modifier.fillMaxSize().background(bgPrimary)) {
        Column(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = areBarsVisible,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                MinimalTopBar(
                    activeTab = currentTab,
                    isPrivate = isDark,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    onReload = { viewModel.reload() },
                    onSettings = { viewModel.currentScreen.value = Screen.Settings }
                )
            }

            // Everything inside this Box is what the glass bar "sees" through itself.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .layerBackdrop(backdrop)
            ) {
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

        // Floating liquid glass bar (sibling of the backdrop layer, so it never captures itself)
        AnimatedVisibility(
            visible = areBarsVisible || isSearching || isStartPage,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            GlassBottomBar(
                viewModel = viewModel,
                backdrop = backdrop,
                isDark = isDark,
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
    surface: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .glass(backdrop, surface)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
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
private fun GlassBottomBar(
    viewModel: BrowserViewModel,
    backdrop: Backdrop,
    isDark: Boolean,
    tab: BrowserTab?,
    tabCount: Int,
    isSearching: Boolean,
    urlInput: String,
    isBookmarked: Boolean,
    textPrimary: Color,
    textSecondary: Color,
    focusRequester: FocusRequester
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val surface = if (isDark) Color(0xFF1C1C1E).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.35f)
    val url = tab?.url ?: ""
    val hasPage = url.isNotBlank() && url != "about:blank"
    val canBack = tab?.canGoBack == true
    val canForward = tab?.canGoForward == true
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!isSearching) {
            GlassCircleButton(
                backdrop = backdrop,
                surface = surface,
                enabled = canBack,
                onClick = { viewModel.goBack() },
                modifier = Modifier.testTag("toolbar_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (canBack) IosBlue else textSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Address pill
        val pillBase = Modifier
            .weight(1f)
            .height(52.dp)
            .glass(backdrop, surface)
        val pillModifier = if (isSearching) {
            pillBase
        } else {
            pillBase.clickable(
                interactionSource = remember { MutableInteractionSource() },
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
            val secure = !isSearching && url.startsWith("https://")
            Icon(
                imageVector = if (secure) Icons.Filled.Lock else Icons.Filled.Search,
                contentDescription = "Search status",
                tint = if (secure) Color(0xFF34C759) else textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))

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
                    text = if (hasPage) glassDomain(url) else "Search or enter website",
                    fontSize = 15.sp,
                    color = if (hasPage) textPrimary else textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (isSearching) {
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
            // Tabs
            GlassCircleButton(
                backdrop = backdrop,
                surface = surface,
                onClick = { viewModel.currentScreen.value = Screen.TabSwitcher },
                modifier = Modifier.testTag("toolbar_tabs_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .border(1.8.dp, IosBlue, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tabCount.toString(),
                        color = IosBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // More menu
            Box {
                GlassCircleButton(
                    backdrop = backdrop,
                    surface = surface,
                    onClick = { showMenu = true },
                    modifier = Modifier.testTag("toolbar_more_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreHoriz,
                        contentDescription = "More",
                        tint = IosBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("New Tab") },
                        onClick = {
                            showMenu = false
                            viewModel.addNewTab("about:blank")
                        },
                        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) }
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
                        text = { Text(if (isBookmarked) "Remove Bookmark" else "Add Bookmark") },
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
                        text = { Text("Bookmarks & History") },
                        onClick = {
                            showMenu = false
                            viewModel.currentScreen.value = Screen.BookmarksHistory
                        },
                        leadingIcon = { Icon(Icons.Outlined.Book, contentDescription = null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Settings") },
                        onClick = {
                            showMenu = false
                            viewModel.currentScreen.value = Screen.Settings
                        },
                        leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null) }
                    )
                }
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
    val cardBg = if (isDark) Color(0xFF2C2C2E).copy(alpha = 0.8f) else Color.White.copy(alpha = 0.7f)
    val cardBorder = if (isDark) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.6f)

    Column(
        modifier = modifier
            .background(Brush.verticalGradient(gradient))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 24.dp, bottom = 120.dp)
    ) {
        Text(
            text = "Favorites",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary,
            modifier = Modifier.padding(vertical = 8.dp)
        )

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
            favorites.forEach { fav ->
                var loaded by remember { mutableStateOf(false) }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            viewModel.urlInput.value = fav.second
                            viewModel.handleUrlSubmit(fav.second)
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .shadow(2.dp, RoundedCornerShape(14.dp))
                            .background(cardBg, RoundedCornerShape(14.dp))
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

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Privacy Report",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(16.dp))
                .background(cardBg, RoundedCornerShape(16.dp))
                .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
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
