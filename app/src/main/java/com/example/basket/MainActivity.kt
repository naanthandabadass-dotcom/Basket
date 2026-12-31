package com.example.basket

import android.os.Bundle
import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private var basketDarkMode by mutableStateOf(false)
private val Pine: Color get() = if (basketDarkMode) Color(0xFF9BC7A8) else Color(0xFF204F3D)
private val PineDark: Color get() = if (basketDarkMode) Color(0xFF183F31) else Color(0xFF183F31)
private val Oat: Color get() = if (basketDarkMode) Color(0xFF151B17) else Color(0xFFF8F7F1)
private val Lime: Color get() = if (basketDarkMode) Color(0xFFD7F28B) else Color(0xFFD7F28B)
private val Sage: Color get() = if (basketDarkMode) Color(0xFF29372E) else Color(0xFFE5EDE0)
private val Sage2: Color get() = if (basketDarkMode) Color(0xFF202A23) else Color(0xFFF0F3EB)
private val Ink: Color get() = if (basketDarkMode) Color(0xFFE8EEE8) else Color(0xFF26332B)
private val Muted: Color get() = if (basketDarkMode) Color(0xFFADB9AF) else Color(0xFF788078)
private val Line: Color get() = if (basketDarkMode) Color(0xFF39463D) else Color(0xFFE7E7DC)
private val CardSurface: Color get() = if (basketDarkMode) Color(0xFF202922) else Color.White
private val InputSurface: Color get() = if (basketDarkMode) Color(0xFF202922) else Color.White

data class GroceryItem(
    val id: Long,
    val name: String,
    val quantity: Int,
    val category: String,
    val checked: Boolean,
    val unitPrice: Double = 0.0
)

private enum class Page { HOME, ADD, LIST, SETTINGS, ABOUT, HISTORY, TEMPLATES }

private data class BasketRecord(val id: Long, val title: String, val savedAt: Long, val items: List<GroceryItem>)

private fun itemsToJson(items: List<GroceryItem>): JSONArray = JSONArray().apply {
    items.forEach { item -> put(JSONObject().apply {
        put("id", item.id); put("name", item.name); put("quantity", item.quantity)
        put("category", item.category); put("checked", item.checked); put("unitPrice", item.unitPrice)
    }) }
}

private fun itemsFromJson(array: JSONArray): List<GroceryItem> =
    (0 until array.length()).mapNotNull { index ->
        runCatching {
            val obj = array.getJSONObject(index)
            GroceryItem(obj.optLong("id", System.currentTimeMillis() + index), obj.optString("name", "Item"),
                obj.optInt("quantity", 1).coerceAtLeast(1), obj.optString("category", "Other"),
                obj.optBoolean("checked", false), obj.optDouble("unitPrice", 0.0))
        }.getOrNull()
    }

private fun loadRecords(prefs: android.content.SharedPreferences, key: String): List<BasketRecord> =
    runCatching {
        val array = JSONArray(prefs.getString(key, "[]") ?: "[]")
        (0 until array.length()).mapNotNull { index ->
            val obj = array.getJSONObject(index)
            BasketRecord(obj.optLong("id"), obj.optString("title"), obj.optLong("savedAt"),
                itemsFromJson(obj.optJSONArray("items") ?: JSONArray()))
        }
    }.getOrDefault(emptyList())

private fun saveRecords(prefs: android.content.SharedPreferences, key: String, records: List<BasketRecord>) {
    val json = JSONArray().apply {
        records.forEach { record -> put(JSONObject().apply {
            put("id", record.id); put("title", record.title); put("savedAt", record.savedAt)
            put("items", itemsToJson(record.items))
        }) }
    }
    prefs.edit().putString(key, json.toString()).apply()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(248,247,241)
        window.navigationBarColor = android.graphics.Color.rgb(248,247,241)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                    android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        basketDarkMode = getSharedPreferences("basket_store", Context.MODE_PRIVATE)
            .getBoolean("dark_mode", false)

        setContent {
            MaterialTheme(
                colorScheme = if (basketDarkMode) darkColorScheme(
                    primary = Pine, secondary = Lime, background = Oat,
                    surface = CardSurface, onPrimary = Color(0xFF142019),
                    onBackground = Ink, onSurface = Ink
                ) else lightColorScheme(
                    primary = Pine, secondary = Lime, background = Oat,
                    surface = CardSurface, onPrimary = Color.White,
                    onBackground = Ink, onSurface = Ink
                )
            ) {
                BasketLaunch(this)
            }
        }
    }
}

@Composable
private fun BasketLaunch(context: Context) {
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2400)
        showSplash = false
    }

    if (showSplash) {
        AnimatedBasketSplash()
    } else {
        BasketApp(context)
    }
}

@Composable
private fun AnimatedBasketSplash() {
    var logoVisible by remember { mutableStateOf(false) }
    var taglineVisible by remember { mutableStateOf(false) }
    val logoScale by animateFloatAsState(
        targetValue = if (logoVisible) 1f else 0.72f,
        animationSpec = tween(durationMillis = 850),
        label = "basketLogoScale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (logoVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "basketLogoAlpha"
    )
    val taglineAlpha by animateFloatAsState(
        targetValue = if (taglineVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "basketTaglineAlpha"
    )

    LaunchedEffect(Unit) {
        logoVisible = true
        delay(1050)
        taglineVisible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF258F88)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.basket_logo),
                contentDescription = "Basket logo",
                modifier = Modifier
                    .size(236.dp)
                    .scale(logoScale)
                    .alpha(logoAlpha)
            )
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Your shopping, beautifully organized.",
                color = Color(0xFFFFE4B8),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(taglineAlpha)
            )
        }
    }
}

