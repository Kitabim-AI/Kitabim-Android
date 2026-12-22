package com.ktabimai.mobileapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Kitabim() }
    }
}

enum class Page(val title: String, val icon: Int, val mode: SearchMode? = null) {
    Home("باش بەت", R.drawable.ic_house),
    Library("كۇتۇپخانا", R.drawable.ic_library_big, SearchMode.Book),
    Chat("زېرەكچاق", R.drawable.ic_bot, SearchMode.Question),
    Graph("بىلىم گىرافى", R.drawable.ic_network),
    Dictionary("لۇغەت", R.drawable.ic_book_a, SearchMode.Dictionary),
    Quran("قۇرئان كەرىم", R.drawable.ic_book_open, SearchMode.Quran),
    Join("ئالاقىلىشىڭ", R.drawable.ic_heart_handshake)
}

val kitabimFont = FontFamily(Font(R.font.kitabim))

@Composable
fun Kitabim() {
    val systemDark = isSystemInDarkTheme()
    var dark by rememberSaveable { mutableStateOf(systemDark) }
    var splash by rememberSaveable { mutableStateOf(true) }
    var menu by rememberSaveable { mutableStateOf(false) }
    var page by rememberSaveable { mutableStateOf(Page.Home) }
    var mode by rememberSaveable { mutableStateOf(SearchMode.Question) }
    var query by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current
    fun navigate(target: Page) {
        focus.clearFocus()
        menu = false
        page = target
        query = ""
        submitted = ""
        mode = target.mode ?: SearchMode.Question
    }
    BackHandler(menu || page != Page.Home) {
        if (menu) menu = false else navigate(Page.Home)
    }
    val colors = if (dark) darkColorScheme(primary = Color(0xFF5DBCF0), surface = Color(0xFF10192C))
        else lightColorScheme(primary = Color(0xFF0369A1), surface = Color(0xFFFCFDFE))
    val view = LocalView.current
    val lightBars = !dark && !splash
    SideEffect {
        val window = (view.context as? ComponentActivity)?.window
        if (window != null) {
            val bars = androidx.core.view.WindowCompat.getInsetsController(window, view)
            bars.isAppearanceLightStatusBars = lightBars
            bars.isAppearanceLightNavigationBars = lightBars
        }
    }
    MaterialTheme(colorScheme = colors) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            ProvideTextStyle(TextStyle(fontFamily = kitabimFont, fontSize = 16.sp,
                lineHeight = 26.sp, color = colors.onSurface)) {
                if (splash) {
                    LaunchedEffect(Unit) { delay(1400); splash = false }
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        Image(painterResource(R.drawable.launch), null, Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds)
                        val size = minOf(maxWidth * .13f, maxHeight * .055f)
                        Box(Modifier.align(Alignment.TopCenter).offset(y = maxHeight * .8165f)
                            .size(maxWidth * .13f, maxHeight * .055f)
                            .background(Color(0xFF3D243B), RoundedCornerShape(50)), Alignment.Center) {
                            CircularProgressIndicator(Modifier.size(size * .7f), color = Color.White)
                        }
                    }
                } else {
                    val background = if (dark) listOf(Color(0xFF070C1D), Color(0xFF152338), Color(0xFF111027))
                        else listOf(Color(0xFFFAF6EC), Color(0xFFE7F6F9), Color(0xFFF2F0FA))
                    Column(Modifier.fillMaxSize().background(Brush.linearGradient(background))
                        .safeDrawingPadding()) {
                        Row(Modifier.fillMaxWidth().background(colors.surface).height(60.dp)
                            .padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Row(Modifier.weight(1f).clickable { navigate(Page.Home) },
                                verticalAlignment = Alignment.CenterVertically) {
                                Image(painterResource(R.drawable.logo), "باش بەت", Modifier.size(36.dp))
                                Spacer(Modifier.width(7.dp))
                                Wordmark(23)
                            }
                            HeaderButton(R.drawable.ic_search, "كىتاب ئىزدەش") { navigate(Page.Library) }
                            HeaderButton(if (dark) R.drawable.ic_moon else R.drawable.ic_sun, "رەڭ") {
                                dark = !dark
                            }
                            HeaderButton(if (menu) R.drawable.ic_x else R.drawable.ic_menu, "تىزىملىك") {
                                focus.clearFocus()
                                menu = !menu
                            }
                        }
                        HorizontalDivider(color = colors.primary.copy(alpha = .15f))
                        Box(Modifier.weight(1f)) {
                            key(page) {
                                Screen(page, mode, query, submitted,
                                    onMode = { mode = it; submitted = "" },
                                    onInput = { query = it; submitted = "" },
                                    submit = {
                                        focus.clearFocus()
                                        if (mode.accepts(query)) {
                                            if (mode == SearchMode.Question) page = Page.Chat
                                            submitted = query.trim()
                                            if (page == Page.Chat) query = ""
                                        }
                                    })
                            }
                            if (menu) {
                                Box(Modifier.fillMaxSize().background(Color.Black.copy(.24f))
                                    .clickable { menu = false })
                                Column(Modifier.padding(top = 12.dp).fillMaxWidth().background(colors.surface)
                                    .verticalScroll(rememberScrollState()).padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Page.entries.forEach { target ->
                                        val active = target == page
                                        Row(Modifier.fillMaxWidth().background(
                                            if (active) colors.primary else Color.Transparent,
                                            RoundedCornerShape(16.dp)).clickable { navigate(target) }
                                            .heightIn(min = 48.dp).padding(horizontal = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically) {
                                            val ink = if (active) colors.onPrimary else colors.onSurface
                                            Icon(painterResource(target.icon), null, Modifier.size(20.dp), tint = ink)
                                            Spacer(Modifier.width(12.dp))
                                            Text(target.title, color = ink)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderButton(icon: Int, label: String, action: () -> Unit) {
    IconButton(onClick = action, modifier = Modifier.size(44.dp)) {
        Box(Modifier.size(36.dp).border(1.dp, MaterialTheme.colorScheme.primary.copy(.15f),
            RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), label, Modifier.size(21.dp), tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun Wordmark(size: Int) {
    Text(buildAnnotatedString {
        append("Kitabim")
        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append(".AI") }
    }, style = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr,
        fontSize = size.sp, lineHeight = (size * 1.3).sp), maxLines = 1)
}
