package com.qimma.aldiyafa

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

enum class OrderType(val label: String) { DELIVERY("توصيل"), PICKUP("استلام من المطعم"), DINE_IN("في المطعم") }

class OrderViewModel : ViewModel() {
    /** item id -> quantity */
    val cart = mutableStateMapOf<Int, Int>()

    val customerName = mutableStateOf("")
    val customerPhone = mutableStateOf("")
    val address = mutableStateOf("")
    val notes = mutableStateOf("")
    val orderType = mutableStateOf(OrderType.DELIVERY)

    fun quantity(id: Int) = cart[id] ?: 0
    fun add(id: Int) { cart[id] = quantity(id) + 1 }
    fun remove(id: Int) {
        val q = quantity(id) - 1
        if (q <= 0) cart.remove(id) else cart[id] = q
    }
    fun clear() = cart.clear()

    val itemCount get() = cart.values.sum()
    val cartLines get() = Menu.items.filter { cart.containsKey(it.id) }.map { it to cart.getValue(it.id) }
    val subtotal get() = cartLines.sumOf { (item, q) -> item.price * q }
    val deliveryFee get() = if (orderType.value == OrderType.DELIVERY && cart.isNotEmpty()) RestaurantConfig.DELIVERY_FEE else 0
    val total get() = subtotal + deliveryFee

    fun validationError(): String? = when {
        cart.isEmpty() -> "السلة فارغة"
        customerName.value.isBlank() -> "يرجى إدخال الاسم"
        customerPhone.value.trim().length < 7 -> "يرجى إدخال رقم هاتف صحيح"
        orderType.value == OrderType.DELIVERY && address.value.isBlank() -> "يرجى إدخال عنوان التوصيل"
        else -> null
    }

    fun buildOrderMessage(): String = buildString {
        appendLine("طلب جديد - ${RestaurantConfig.NAME}")
        appendLine("----------------")
        appendLine("الاسم: ${customerName.value.trim()}")
        appendLine("الهاتف: ${customerPhone.value.trim()}")
        appendLine("نوع الطلب: ${orderType.value.label}")
        if (orderType.value == OrderType.DELIVERY) appendLine("العنوان: ${address.value.trim()}")
        appendLine("----------------")
        cartLines.forEach { (item, q) -> appendLine("• ${item.name} × $q = ${formatPrice(item.price * q)}") }
        appendLine("----------------")
        appendLine("المجموع: ${formatPrice(subtotal)}")
        if (deliveryFee > 0) appendLine("التوصيل: ${formatPrice(deliveryFee)}")
        appendLine("الإجمالي: ${formatPrice(total)}")
        if (notes.value.isNotBlank()) appendLine("ملاحظات: ${notes.value.trim()}")
    }
}