@Composable
private fun BasketApp(context: Context) {
    val prefs = remember { context.getSharedPreferences("basket_store", Context.MODE_PRIVATE) }
    var items by remember { mutableStateOf(loadItems(prefs)) }
    var page by remember { mutableStateOf(Page.HOME) }
    var previousPage by remember { mutableStateOf(Page.SETTINGS) }
    var reminders by remember { mutableStateOf(prefs.getBoolean("reminders", false)) }
    var showChecked by remember { mutableStateOf(prefs.getBoolean("show_checked", true)) }
    var darkMode by remember { mutableStateOf(prefs.getBoolean("dark_mode", false)) }
    var shoppingBudget by remember { mutableStateOf(prefs.getString("shopping_budget", "") ?: "") }
    var history by remember { mutableStateOf(loadRecords(prefs, "shopping_history")) }
    var templates by remember { mutableStateOf(loadRecords(prefs, "shopping_templates")) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun persist(newItems: List<GroceryItem>) {
        items = newItems
        prefs.edit().putString("items", JSONArray().apply {
            newItems.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id); put("name", item.name)
                    put("quantity", item.quantity); put("category", item.category)
                    put("checked", item.checked)
                    put("unitPrice", item.unitPrice)
                })
            }
        }.toString()).apply()
    }

    fun openAbout() { previousPage = page; page = Page.ABOUT }
    fun saveHistory() {
        if (items.isEmpty()) return
        val record = BasketRecord(System.currentTimeMillis(), "Shopping on ${java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())}", System.currentTimeMillis(), items.toList())
        history = listOf(record) + history
        saveRecords(prefs, "shopping_history", history)
    }
    fun saveTemplate(name: String) {
        if (name.isBlank() || items.isEmpty()) return
        val record = BasketRecord(System.currentTimeMillis(), name.trim(), System.currentTimeMillis(), items.map { it.copy(id = System.nanoTime() + it.id) })
        templates = listOf(record) + templates
        saveRecords(prefs, "shopping_templates", templates)
    }
    fun applyTemplate(record: BasketRecord) {
        val existingNames = items.map { it.name.lowercase() }.toSet()
        val additions = record.items.filter { it.name.lowercase() !in existingNames }.map {
            it.copy(id = System.currentTimeMillis() + it.id, checked = false)
        }
        persist(items + additions)
    }
    fun shareList() {
        val body = buildString {
            append("Basket grocery list\n\n")
            if (items.isEmpty()) append("No items yet.") else items.forEach { item ->
                append(if (item.checked) "✓ " else "□ ")
                append("${item.name} × ${item.quantity}")
                if (item.unitPrice > 0) append(" — ₹${String.format(java.util.Locale("en", "IN"), "%.2f", item.unitPrice * item.quantity)}")
                append("\n")
            }
            val total = items.filter { !it.checked }.sumOf { it.quantity * it.unitPrice }
            append("\nEstimated remaining cost: ₹${String.format(java.util.Locale("en", "IN"), "%.2f", total)}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, body) }
        context.startActivity(Intent.createChooser(intent, "Share Basket list"))
    }

    Scaffold(
        containerColor = Oat,
        bottomBar = {
            if (page == Page.HOME || page == Page.LIST || page == Page.SETTINGS) {
                BottomNavigation(page) { page = it }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).background(Oat)) {
            when (page) {
                Page.HOME -> HomeScreen(
                    items = items, shoppingBudget = shoppingBudget,
                    onAdd = { page = Page.ADD },
                    onList = { page = Page.LIST }, onSettings = { page = Page.SETTINGS }
                )
                Page.ADD -> AddScreen(
                    onBack = { page = Page.LIST },
                    onSave = { name, qty, category, unitPrice ->
                        persist(items + GroceryItem(System.currentTimeMillis(), name.trim(), qty, category, false, unitPrice))
                        page = Page.LIST
                    }
                )
                Page.LIST -> ListScreen(
                    items = items, showChecked = showChecked,
                    onAdd = { page = Page.ADD },
                    onToggle = { item -> persist(items.map { if (it.id == item.id) it.copy(checked = !it.checked) else it }) },
                    onEdit = { item, name, quantity, category, unitPrice ->
                        persist(items.map { if (it.id == item.id) it.copy(name = name, quantity = quantity, category = category, unitPrice = unitPrice) else it })
                    },
                    onQuantityChange = { item, quantity ->
                        persist(items.map { if (it.id == item.id) it.copy(quantity = quantity.coerceAtLeast(1)) else it })
                    },
                    onClearCompleted = { persist(items.filterNot { it.checked }) },
                    onDelete = { item ->
                        val deletedIndex = items.indexOfFirst { it.id == item.id }
                        persist(items.filterNot { it.id == item.id })
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "${item.name} deleted",
                                actionLabel = "Undo",
                                withDismissAction = true,
                                duration = SnackbarDuration.Long
                            )
                            if (result == SnackbarResult.ActionPerformed && items.none { it.id == item.id }) {
                                val restored = items.toMutableList()
                                restored.add(deletedIndex.coerceIn(0, restored.size), item)
                                persist(restored)
                            }
                        }
                    },
                    shoppingBudget = shoppingBudget,
                    onHome = { page = Page.HOME }, onSettings = { page = Page.SETTINGS },
                    onHistory = { page = Page.HISTORY }, onTemplates = { page = Page.TEMPLATES },
                    onSaveHistory = { saveHistory() }, onShare = { shareList() }
                )
                Page.SETTINGS -> SettingsScreen(
                    reminders = reminders, showChecked = showChecked,
                    onReminders = { reminders = it; prefs.edit().putBoolean("reminders", it).apply() },
                    onShowChecked = { showChecked = it; prefs.edit().putBoolean("show_checked", it).apply() },
                    darkMode = darkMode,
                    onDarkMode = { enabled ->
                        darkMode = enabled
                        basketDarkMode = enabled
                        prefs.edit().putBoolean("dark_mode", enabled).apply()
                    },
                    shoppingBudget = shoppingBudget,
                    onBudgetChange = { shoppingBudget = it; prefs.edit().putString("shopping_budget", it).apply() },
                    onAbout = { openAbout() }
                )
                Page.ABOUT -> AboutScreen(onBack = { page = previousPage })
                Page.HISTORY -> HistoryScreen(records = history, onBack = { page = Page.LIST }, onDelete = { record ->
                    history = history.filterNot { it.id == record.id }; saveRecords(prefs, "shopping_history", history)
                })
                Page.TEMPLATES -> TemplatesScreen(records = templates, onBack = { page = Page.LIST },
                    onSave = { name -> saveTemplate(name) }, onApply = { record -> applyTemplate(record) },
                    onDelete = { record -> templates = templates.filterNot { it.id == record.id }; saveRecords(prefs, "shopping_templates", templates) })
            }
        }
    }
}

