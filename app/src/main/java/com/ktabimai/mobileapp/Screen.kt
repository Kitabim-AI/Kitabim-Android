package com.ktabimai.mobileapp

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import org.json.JSONObject

private val proverbs = listOf(
    "قۇياش زېمىننى يورۇتار، بىلىم كۆڭۈلنى (يورۇتار).",
    "ئەقىل — توزۇماس تون، بىلىم — تۈگىمەس كان.",
    "ئىشلەتمىگەن بىلىم — يەپ سىڭدۈرمىگەن تاماق"
)

@Composable
fun Screen(page: Page, mode: SearchMode, query: String, submitted: String,
           onMode: (SearchMode) -> Unit, onInput: (String) -> Unit, submit: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (page == Page.Home) {
            Spacer(Modifier.height(14.dp))
            Text("سىزنىڭ ئىدراكلىق بىلىمدانىڭىز", color = Color.White, fontSize = 13.sp,
                modifier = Modifier.background(Color(0xFF336E9C), RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 7.dp))
            Wordmark(44)
            var index by remember { mutableIntStateOf(0) }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(6500)
                    index = (index + 1) % proverbs.size
                }
            }
            Text(proverbs[index], Modifier.heightIn(min = 54.dp), fontSize = 20.sp,
                lineHeight = 30.sp, textAlign = TextAlign.Center)
            ModeRow(mode, onMode)
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(page.icon), null, tint = colors.primary)
                Spacer(Modifier.width(10.dp))
                Text(page.title, fontSize = 23.sp, lineHeight = 36.sp)
            }
        }
        if (page == Page.Join) {
            JoinUs()
            return@Column
        }
        if (page == Page.Chat && submitted.isNotEmpty()) {
            Text(submitted, Modifier.fillMaxWidth().background(colors.surface, RoundedCornerShape(18.dp))
                .padding(16.dp), textAlign = TextAlign.Start)
        }
        if (page != Page.Graph) {
            val ask = mode == SearchMode.Question
            OutlinedTextField(
                value = query, onValueChange = onInput, singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = colors.primary,
                    unfocusedContainerColor = colors.surface, focusedContainerColor = colors.surface),
                placeholder = { Text(mode.hint, fontFamily = kitabimFont, fontSize = 14.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = {
                    IconButton(onClick = submit, enabled = mode.accepts(query)) {
                        Icon(painterResource(if (ask) R.drawable.ic_bot else R.drawable.ic_search),
                            mode.title, tint = colors.primary)
                    }
                },
                trailingIcon = if (query.isEmpty()) null else {
                    { IconButton(onClick = { onInput("") }) {
                        Icon(painterResource(R.drawable.ic_x), "تازىلاش")
                    } }
                },
                keyboardOptions = KeyboardOptions(imeAction = if (ask) ImeAction.Send else ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { submit() }, onSend = { submit() })
            )
            if (query.isNotEmpty() && !mode.accepts(query)) {
                Text("كەم دېگەندە ${mode.minimum} ھەرپ كىرگۈزۈڭ", fontSize = 14.sp)
            }
        }
        if (page != Page.Home || submitted.isNotEmpty()) {
            Text("بۇ سىناق نەشرى تېخى مۇلازىمېتىرغا ئۇلانمىدى.",
                color = colors.onSurfaceVariant, fontSize = 14.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ModeRow(mode: SearchMode, onMode: (SearchMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val state = rememberLazyListState()
    val width = 94.dp
    BoxWithConstraints {
        val padding = ((maxWidth - width) / 2).coerceAtLeast(0.dp)
        LazyRow(state = state, contentPadding = PaddingValues(horizontal = padding),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            items(SearchMode.entries, key = { it.name }) { item ->
                val selected = mode == item
                Box(Modifier.width(width).heightIn(min = 44.dp)
                    .background(if (selected) colors.primary else colors.surface, RoundedCornerShape(11.dp))
                    .clickable { onMode(item) }, contentAlignment = Alignment.Center) {
                    Text(item.title, fontSize = 14.sp,
                        color = if (selected) colors.onPrimary else colors.onSurfaceVariant)
                }
            }
        }
        LaunchedEffect(mode) { state.animateScrollToItem(mode.ordinal) }
    }
}

@Composable
private fun ColumnScope.JoinUs() {
    val context = LocalContext.current
    val content = remember {
        context.assets.open("join_us.json").bufferedReader().use { JSONObject(it.readText()) }
    }
    for (key in listOf("hero", "whoWeAre", "spellingMistakes", "smartLibrary", "howToHelp", "contact")) {
        val section = content.getJSONObject(key)
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface,
            RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(section.getString("title"), fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
            for (field in listOf("subtitle", "paragraph1", "paragraph2", "description")) {
                if (section.has(field)) Text(section.getString(field))
            }
        }
    }
}
