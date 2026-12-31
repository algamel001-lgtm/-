package com.qimma.aldiyafa

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

private val Maroon = Color(0xFF7A1F1F)
private val Gold = Color(0xFFF2C14E)
private val Cream = Color(0xFFFFF8F1)

private val QimmaColors = lightColorScheme(
    primary = Maroon,
    onPrimary = Color.White,
    secondary = Gold,
    onSecondary = Color(0xFF3A2A00),
    background = Cream,
    surface = Color.White,
    primaryContainer = Color(0xFFFFDAD4),
    onPrimaryContainer = Color(0xFF410002),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = QimmaColors) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    App()
                }
            }
        }
    }
}

private enum class Screen { MENU, CART, CHECKOUT, DONE }

@Composable
private fun App(vm: OrderViewModel = viewModel()) {
    var screen by rememberSaveable { mutableStateOf(Screen.MENU) }
    BackHandler(enabled = screen != Screen.MENU) {
        screen = when (screen) {
            Screen.CHECKOUT -> Screen.CART
            else -> Screen.MENU
        }
    }
    when (screen) {
        Screen.MENU -> MenuScreen(vm) { screen = Screen.CART }
        Screen.CART -> CartScreen(vm, onBack = { screen = Screen.MENU }, onCheckout = { screen = Screen.CHECKOUT })
        Screen.CHECKOUT -> CheckoutScreen(vm, onBack = { screen = Screen.CART }, onSent = { screen = Screen.DONE })
        Screen.DONE -> DoneScreen { vm.clear(); screen = Screen.MENU }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MenuScreen(vm: OrderViewModel, openCart: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf(Menu.categories.first()) }
    var query by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val visible = Menu.items.filter {
        if (query.isNotBlank()) it.name.contains(query.trim()) || it.description.contains(query.trim())
        else it.category == selected
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (vm.itemCount > 0) {
                ExtendedFloatingActionButton(
                    onClick = openCart,
                    containerColor = Maroon,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Filled.ShoppingCart, null) },
                    text = { Text("السلة (${vm.itemCount}) • ${formatPrice(vm.subtotal)}") },
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            item {
                Box(
                    Modifier.fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Maroon, Color(0xFF9E3A2B))))
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.RoomService, null, tint = Gold, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(RestaurantConfig.NAME, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                Text(RestaurantConfig.SLOGAN, color = Gold, fontSize = 14.sp)
                            }
                            if (RestaurantConfig.PHONE_NUMBER.isNotBlank()) {
                                IconButton(onClick = { dial(context) }) {
                                    Icon(Icons.Filled.Call, "اتصال", tint = Color.White)
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("ابحث عن طبق...") },
                            leadingIcon = { Icon(Icons.Filled.Search, null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = Gold,
                                unfocusedBorderColor = Color.Transparent,
                            ),
                        )
                    }
                }
            }
            if (query.isBlank()) {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(Menu.categories) { cat ->
                            FilterChip(
                                selected = cat == selected,
                                onClick = { selected = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Maroon,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }
            } else {
                item { Spacer(Modifier.height(12.dp)) }
            }
            if (visible.isEmpty()) {
                item {
                    Text("لا توجد نتائج", Modifier.fillMaxWidth().padding(32.dp), textAlign = TextAlign.Center)
                }
            }
            items(visible, key = { it.id }) { item ->
                MenuItemCard(item, vm.quantity(item.id), onAdd = { vm.add(item.id) }, onRemove = { vm.remove(item.id) })
            }
        }
    }
}

@Composable
private fun MenuItemCard(item: MenuItem, qty: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(64.dp).background(Color(0xFFFFEBD6), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) { Text(item.emoji, fontSize = 32.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(item.description, fontSize = 13.sp, color = Color.Gray)
                Spacer(Modifier.height(4.dp))
                Text(formatPrice(item.price), color = Maroon, fontWeight = FontWeight.Bold)
            }
            QuantityControl(qty, onAdd, onRemove)
        }
    }
}