private fun loadItems(prefs: android.content.SharedPreferences): List<GroceryItem> {
    val raw = prefs.getString("items", null) ?: return listOf(
        GroceryItem(1, "Baby spinach", 1, "Produce", false),
        GroceryItem(2, "Oat milk", 2, "Pantry", false),
        GroceryItem(3, "Sourdough", 1, "Other", false),
        GroceryItem(4, "Lemons", 3, "Produce", true),
        GroceryItem(5, "Greek-yogurt", 1, "Pantry", true)
    ).also { seed ->
        prefs.edit().putString("items", JSONArray().apply {
            seed.forEach { item -> put(JSONObject().apply {
                put("id", item.id); put("name", item.name); put("quantity", item.quantity)
                put("category", item.category); put("checked", item.checked)
                put("unitPrice", item.unitPrice)
            }) }
        }.toString()).apply()
    }
    return try {
        val array = JSONArray(raw)
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            GroceryItem(o.getLong("id"), o.getString("name"), o.getInt("quantity"),
                o.optString("category", "Other"), o.optBoolean("checked", false), o.optDouble("unitPrice", 0.0))
        }
    } catch (_: Exception) { emptyList() }
}

@Composable
private fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 14.dp, bottom = 12.dp),
        content = content
    )
}

@Composable
private fun Eyebrow(text: String) {
    Text(text.uppercase(), color = Pine, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
}

@Composable
private fun Heading(text: String, size: Int = 31) {
    Text(text, color = Ink, fontSize = size.sp, lineHeight = (size + 2).sp,
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Normal)
}

@Composable
private fun Body(text: String, color: Color = Muted, size: Int = 12) {
    Text(text, color = color, fontSize = size.sp, lineHeight = (size + 4).sp)
}

@Composable
private fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp))
            .background(Pine).clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SoftButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(12.dp))
            .background(Sage).clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Add, null, tint = Pine, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(7.dp))
        Text(text, color = Pine, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun HomeScreen(
    items: List<GroceryItem>,
    shoppingBudget: String,
    onAdd: () -> Unit,
    onList: () -> Unit,
    onSettings: () -> Unit
) {
    val checked = items.count { it.checked }
    val remaining = items.count { !it.checked }
    val progress = if (items.isEmpty()) 0f else checked.toFloat() / items.size.toFloat()
    val nextItems = items.filterNot { it.checked }.take(3)
    val estimatedCost = items.filterNot { it.checked }.sumOf { it.quantity * it.unitPrice }
    val budgetValue = shoppingBudget.toDoubleOrNull() ?: 0.0
    val currency = java.util.Locale("en", "IN")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Eyebrow("Basket / Your space")
                Spacer(Modifier.height(5.dp))
                Heading("Good to see you.", 29)
            }
            IconButton(
                onClick = onSettings,
                modifier = Modifier.size(42.dp).clip(CircleShape).background(Sage)
            ) {
                Icon(Icons.Default.Tune, contentDescription = "Open settings", tint = Pine)
            }
        }
        Body("A calmer way to plan your next grocery run.", size = 11)

        Spacer(Modifier.height(18.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                .background(Pine).padding(17.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    EyebrowLight("Your shopping progress")
                    Spacer(Modifier.height(7.dp))
                    Text(
                        "$checked of ${items.size}",
                        color = Color.White,
                        fontSize = 31.sp,
                        fontFamily = FontFamily.Serif
                    )
                    BodyLight("items checked off")
                }
                Box(
                    Modifier.size(53.dp).clip(CircleShape).background(Color.White.copy(alpha = .12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ShoppingBasket, null, tint = Lime, modifier = Modifier.size(27.dp))
                }
            }
            Spacer(Modifier.height(15.dp))
            Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Color.White.copy(alpha = .18f))) {
                Box(
                    Modifier.fillMaxWidth(progress).fillMaxHeight()
                        .clip(CircleShape).background(Lime)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (items.isEmpty()) "Add your first item to get started."
                else if (remaining == 0) "Everything on your list is checked off."
                else "$remaining ${if (remaining == 1) "item" else "items"} left to pick up.",
                color = Color.White.copy(alpha = .88f), fontSize = 10.sp
            )
            Spacer(Modifier.height(15.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(Lime)
                    .clickable { onList() }.padding(horizontal = 13.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Open grocery list", color = Pine, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(7.dp))
                Icon(Icons.Default.ArrowForward, null, tint = Pine, modifier = Modifier.size(15.dp))
            }
        }

        Spacer(Modifier.height(13.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(15.dp)).background(CardSurface)
                    .border(1.dp, Line, RoundedCornerShape(15.dp)).padding(12.dp)
            ) {
                Icon(Icons.Default.Payments, null, tint = Pine, modifier = Modifier.size(18.dp))
                Spacer(Modifier.height(8.dp))
                Text("₹${String.format(currency, "%.2f", estimatedCost)}", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Body("Estimated cost", size = 9)
            }
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(15.dp)).background(CardSurface)
                    .border(1.dp, Line, RoundedCornerShape(15.dp)).padding(12.dp)
            ) {
                Icon(Icons.Default.AccountBalanceWallet, null, tint = Pine, modifier = Modifier.size(18.dp))
                Spacer(Modifier.height(8.dp))
                Text(
                    if (budgetValue > 0) "₹${String.format(currency, "%.0f", budgetValue)}" else "Not set",
                    color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold
                )
                Body("Shopping budget", size = 9)
            }
        }

        Spacer(Modifier.height(19.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Eyebrow("Coming up")
                Spacer(Modifier.height(3.dp))
                Text("Next on your list", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onList, contentPadding = PaddingValues(horizontal = 5.dp)) {
                Text("See all", color = Pine, fontSize = 10.sp)
                Icon(Icons.Default.ChevronRight, null, tint = Pine, modifier = Modifier.size(15.dp))
            }
        }
        Spacer(Modifier.height(7.dp))
        if (nextItems.isEmpty()) {
            EmptyCard(if (items.isEmpty()) "Your list is waiting. Add an item to begin." else "You're all done. Nice work!")
        } else {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CardSurface)
                    .border(1.dp, Line, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp)
            ) {
                nextItems.forEachIndexed { index, item ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(29.dp).clip(RoundedCornerShape(9.dp)).background(Sage), contentAlignment = Alignment.Center) {
                            Text("${index + 1}", color = Pine, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.name, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Body("${item.quantity} ${unitFor(item)} · ${item.category}", size = 9)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Muted, modifier = Modifier.size(17.dp))
                    }
                    if (index != nextItems.lastIndex) HorizontalDivider(color = Line)
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        PrimaryButton("Add a grocery item", onClick = onAdd)
        Spacer(Modifier.height(12.dp))
        Text(
            "Small steps make shopping simpler.",
            color = Muted,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun EyebrowLight(text: String) {
    Text(text.uppercase(), color = Lime, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
}
@Composable
private fun BodyLight(text: String) { Text(text, color = Color.White.copy(alpha = .85f), fontSize = 10.sp) }

@Composable
private fun AddScreen(onBack: () -> Unit, onSave: (String, Int, String, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var qty by remember { mutableIntStateOf(1) }
    var category by remember { mutableStateOf("Produce") }
    var priceText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onBack() }) {
            Icon(Icons.Default.ArrowBack, null, tint = Pine, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(7.dp)); Text("List", color = Pine, fontSize = 11.sp)
        }
        Spacer(Modifier.height(16.dp))
        Eyebrow("Basket / List")
        Spacer(Modifier.height(5.dp))
        Heading("Add item", 31)
        Body("What do you need on your next shop?")
        Spacer(Modifier.height(18.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(CardSurface)
            .border(1.dp, Line, RoundedCornerShape(15.dp)).padding(13.dp)) {
            Text("Item name", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(7.dp))
            BasicTextField(value = name, onValueChange = { name = it; error = false },
                singleLine = true, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                    .background(InputSurface).padding(12.dp), textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontSize = 12.sp),
                decorationBox = { inner -> Box { if (name.isEmpty()) Text("e.g. Cherry tomatoes", color = Color(0xFF9A9D94), fontSize = 12.sp); inner() } })
            if (error) Text("Enter an item name before saving.", color = Color(0xFFB3473D), fontSize = 10.sp)
            Spacer(Modifier.height(14.dp))
            Text("Quantity", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Body("Number of units", size = 9)
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                SmallRoundButton("−") { if (qty > 1) qty-- }
                Text("$qty", modifier = Modifier.width(34.dp), textAlign = TextAlign.Center, color = Ink, fontSize = 13.sp)
                SmallRoundButton("+") { qty++ }
            }
            Spacer(Modifier.height(12.dp))
            Text("Price per unit (₹)", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = priceText,
                onValueChange = { value -> if (value.matches(Regex("^\\d{0,7}(\\.\\d{0,2})?$"))) priceText = value },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("e.g. 45.00 (optional)", fontSize = 11.sp) },
                leadingIcon = { Text("₹", color = Muted) },
                shape = RoundedCornerShape(9.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text("Category", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Produce", "Pantry", "Other").forEach { choice ->
                    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(if (category == choice) Sage else Oat)
                        .border(1.dp, if (category == choice) Color(0xFFD5E3D2) else Line, RoundedCornerShape(8.dp))
                        .clickable { category = choice }.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(choice, color = Pine, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        PrimaryButton("Save item") {
            if (name.isBlank()) error = true else onSave(name, qty, category, priceText.toDoubleOrNull() ?: 0.0)
        }
        Spacer(Modifier.height(9.dp))
        Body("Enter an item name before saving.", size = 10)
    }
}

@Composable
private fun SmallRoundButton(text: String, onClick: () -> Unit) {
    Box(Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).background(Sage).clickable { onClick() },
        contentAlignment = Alignment.Center) {
        Text(text, color = Pine, fontSize = 18.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ListScreen(
    items: List<GroceryItem>,
    showChecked: Boolean,
    onAdd: () -> Unit,
    onToggle: (GroceryItem) -> Unit,
    onEdit: (GroceryItem, String, Int, String, Double) -> Unit,
    onDelete: (GroceryItem) -> Unit,
    onQuantityChange: (GroceryItem, Int) -> Unit,
    onClearCompleted: () -> Unit,
    shoppingBudget: String,
    onHome: () -> Unit,
    onSettings: () -> Unit,
    onHistory: () -> Unit,
    onTemplates: () -> Unit,
    onSaveHistory: () -> Unit,
    onShare: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var sortMode by remember { mutableStateOf("Name A–Z") }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    val toBuyCount = items.count { !it.checked }
    val checkedCount = items.count { it.checked }
    val categories = listOf("All", "Produce", "Pantry", "Other")
    val matchingItems = items.filter { item ->
        val matchesSearch = item.name.contains(searchQuery.trim(), ignoreCase = true)
        val matchesCategory = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
        matchesSearch && matchesCategory
    }
    fun sorted(list: List<GroceryItem>): List<GroceryItem> = when (sortMode) {
        "Name Z–A" -> list.sortedByDescending { it.name.lowercase() }
        "Quantity ↑" -> list.sortedBy { it.quantity }
        "Quantity ↓" -> list.sortedByDescending { it.quantity }
        else -> list.sortedBy { it.name.lowercase() }
    }
    val toBuy = sorted(matchingItems.filter { !it.checked })
    val checked = sorted(matchingItems.filter { it.checked })

    ScreenColumn {
        Eyebrow("Basket / List")
        Spacer(Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Heading("Grocery list", 30)
                Body("$toBuyCount to buy · $checkedCount checked off")
            }
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Sage).clickable { onAdd() },
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Add, null, tint = Pine)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onSaveHistory, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 5.dp)) {
                Icon(Icons.Default.Save, null, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(3.dp)); Text("Save shop", fontSize = 9.sp)
            }
            OutlinedButton(onClick = onHistory, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 5.dp)) {
                Icon(Icons.Default.History, null, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(3.dp)); Text("History", fontSize = 9.sp)
            }
            OutlinedButton(onClick = onTemplates, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 5.dp)) {
                Icon(Icons.Default.Bookmarks, null, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(3.dp)); Text("Templates", fontSize = 9.sp)
            }
            IconButton(onClick = onShare, modifier = Modifier.size(38.dp)) { Icon(Icons.Default.Share, "Share list", tint = Pine) }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Search grocery items…", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Muted) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category, fontSize = 10.sp) }
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Sort by", color = Muted, fontSize = 10.sp)
            Spacer(Modifier.width(7.dp))
            Box {
                TextButton(onClick = { sortMenuExpanded = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                    Text(sortMode, color = Pine, fontSize = 11.sp)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose sort order", tint = Pine)
                }
                DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                    listOf("Name A–Z", "Name Z–A", "Quantity ↑", "Quantity ↓").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = { sortMode = option; sortMenuExpanded = false }
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            if (checkedCount > 0) {
                TextButton(
                    onClick = { showClearDialog = true },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Color(0xFFB3473D), modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Clear done", color = Color(0xFFB3473D), fontSize = 10.sp)
                }
            }
        }
        val estimatedTotal = items.filter { !it.checked }.sumOf { it.quantity * it.unitPrice }
        val budgetValue = shoppingBudget.toDoubleOrNull() ?: 0.0
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(Sage).padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Estimated remaining cost", color = Pine, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text("₹${String.format(java.util.Locale("en", "IN"), "%.2f", estimatedTotal)}", color = Ink, fontSize = 22.sp, fontFamily = FontFamily.Serif)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Budget", color = Muted, fontSize = 9.sp)
                    Text(if (budgetValue > 0) "₹${String.format(java.util.Locale("en", "IN"), "%.2f", budgetValue)}" else "Not set", color = Pine, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (budgetValue > 0) {
                Spacer(Modifier.height(7.dp))
                Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(CardSurface)) {
                    Box(Modifier.fillMaxWidth((estimatedTotal / budgetValue).coerceIn(0.0, 1.0).toFloat()).fillMaxHeight().clip(CircleShape).background(if (estimatedTotal > budgetValue) Color(0xFFB3473D) else Pine))
                }
                Spacer(Modifier.height(4.dp))
                Text(if (estimatedTotal > budgetValue) "Over budget by ₹${String.format(java.util.Locale("en", "IN"), "%.2f", estimatedTotal - budgetValue)}" else "₹${String.format(java.util.Locale("en", "IN"), "%.2f", budgetValue - estimatedTotal)} remaining", color = if (estimatedTotal > budgetValue) Color(0xFFB3473D) else Pine, fontSize = 9.sp)
            } else {
                Text("Set a budget in Settings to track your spending.", color = Muted, fontSize = 9.sp)
            }
        }
        Spacer(Modifier.height(7.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            item { Eyebrow("To buy") }
            if (toBuy.isEmpty()) {
                item {
                    EmptyCard(if (searchQuery.isNotBlank() || selectedCategory != "All") "No items match your search or filter" else "Nothing left to buy")
                }
            }
            items(toBuy, key = { it.id }) { item ->
                GroceryRow(item, onToggle, onEdit, onDelete, onQuantityChange)
            }
            if (showChecked) {
                item { Eyebrow("Checked off") }
                if (checked.isEmpty()) item {
                    EmptyCard(if (searchQuery.isNotBlank() || selectedCategory != "All") "No completed items match" else "Checked items will appear here")
                }
                items(checked, key = { it.id }) { item ->
                    GroceryRow(item, onToggle, onEdit, onDelete, onQuantityChange)
                }
            }
            item { Spacer(Modifier.height(2.dp)); Body("Search, filter, or sort your list. Tap an item to check it off.", size = 10) }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear completed items?") },
            text = { Text("This will remove all $checkedCount checked items from your grocery list. This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearCompleted()
                    showClearDialog = false
                }) { Text("Clear items", color = Color(0xFFB3473D)) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun EmptyCard(text: String) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CardSurface)
        .border(1.dp, Line, RoundedCornerShape(12.dp)).padding(15.dp)) { Body(text) }
}

@Composable
private fun GroceryRow(
    item: GroceryItem,
    onToggle: (GroceryItem) -> Unit,
    onEdit: (GroceryItem, String, Int, String, Double) -> Unit,
    onDelete: (GroceryItem) -> Unit,
    onQuantityChange: (GroceryItem, Int) -> Unit
) {
    var showEdit by remember(item.id) { mutableStateOf(false) }
    var editName by remember(item.id) { mutableStateOf(item.name) }
    var editQuantity by remember(item.id) { mutableIntStateOf(item.quantity) }
    var editCategory by remember(item.id) { mutableStateOf(item.category) }
    var editPrice by remember(item.id) { mutableStateOf(if (item.unitPrice > 0) item.unitPrice.toString() else "") }

    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(CardSurface)
            .border(1.dp, Line, RoundedCornerShape(11.dp))
            .clickable { onToggle(item) }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(18.dp).clip(RoundedCornerShape(5.dp))
            .background(if (item.checked) Pine else CardSurface)
            .border(1.dp, if (item.checked) Pine else Line, RoundedCornerShape(5.dp)),
            contentAlignment = Alignment.Center) {
            if (item.checked) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                item.name,
                color = if (item.checked) Muted else Ink,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(item.category, color = Muted, fontSize = 9.sp)
            if (item.unitPrice > 0) Text("₹${String.format(java.util.Locale("en", "IN"), "%.2f", item.unitPrice)} each · ₹${String.format(java.util.Locale("en", "IN"), "%.2f", item.unitPrice * item.quantity)} total", color = Pine, fontSize = 8.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            SmallRoundButton("−") { onQuantityChange(item, item.quantity - 1) }
            Text("${item.quantity}", modifier = Modifier.width(23.dp), textAlign = TextAlign.Center,
                color = Ink, fontSize = 10.sp)
            SmallRoundButton("+") { onQuantityChange(item, item.quantity + 1) }
        }
        IconButton(onClick = { showEdit = true }, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Default.Edit, contentDescription = "Edit ${item.name}", tint = Pine, modifier = Modifier.size(17.dp))
        }
        IconButton(onClick = { onDelete(item) }, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete ${item.name}", tint = Color(0xFFB3473D), modifier = Modifier.size(17.dp))
        }
    }

    if (showEdit) {
        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text("Edit item", color = Ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Item name") },
                        singleLine = true
                    )
                    Text("Quantity", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SmallRoundButton("−") { if (editQuantity > 1) editQuantity-- }
                        Text("$editQuantity", modifier = Modifier.width(35.dp), textAlign = TextAlign.Center)
                        SmallRoundButton("+") { editQuantity++ }
                    }
                    Text("Price per unit (₹)", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = editPrice,
                        onValueChange = { value -> if (value.matches(Regex("^\\d{0,7}(\\.\\d{0,2})?$"))) editPrice = value },
                        label = { Text("Optional") }, singleLine = true
                    )
                    Text("Category", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Produce", "Pantry", "Other").forEach { choice ->
                            FilterChip(
                                selected = editCategory == choice,
                                onClick = { editCategory = choice },
                                label = { Text(choice, fontSize = 10.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editName.isNotBlank()) {
                        onEdit(item, editName.trim(), editQuantity, editCategory, editPrice.toDoubleOrNull() ?: 0.0)
                        showEdit = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEdit = false }) { Text("Cancel") }
            }
        )
    }
}

