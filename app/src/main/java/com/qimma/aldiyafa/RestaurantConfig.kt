package com.qimma.aldiyafa

/**
 * Edit these values to customise the restaurant.
 *
 * WHATSAPP_NUMBER: international format without "+" or spaces, e.g. "967771234567".
 * Leave empty to let the customer choose any app to send the order (share sheet).
 */
object RestaurantConfig {
    const val NAME = "مطعم قمة الضيافة"
    const val SLOGAN = "أشهى المأكولات اليمنية والشرقية"
    const val WHATSAPP_NUMBER = ""
    const val PHONE_NUMBER = ""
    const val CURRENCY = "ريال"
    const val DELIVERY_FEE = 500
}

data class MenuItem(
    val id: Int,
    val name: String,
    val description: String,
    val price: Int,
    val category: String,
    val emoji: String,
)

/** Sample menu. Replace names and prices with the restaurant's real menu. */
object Menu {
    val categories = listOf("المندي والمظبي", "الأطباق الشعبية", "المشويات", "المقبلات", "الحلويات", "المشروبات")

    val items = listOf(
        MenuItem(1, "مندي دجاج", "نصف دجاج مع أرز مندي وصلصة", 3500, "المندي والمظبي", "🍗"),
        MenuItem(2, "مندي لحم", "لحم ضأن طري مع أرز مندي", 6500, "المندي والمظبي", "🍖"),
        MenuItem(3, "مظبي دجاج", "دجاج مشوي على الحجر مع أرز", 3800, "المندي والمظبي", "🍗"),
        MenuItem(4, "حنيذ لحم", "لحم حنيذ على الطريقة اليمنية", 7000, "المندي والمظبي", "🥩"),
        MenuItem(5, "سلتة", "سلتة يمنية بالحلبة واللحم", 1500, "الأطباق الشعبية", "🍲"),
        MenuItem(6, "فحسة", "فحسة لحم في المدرة", 2500, "الأطباق الشعبية", "🥘"),
        MenuItem(7, "شفوت", "لحوح باللبن والخضار", 1200, "الأطباق الشعبية", "🥗"),
        MenuItem(8, "عصيد", "عصيد بالمرق والسمن", 1300, "الأطباق الشعبية", "🍲"),
        MenuItem(9, "كباب مشكل", "أسياخ كباب لحم ودجاج", 3000, "المشويات", "🍢"),
        MenuItem(10, "شيش طاووق", "قطع دجاج متبلة مشوية", 2800, "المشويات", "🍢"),
        MenuItem(11, "ريش لحم", "ريش ضأن مشوية على الفحم", 5500, "المشويات", "🥩"),
        MenuItem(12, "حمص", "حمص بالطحينة وزيت الزيتون", 700, "المقبلات", "🫘"),
        MenuItem(13, "سلطة خضار", "خضار طازجة بالليمون", 600, "المقبلات", "🥗"),
        MenuItem(14, "شوربة", "شوربة لحم ساخنة", 800, "المقبلات", "🥣"),
        MenuItem(15, "بنت الصحن", "بالعسل اليمني والحبة السوداء", 2500, "الحلويات", "🍯"),
        MenuItem(16, "معصوب", "موز وخبز وقشطة وعسل", 1500, "الحلويات", "🍌"),
        MenuItem(17, "شاي عدني", "شاي بالحليب والهيل", 300, "المشروبات", "☕"),
        MenuItem(18, "عصير مانجو", "عصير طبيعي طازج", 800, "المشروبات", "🥭"),
        MenuItem(19, "ليمون بالنعناع", "منعش وبارد", 700, "المشروبات", "🍋"),
        MenuItem(20, "مياه معدنية", "عبوة صغيرة", 200, "المشروبات", "💧"),
    )
}

fun formatPrice(value: Int): String = "%,d %s".format(value, RestaurantConfig.CURRENCY)
