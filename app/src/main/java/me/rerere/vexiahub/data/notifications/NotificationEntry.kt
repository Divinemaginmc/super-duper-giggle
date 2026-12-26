package me.rerere.vexiahub.data.notifications

import java.util.concurrent.ConcurrentHashMap

/**
 * Snapshot of a Notification at the moment it was posted. The listener service stores
 * these in a 100-entry ring buffer so the LLM can query history even after the source
 * notification was dismissed by its owning app.
 */
data class NotificationEntry(
    val key: String,
    val packageName: String,
    val label: String,
    val title: String,
    val text: String,
    val subText: String,
    val postTimeMs: Long,
    val actionTitles: List<String>,
    /** True for foreground-service / persistent notifications (FLAG_ONGOING_EVENT). */
    val ongoing: Boolean = false,
    /** Raw Android notification category. Kept in memory with the notification snapshot. */
    val category: String? = null,
)

/** A verification code derived on demand from an in-memory notification snapshot. */
internal data class NotificationVerificationCode(
    val code: String,
    val sourcePackage: String,
    val sourceLabel: String,
    val observedAtMs: Long,
)

private const val VERIFICATION_CODE_TTL_MS = 10 * 60_000L
private const val VERIFICATION_CODE_CONTEXT_DISTANCE = 80

private val verificationCodePattern = Regex("(?<!\\d)\\d{4,8}(?!\\d)")
private val verificationContextPattern = Regex(
    pattern = """\u9a8c\u8bc1\u7801|\u6821\u9a8c\u7801|\u52a8\u6001\u7801|\u4e00\u6b21\u6027\u5bc6\u7801|\u77ed\u4fe1\u7801|\u5b89\u5168\u7801|(?i:verification\s*code|security\s*code|auth(?:entication)?\s*code|one[-\s]*time\s*(?:password|code)|passcode|\botp\b)""",
)

/**
 * Extract an OTP-like value only when a nearby verification-code marker exists. This is
 * deliberately computed at response time rather than stored in a database or a second cache.
 */
internal fun NotificationEntry.verificationCodeOrNull(
    nowMs: Long = System.currentTimeMillis(),
): NotificationVerificationCode? {
    if (nowMs < postTimeMs || nowMs - postTimeMs > VERIFICATION_CODE_TTL_MS) return null
    val content = listOf(title, text, subText).filter { it.isNotBlank() }.joinToString("\n")
    val contextRanges = verificationContextPattern.findAll(content).map { it.range }.toList()
    if (contextRanges.isEmpty()) return null

    val candidate = verificationCodePattern.findAll(content)
        .map { match ->
            val distance = contextRanges.minOf { context -> rangeDistance(match.range, context) }
            match to distance
        }
        .filter { (_, distance) -> distance <= VERIFICATION_CODE_CONTEXT_DISTANCE }
        .minByOrNull { (_, distance) -> distance }
        ?.first
        ?: return null

    return NotificationVerificationCode(
        code = candidate.value,
        sourcePackage = packageName,
        sourceLabel = label,
        observedAtMs = postTimeMs,
    )
}

private fun rangeDistance(first: IntRange, second: IntRange): Int = when {
    first.last < second.first -> second.first - first.last
    second.last < first.first -> first.first - second.last
    else -> 0
}

private val sensitiveNotificationTerms = listOf(
    "\u652f\u4ed8", "\u4ed8\u6b3e", "\u8f6c\u8d26", "\u6c47\u6b3e", "\u6536\u6b3e", "\u6263\u6b3e", "\u94f6\u884c", "\u4ea4\u6613",
    "payment", "bank", "transfer", "transaction", "purchase",
)
private val confirmationActionPattern = Regex(
    pattern = """\u786e\u8ba4|\u786e\u5b9a|\u540c\u610f|\u5141\u8bb8|\u7ee7\u7eed|\u652f\u4ed8|\u4ed8\u6b3e|\u8f6c\u8d26|\u6c47\u6b3e|\u8d2d\u4e70|\u6388\u6743|""" +
        """\bconfirm\b|\bapprove\b|\bauthorize\b|\ballow\b|\bcontinue\b|""" +
        """\bpay\b|\btransfer\b|\bpurchase\b|\bbuy\b|\bsubmit\b|\byes\b""",
    option = RegexOption.IGNORE_CASE,
)
private val passiveActionPattern = Regex(
    pattern = """\u53d6\u6d88|\u62d2\u7edd|\u5173\u95ed|\u7a0d\u540e|\u67e5\u770b|\u8be6\u60c5|\u6253\u5f00|""" +
        """\bcancel\b|\bdeny\b|\bdecline\b|\bclose\b|\blater\b|""" +
        """\bview\b|\bdetails\b|\bopen\b""",
    option = RegexOption.IGNORE_CASE,
)

/** Blocks confirming or ambiguous actions on a payment-sensitive notification. */
internal fun shouldBlockSensitiveNotificationAction(
    category: String?,
    title: String,
    text: String,
    subText: String,
    actionTitle: String,
): Boolean {
    val normalizedAction = actionTitle.trim().lowercase()
    val normalizedContent = listOfNotNull(category, title, text, subText)
        .joinToString("\n")
        .lowercase()
    val categoryIsPayment = category?.contains("payment", ignoreCase = true) == true
    val contentIsSensitive = sensitiveNotificationTerms.any(normalizedContent::contains)
    if (!categoryIsPayment && !contentIsSensitive) return false

    // On a financial notification, an unknown or untitled action is not safe to dispatch.
    // Explicit confirming words always win over passive words ("View and pay" stays blocked).
    if (confirmationActionPattern.containsMatchIn(normalizedAction)) return true
    if (passiveActionPattern.containsMatchIn(normalizedAction)) return false
    return true
}

internal data class NotificationEffectSnapshot(
    val key: String,
    val postTimeMs: Long,
    val contentSignature: Int,
)

enum class NotificationObservedEffect {
    NOTIFICATION_REMOVED,
    NOTIFICATION_CHANGED,
}

internal fun detectNotificationEffect(
    before: NotificationEffectSnapshot,
    current: NotificationEffectSnapshot?,
): NotificationObservedEffect? = when {
    current == null -> NotificationObservedEffect.NOTIFICATION_REMOVED
    current != before -> NotificationObservedEffect.NOTIFICATION_CHANGED
    else -> null
}

/**
 * Process-local, short-lived idempotency guard. A reservation is made before dispatch so two
 * concurrent tool calls cannot fire the same PendingIntent twice. Reservations intentionally
 * survive uncertain delivery results: retrying an unknown PendingIntent outcome is unsafe.
 */
internal class NotificationActionDeduplicator(
    private val ttlMs: Long = 30_000L,
    private val nowMs: () -> Long = { System.nanoTime() / 1_000_000L },
) {
    private val reservations = ConcurrentHashMap<String, Long>()

    fun reserve(signature: String): Boolean {
        val now = nowMs()
        reservations.forEach { (key, createdAt) ->
            if (now - createdAt >= ttlMs) reservations.remove(key, createdAt)
        }
        while (true) {
            val existing = reservations[signature]
            if (existing != null && now - existing < ttlMs) return false
            if (existing != null) reservations.remove(signature, existing)
            if (reservations.putIfAbsent(signature, now) == null) return true
        }
    }
}