private fun unitFor(item: GroceryItem): String = when {
    item.name.equals("Baby spinach", true) -> if (item.quantity == 1) "bag" else "bags"
    item.name.equals("Oat milk", true) -> if (item.quantity == 1) "carton" else "cartons"
    item.name.equals("Sourdough", true) -> if (item.quantity == 1) "loaf" else "loaves"
    item.name.equals("Lemons", true) -> if (item.quantity == 1) "piece" else "pieces"
    item.name.equals("Greek-yogurt", true) -> if (item.quantity == 1) "tub" else "tubs"
    else -> if (item.quantity == 1) "unit" else "units"
}

@Composable
private fun SettingsScreen(
    reminders: Boolean, showChecked: Boolean, onReminders: (Boolean) -> Unit,
    onShowChecked: (Boolean) -> Unit,
    darkMode: Boolean, onDarkMode: (Boolean) -> Unit,
    shoppingBudget: String, onBudgetChange: (String) -> Unit,
    onAbout: () -> Unit
) {
    var budgetText by remember { mutableStateOf(shoppingBudget) }
    ScreenColumn {
        Eyebrow("Basket / Preferences")
        Spacer(Modifier.height(5.dp))
        Heading("Settings", 31)
        Body("Make Basket work the way you shop.")
        Spacer(Modifier.height(20.dp))
        Eyebrow("Preferences")
        Spacer(Modifier.height(9.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CardSurface)
            .border(1.dp, Line, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp)) {
            PreferenceRow(Icons.Default.Notifications, "Shop reminders", "Get a nudge before shopping.", reminders, onReminders)
            HorizontalDivider(color = Line)
            PreferenceRow(Icons.Default.CheckCircle, "Show checked items", "Keep completed items visible.", showChecked, onShowChecked)
            HorizontalDivider(color = Line)
            PreferenceRow(Icons.Default.DarkMode, "Dark mode", "Use a darker look in low light.", darkMode, onDarkMode)
        }
        Spacer(Modifier.height(18.dp))
        Eyebrow("Shopping budget")
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CardSurface)
            .border(1.dp, Line, RoundedCornerShape(14.dp)).padding(13.dp)) {
            Text("Set your spending limit", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Body("Basket compares this amount with the estimated cost of items still to buy.", size = 9)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = budgetText,
                onValueChange = { value -> if (value.matches(Regex("^\\d{0,8}(\\.\\d{0,2})?$"))) budgetText = value },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("e.g. 2500", fontSize = 11.sp) },
                leadingIcon = { Text("₹", color = Muted) },
                shape = RoundedCornerShape(9.dp)
            )
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton("Save budget", modifier = Modifier.weight(1f)) {
                    onBudgetChange(budgetText.trim())
                }
                SoftButton("Clear", modifier = Modifier.weight(1f)) {
                    budgetText = ""
                    onBudgetChange("")
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Eyebrow("App")
        Spacer(Modifier.height(9.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(CardSurface)
            .border(1.dp, Line, RoundedCornerShape(13.dp)).clickable { onAbout() }.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Info, null, tint = Pine, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("About Basket", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Body("What it does and the version", size = 9)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
    }
}

@Composable
private fun PreferenceRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String,
                          checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(31.dp).clip(CircleShape).background(Sage), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Pine, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Body(subtitle, size = 9)
        }
        Switch(checked = checked, onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Pine,
                uncheckedThumbColor = Color.White, uncheckedTrackColor = Color(0xFFB8C3B9)))
    }
}

