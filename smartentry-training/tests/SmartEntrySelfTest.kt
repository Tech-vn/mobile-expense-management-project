import com.example.chitieu.smartentry.*
import java.io.File
import java.util.Calendar

var failures = 0
fun check(name: String, ok: Boolean, detail: String = "") {
    if (!ok) { failures++; println("FAIL  $name  $detail") }
}

fun cal(y: Int, m: Int, d: Int, h: Int, min: Int): Long =
    Calendar.getInstance().apply { clear(); set(y, m - 1, d, h, min, 0) }.timeInMillis

fun fields(ms: Long): String {
    val c = Calendar.getInstance().apply { timeInMillis = ms }
    return "%02d/%02d/%d %02d:%02d".format(c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR), c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
}

fun main() {
    val modelLines = File("model.txt").readLines()
    val clf = CategoryClassifier.parse(modelLines)

    // 1. Đối chiếu với bản Python độc lập
    var n = 0
    for (line in File("parity.tsv").readLines()) {
        val p = line.split('\t')
        val top = clf.predict(p[0]).first()
        n++
        check("parity '${p[0]}'", top.label == p[1] && Math.abs(top.probability - p[2].toDouble()) < 1e-4, "kotlin=${top.label}/${top.probability} python=${p[1]}/${p[2]}")
    }
    println("parity: $n câu so với Python")

    // 2. Parser
    val now = cal(2026, 11, 24, 15, 30)
    val parser = SmartEntryParser(clf)
    data class Case(val text: String, val amount: Long?, val date: String?, val title: String? = null, val cat: String? = null)
    val cases = listOf(
        Case("hôm nay ăn phở 50k", 50_000, "24/11/2026 15:30", "Ăn phở", "cat_1"),
        Case("hôm qua cà phê 35k", 35_000, "23/11/2026 15:30", null, "cat_1"),
        Case("ăn phở 50", 50_000, "24/11/2026 15:30", "Ăn phở"),
        Case("lương tháng 11 được 10tr", 10_000_000, "24/11/2026 15:30", null, "cat_8"),
        Case("mua laptop 1tr2", 1_200_000, null),
        Case("mua nồi 1tr500", 1_500_000, null),
        Case("đi du lịch 2 triệu rưỡi", 2_500_000, null),
        Case("tiền nhà 1,5tr", 1_500_000, null, null, "cat_5"),
        Case("mua sách 85.000đ", 85_000, null, null, "cat_7"),
        Case("sửa xe 300 nghìn", 300_000, null),
        Case("bán đồ cũ 2 củ", 2_000_000, null),
        Case("trà sữa 45 ngàn", 45_000, null),
        Case("ngày 15/11 đổ xăng 60k", 60_000, "15/11/2026 15:30", null, "cat_2"),
        Case("20/11 tiền điện 450k", 450_000, "20/11/2026 15:30", null, "cat_5"),
        Case("tối qua đi grab 80k", 80_000, "23/11/2026 19:00", "Đi grab", "cat_2"),
        Case("đi grab tối qua 80k", 80_000, "23/11/2026 19:00", "Đi grab tối", "cat_2"),
        Case("sáng nay cà phê 30k", 30_000, "24/11/2026 08:00", null, "cat_1"),
        Case("ăn tối 19h30 hôm qua 120k", 120_000, "23/11/2026 19:30", "Ăn tối", "cat_1"),
        Case("2 ly cà phê 60k", 60_000, null),
        Case("mua 3 áo 500", 500_000, null, "Mua 3 áo"),
        Case("ăn phở 50k và cà phê 30k", 50_000, null, "Ăn phở và cà phê"),
        Case("xem phim hết 90k", 90_000, null, null, "cat_4"),
        Case("chi 200k cho ăn lẩu", 200_000, null, "Ăn lẩu"),
        Case("hhôm nay không tiêu gì", null, null),
        Case("hom qua an pho 45k", 45_000, "23/11/2026 15:30", null, "cat_1"),
        Case("nhận lương 8tr hôm nay", 8_000_000, "24/11/2026 15:30", "Nhận lương", "cat_8"),
        Case("vé xe 250k ngày 3 tháng 11", 250_000, "03/11/2026 15:30", null, "cat_2"),
        Case("25/12 mua quà 300k", 300_000, "25/12/2025 15:30"),
        Case("hôm kia nhậu 7 giờ tối 300k", 300_000, "22/11/2026 19:00", null, "cat_1"),
        Case("cafe 1.5tr", 1_500_000, null),
    )
    for (c in cases) {
        val r = parser.parse(c.text, now)
        check("amount '${c.text}'", r.amount == c.amount, "got=${r.amount} want=${c.amount}")
        if (c.date != null) check("date '${c.text}'", fields(r.dateMillis) == c.date, "got=${fields(r.dateMillis)} want=${c.date}")
        if (c.title != null) check("title '${c.text}'", r.title == c.title, "got='${r.title}' want='${c.title}'")
        if (c.cat != null) check("cat '${c.text}'", r.predictions.first().label == c.cat, "got=${r.predictions.first()} want=${c.cat}")
        println("  %-34s -> %-12s %-17s '%s' %s %s".format(c.text, r.amount, fields(r.dateMillis), r.title, r.predictions.first().label, r.warnings))
    }
    check("warning nhiều số tiền", parser.parse("ăn phở 50k và cà phê 30k", now).warnings.isNotEmpty())
    check("không cảnh báo khi có số lượng", parser.parse("mua 3 áo 500", now).warnings.isEmpty())
    check("warning không có tiền", parser.parse("ăn phở", now).warnings.isNotEmpty())

    // 3. Học thêm trên máy (bộ nhớ theo ví dụ)
    val natural = File("natural_test.csv").readLines().drop(1).map { it.substringBeforeLast(',') to it.substringAfterLast(',') }
    fun acc(c: CategoryClassifier) = natural.count { (t, l) -> c.predict(t).first().label == l }
    val before = acc(clf)
    val wrongOnes = natural.filter { (t, l) -> clf.predict(t).first().label != l }
    var totalBroken = 0
    for ((q, target) in wrongOnes) {
        val fresh = CategoryClassifier.parse(modelLines)
        val a0 = acc(fresh)
        fresh.remember(q, target)
        check("học: '$q' -> $target", fresh.predict(q).first().label == target)
        check("học: biến thể 'hôm qua $q'", fresh.predict("hôm qua $q").first().label == target)
        val broken = natural.count { (t, l) -> t != q && fresh.predict(t).first().label != l && CategoryClassifier.parse(modelLines).predict(t).first().label == l }
        totalBroken += broken
        check("học: không làm hỏng câu khác ($q)", broken == 0, "hỏng $broken")
        check("học: độ chính xác tăng đúng 1", acc(fresh) == a0 + 1, "${acc(fresh)} vs $a0")
    }
    println("học: ${wrongOnes.size} câu sai, mỗi câu sửa riêng, tổng số câu khác bị hỏng = $totalBroken ; chính xác gốc $before/${natural.size}")

    val custom = CategoryClassifier.parse(modelLines)
    custom.remember("mua đồ ăn cho mèo 100k", "cat_custom")
    check("học: danh mục mới", custom.predict("mua đồ ăn cho mèo 100k").first().label == "cat_custom")
    check("học: danh mục mới, câu biến thể", custom.predict("hôm qua mua đồ ăn cho mèo 150k").first().label == "cat_custom")
    check("học: danh mục mới không cướp câu khác", custom.predict("đổ xăng 50k").first().label == "cat_2" && custom.predict("hôm nay ăn phở 50k").first().label == "cat_1")
    custom.remember("mua đồ ăn cho mèo 100k", "cat_1")
    check("học: đổi ý, gõ lại cùng câu", custom.predict("mua đồ ăn cho mèo 100k").first().label == "cat_1" && custom.memoryEntries().size == 1)

    val restored = CategoryClassifier.parse(modelLines)
    restored.restoreMemory(custom.memoryEntries())
    check("bộ nhớ: lưu rồi nạp lại", restored.predict("mua đồ ăn cho mèo 100k").first().label == "cat_1" && restored.memoryEntries() == custom.memoryEntries())
    check("bộ nhớ: xóa", restored.also { it.clearMemory() }.memoryEntries().isEmpty())

    println(if (failures == 0) "TẤT CẢ ĐẠT" else "$failures lỗi")
}
