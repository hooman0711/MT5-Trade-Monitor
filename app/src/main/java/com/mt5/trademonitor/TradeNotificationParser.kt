
package com.mt5.trademonitor

data class ParsedTradeNotification(
    val eventType: String,
    val symbol: String?,
    val side: String?,
    val volume: String?,
    val price: String?,
    val sl: String?,
    val tp: String?,
    val orderId: String?,
    val dealId: String?,
    val rawText: String
)

object TradeNotificationParser {

    private val symbolRegex =
        Regex("""\b[A-Z][A-Z0-9]{2,11}(?:[._-][A-Z0-9]{1,8})?\b""")

    private fun extract(
        text: String,
        patterns: List<String>
    ): String? {
        for (pattern in patterns) {
            val match = Regex(
                pattern,
                RegexOption.IGNORE_CASE
            ).find(text)

            if (match != null) {
                return match.groupValues.lastOrNull()
                    ?.takeIf { it.isNotBlank() }
            }
        }
        return null
    }

    fun parse(raw: String): ParsedTradeNotification {

        val text = raw.replace("\n", " ").trim()
        val lower = text.lowercase()

        val eventType = when {
            "canceled order" in lower ||
            "cancelled order" in lower ->
                "لغو سفارش"

            "added order" in lower ->
                "سفارش جدید"

            "modified" in lower ||
            "amended" in lower ->
                "اصلاح سفارش"

            "deal" in lower ->
                "معامله انجام‌شده"

            "position" in lower ->
                "موقعیت معاملاتی"

            else ->
                "اعلان شناسایی‌نشده"
        }

        val side = when {
            Regex("""\bbuy\b""", RegexOption.IGNORE_CASE)
                .containsMatchIn(text) -> "BUY"

            Regex("""\bsell\b""", RegexOption.IGNORE_CASE)
                .containsMatchIn(text) -> "SELL"

            else -> null
        }

        val symbol = symbolRegex.findAll(text)
            .map { it.value }
            .firstOrNull {
                it !in setOf(
                    "BUY", "SELL", "DEAL",
                    "ORDER", "POSITION", "SL", "TP"
                )
            }

        val volume = extract(
            text,
            listOf(
                """(?:volume|lots?|lot)\s*[:=]?\s*([0-9]+(?:[.,][0-9]+)?)""",
                """\b(?:buy|sell)\s+([0-9]+(?:[.,][0-9]+)?)\b"""
            )
        )

        val price = extract(
            text,
            listOf(
                """(?:price|at)\s*[:=]?\s*([0-9]+(?:[.,][0-9]+)?)""",
                """@\s*([0-9]+(?:[.,][0-9]+)?)"""
            )
        )

        val sl = extract(
            text,
            listOf(
                """\bSL\s*[:=]?\s*([0-9]+(?:[.,][0-9]+)?)"""
            )
        )

        val tp = extract(
            text,
            listOf(
                """\bTP\s*[:=]?\s*([0-9]+(?:[.,][0-9]+)?)"""
            )
        )

        val orderId = extract(
            text,
            listOf(
                """(?:order|ticket)\s*[#:=]?\s*(\d+)"""
            )
        )

        val dealId = extract(
            text,
            listOf(
                """deal\s*[#:=]?\s*(\d+)"""
            )
        )

        return ParsedTradeNotification(
            eventType = eventType,
            symbol = symbol,
            side = side,
            volume = volume,
            price = price,
            sl = sl,
            tp = tp,
            orderId = orderId,
            dealId = dealId,
            rawText = raw
        )
    }
}