@Composable
private fun AboutScreen(onBack: () -> Unit) {
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onBack() }) {
            Icon(Icons.Default.ArrowBack, null, tint = Pine, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(7.dp)); Text("Settings", color = Pine, fontSize = 11.sp)
        }
        Spacer(Modifier.height(17.dp))
        Eyebrow("Basket / App info")
        Spacer(Modifier.height(5.dp))
        Heading("About Basket", 31)
        Body("A little less to remember at the store.")
        Spacer(Modifier.height(17.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Sage).padding(16.dp)) {
            Box(Modifier.size(31.dp).clip(RoundedCornerShape(9.dp)).background(Pine), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ShoppingBag, null, tint = Lime, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text("Made for the weekly\nshop.", color = Ink, fontFamily = FontFamily.Serif, fontSize = 22.sp, lineHeight = 24.sp)
            Spacer(Modifier.height(6.dp))
            Body("Save what you need, check things off as you go, and head home with everything on your list.", size = 11)
        }
        Spacer(Modifier.height(17.dp))
        Eyebrow("App details")
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(CardSurface)
            .border(1.dp, Line, RoundedCornerShape(10.dp)).padding(13.dp),
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Version", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("2.1.0", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun HistoryScreen(records: List<BasketRecord>, onBack: () -> Unit, onDelete: (BasketRecord) -> Unit) {
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onBack() }) {
            Icon(Icons.Default.ArrowBack, null, tint = Pine, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(7.dp)); Text("Grocery list", color = Pine, fontSize = 11.sp)
        }
        Spacer(Modifier.height(14.dp)); Eyebrow("Basket / Past shops"); Heading("Shopping history", 29)
        Body("Saved snapshots of your shopping lists, including quantities and prices.")
        Spacer(Modifier.height(12.dp))
        if (records.isEmpty()) EmptyCard("No shopping sessions saved yet. Open your grocery list and tap Save shop.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            items(records, key = { it.id }) { record ->
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(CardSurface).border(1.dp, Line, RoundedCornerShape(13.dp)).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(record.title, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Body(java.text.SimpleDateFormat("dd MMM yyyy · hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(record.savedAt)), size = 9)
                        }
                        IconButton(onClick = { onDelete(record) }) { Icon(Icons.Default.DeleteOutline, "Delete history", tint = Color(0xFFB3473D)) }
                    }
                    Spacer(Modifier.height(5.dp))
                    record.items.forEach { item ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Body("${if (item.checked) "✓" else "□"} ${item.name} × ${item.quantity}", color = Ink, size = 10)
                            if (item.unitPrice > 0) Body("₹${String.format(java.util.Locale("en", "IN"), "%.2f", item.quantity * item.unitPrice)}", color = Pine, size = 10)
                        }
                    }
                    val total = record.items.sumOf { it.quantity * it.unitPrice }
                    Spacer(Modifier.height(6.dp)); Text("Recorded item value: ₹${String.format(java.util.Locale("en", "IN"), "%.2f", total)}", color = Pine, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TemplatesScreen(
    records: List<BasketRecord>, onBack: () -> Unit, onSave: (String) -> Unit,
    onApply: (BasketRecord) -> Unit, onDelete: (BasketRecord) -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var templateName by remember { mutableStateOf("") }
    var pendingTemplate by remember { mutableStateOf<BasketRecord?>(null) }
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onBack() }) {
            Icon(Icons.Default.ArrowBack, null, tint = Pine, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(7.dp)); Text("Grocery list", color = Pine, fontSize = 11.sp)
        }
        Spacer(Modifier.height(14.dp)); Eyebrow("Basket / Reusable lists"); Heading("List templates", 29)
        Body("Save regular grocery lists and reuse them whenever you need.")
        Spacer(Modifier.height(12.dp))
        PrimaryButton("Save current list as template") { showSaveDialog = true }
        Spacer(Modifier.height(12.dp))
        if (records.isEmpty()) EmptyCard("No templates yet. Save your current grocery list to create your first template.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            items(records, key = { it.id }) { record ->
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(CardSurface).border(1.dp, Line, RoundedCornerShape(13.dp)).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(record.title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Body("${record.items.size} saved items", size = 9)
                        }
                        IconButton(onClick = { onDelete(record) }) { Icon(Icons.Default.DeleteOutline, "Delete template", tint = Color(0xFFB3473D)) }
                    }
                    record.items.take(5).forEach { Body("• ${it.name} × ${it.quantity}", color = Muted, size = 10) }
                    if (record.items.size > 5) Body("and ${record.items.size - 5} more…", size = 9)
                    Spacer(Modifier.height(8.dp))
                    SoftButton("Add missing items to current list") { pendingTemplate = record }
                }
            }
        }
    }
    if (showSaveDialog) AlertDialog(
        onDismissRequest = { showSaveDialog = false },
        title = { Text("Save list template") },
        text = { OutlinedTextField(value = templateName, onValueChange = { templateName = it }, label = { Text("Template name") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { if (templateName.isNotBlank()) { onSave(templateName); templateName = ""; showSaveDialog = false } }) { Text("Save") } },
        dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") } }
    )
    pendingTemplate?.let { record -> AlertDialog(
        onDismissRequest = { pendingTemplate = null },
        title = { Text("Use ${record.title}?") },
        text = { Text("Only items not already in your current list will be added. Your existing items will stay unchanged.") },
        confirmButton = { TextButton(onClick = { onApply(record); pendingTemplate = null }) { Text("Add items") } },
        dismissButton = { TextButton(onClick = { pendingTemplate = null }) { Text("Cancel") } }
    ) }
}

@Composable
private fun BottomNavigation(current: Page, onSelect: (Page) -> Unit) {
    Row(Modifier.fillMaxWidth().background(CardSurface).border(width = 1.dp, color = Line)
        .navigationBarsPadding().height(58.dp), horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically) {
        NavItem("Home", Icons.Default.Home, current == Page.HOME) { onSelect(Page.HOME) }
        NavItem("List", Icons.Default.FormatListBulleted, current == Page.LIST) { onSelect(Page.LIST) }
        NavItem("Settings", Icons.Default.Tune, current == Page.SETTINGS) { onSelect(Page.SETTINGS) }
    }
}

@Composable
private fun NavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.width(78.dp).clip(RoundedCornerShape(10.dp)).clickable { onClick() }.padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.width(34.dp).height(23.dp).clip(RoundedCornerShape(8.dp))
            .background(if (selected) Sage else Color.Transparent), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = if (selected) Pine else Muted, modifier = Modifier.size(16.dp))
        }
        Text(label, color = if (selected) Pine else Muted, fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}