@Composable
private fun QuantityControl(qty: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    if (qty == 0) {
        FilledIconButton(onClick = onAdd, colors = IconButtonDefaults.filledIconButtonColors(containerColor = Maroon)) {
            Icon(Icons.Filled.Add, "إضافة", tint = Color.White)
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledIconButton(onClick = onAdd, modifier = Modifier.size(34.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Maroon)) {
                Icon(Icons.Filled.Add, "زيادة", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Text("$qty", Modifier.padding(horizontal = 10.dp), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            OutlinedIconButton(onClick = onRemove, modifier = Modifier.size(34.dp)) {
                Icon(if (qty == 1) Icons.Filled.Delete else Icons.Filled.Remove, "إنقاص", tint = Maroon, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "رجوع") } },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Maroon, titleContentColor = Color.White, navigationIconContentColor = Color.White),
    )
}

@Composable
private fun CartScreen(vm: OrderViewModel, onBack: () -> Unit, onCheckout: () -> Unit) {
    Scaffold(
        topBar = { SimpleTopBar("سلة الطلبات", onBack) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (vm.itemCount > 0) {
                Surface(shadowElevation = 8.dp, color = Color.White) {
                    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                        SummaryRow("المجموع", formatPrice(vm.subtotal), bold = true)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth().height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Maroon)) {
                            Text("متابعة الطلب", fontSize = 17.sp)
                        }
                    }
                }
            }
        },
    ) { padding ->
        if (vm.itemCount == 0) {
            Column(Modifier.fillMaxSize().padding(padding), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Icon(Icons.Filled.RemoveShoppingCart, null, tint = Color.Gray, modifier = Modifier.size(72.dp))
                Spacer(Modifier.height(12.dp))
                Text("السلة فارغة", fontSize = 18.sp)
                TextButton(onClick = onBack) { Text("تصفح القائمة") }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(vm.cartLines, key = { it.first.id }) { (item, _) ->
                    MenuItemCard(item, vm.quantity(item.id), onAdd = { vm.add(item.id) }, onRemove = { vm.remove(item.id) })
                }
                item {
                    TextButton(onClick = { vm.clear() }, modifier = Modifier.padding(horizontal = 16.dp)) {
                        Icon(Icons.Filled.DeleteSweep, null); Spacer(Modifier.width(6.dp)); Text("تفريغ السلة")
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, Modifier.weight(1f), fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, color = if (bold) Maroon else Color.Unspecified)
    }
}

@Composable
private fun CheckoutScreen(vm: OrderViewModel, onBack: () -> Unit, onSent: () -> Unit) {
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    Scaffold(
        topBar = { SimpleTopBar("بيانات الطلب", onBack) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("طريقة الاستلام", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OrderType.entries.forEach { type ->
                    FilterChip(
                        selected = vm.orderType.value == type,
                        onClick = { vm.orderType.value = type },
                        label = { Text(type.label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Maroon, selectedLabelColor = Color.White),
                    )
                }
            }
            Field(vm.customerName.value, { vm.customerName.value = it }, "الاسم", Icons.Filled.Person)
            Field(vm.customerPhone.value, { vm.customerPhone.value = it }, "رقم الهاتف", Icons.Filled.Phone, KeyboardType.Phone)
            if (vm.orderType.value == OrderType.DELIVERY) {
                Field(vm.address.value, { vm.address.value = it }, "عنوان التوصيل (الحي، الشارع، أقرب معلم)", Icons.Filled.LocationOn, singleLine = false)
            }
            Field(vm.notes.value, { vm.notes.value = it }, "ملاحظات (اختياري)", Icons.Filled.EditNote, singleLine = false)

            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("ملخص الطلب", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    vm.cartLines.forEach { (item, q) -> SummaryRow("${item.name} × $q", formatPrice(item.price * q)) }
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    SummaryRow("المجموع", formatPrice(vm.subtotal))
                    if (vm.deliveryFee > 0) SummaryRow("رسوم التوصيل", formatPrice(vm.deliveryFee))
                    SummaryRow("الإجمالي", formatPrice(vm.total), bold = true)
                }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = {
                    error = vm.validationError()
                    if (error == null && sendOrder(context, vm.buildOrderMessage())) onSent()
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E8E3E)),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, null)
                Spacer(Modifier.width(8.dp))
                Text("إرسال الطلب عبر واتساب", fontSize = 17.sp)
            }
        }
    }
}

@Composable
private fun Field(
    value: String, onChange: (String) -> Unit, label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboard: KeyboardType = KeyboardType.Text, singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) },
        leadingIcon = { Icon(icon, null) }, singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
    )
}

@Composable
private fun DoneScreen(onNewOrder: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Cream).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(96.dp).background(Color(0xFFDFF5E3), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF1E8E3E), modifier = Modifier.size(64.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("تم تجهيز طلبك", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("بعد إرسال الرسالة سيتواصل معك المطعم لتأكيد الطلب. شكراً لاختيارك ${RestaurantConfig.NAME}.",
            textAlign = TextAlign.Center, color = Color.DarkGray)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onNewOrder, colors = ButtonDefaults.buttonColors(containerColor = Maroon)) { Text("طلب جديد") }
    }
}

private fun sendOrder(context: Context, message: String): Boolean {
    val number = RestaurantConfig.WHATSAPP_NUMBER.filter { it.isDigit() }
    return try {
        if (number.isNotEmpty()) {
            val uri = Uri.parse("https://wa.me/$number?text=" + Uri.encode(message))
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } else {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(send, "إرسال الطلب"))
        }
        true
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "تعذر فتح تطبيق للإرسال", Toast.LENGTH_LONG).show()
        false
    }
}

private fun dial(context: Context) {
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${RestaurantConfig.PHONE_NUMBER}")))
    } catch (_: ActivityNotFoundException) { }
}
