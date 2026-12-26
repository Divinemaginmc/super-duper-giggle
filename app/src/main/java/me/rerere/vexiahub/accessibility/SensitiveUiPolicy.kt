package me.rerere.vexiahub.accessibility

enum class UiAutomationAction {
    WAIT,
    CLICK,
    SET_TEXT,
    SCROLL,
}

data class UiSafetyDecision(
    val allowed: Boolean,
    val code: String,
    val message: String,
)

/**
 * A deliberately conservative guard for UI surfaces where unattended automation can cause
 * irreversible account, payment, or device-control changes.
 */
object SensitiveUiPolicy {
    private val passwordTerms = listOf(
        "password", "passcode", "screen lock", "unlock code", "\u5bc6\u7801", "\u53e3\u4ee4", "\u9501\u5c4f\u5bc6\u7801",
    )
    private val biometricTerms = listOf(
        "biometric", "fingerprint", "face recognition", "face unlock", "\u751f\u7269\u8bc6\u522b", "\u6307\u7eb9", "\u4eba\u8138\u8bc6\u522b",
    )
    private val paymentTerms = listOf(
        "payment", "pay now", "bank", "transfer", "remit",
        "\u4ed8\u6b3e", "\u652f\u4ed8", "\u94f6\u884c", "\u8f6c\u8d26", "\u6c47\u6b3e",
    )
    private val destructiveTerms = listOf(
        "factory reset", "erase all data", "reset phone", "remove device admin",
        "deactivate device administrator", "remove device owner", "\u6062\u590d\u51fa\u5382", "\u6e05\u9664\u6240\u6709\u6570\u636e",
        "\u5220\u9664\u8bbe\u5907\u7ba1\u7406\u5458", "\u505c\u7528\u8bbe\u5907\u7ba1\u7406", "\u79fb\u9664\u8bbe\u5907\u6240\u6709\u8005",
    )
    private val otpTerms = listOf(
        "verification code", "one-time code", "one time code", "otp", "\u9a8c\u8bc1\u7801", "\u6821\u9a8c\u7801", "\u52a8\u6001\u7801",
    )
    private val confirmationTerms = listOf(
        "confirm", "submit", "continue", "verify", "pay", "transfer",
        "\u786e\u8ba4", "\u63d0\u4ea4", "\u7ee7\u7eed", "\u9a8c\u8bc1", "\u652f\u4ed8", "\u8f6c\u8d26",
    )

    fun check(
        window: UiWindowSnapshot,
        action: UiAutomationAction,
        targetSelector: UiNodeSelector? = null,
    ): UiSafetyDecision {
        val visible = buildString {
            append(window.title.orEmpty()).append(' ')
            append(window.className.orEmpty()).append(' ')
            window.nodes.forEach { node ->
                append(node.text.orEmpty()).append(' ')
                append(node.contentDescription.orEmpty()).append(' ')
            }
        }.lowercase()

        val otpSurface = visible.containsAny(otpTerms)
        val explicitPasswordSurface = visible.containsAny(passwordTerms)

        val reason = when {
            explicitPasswordSurface || (window.nodes.any(UiNodeSnapshot::password) && !otpSurface) ->
                "PASSWORD_SURFACE"
            visible.containsAny(biometricTerms) -> "BIOMETRIC_SURFACE"
            visible.containsAny(paymentTerms) -> "PAYMENT_OR_TRANSFER_SURFACE"
            visible.containsAny(destructiveTerms) -> "DEVICE_CONTROL_SURFACE"
            else -> null
        }
        if (reason != null) {
            return UiSafetyDecision(
                allowed = false,
                code = "SENSITIVE_UI_BLOCKED",
                message = "Verified accessibility stopped on a protected $reason page.",
            )
        }

        // Filling an OTP is permitted, but the assistant must hand control back to the user
        // before pressing the page's confirmation/submit action.
        if (action == UiAutomationAction.CLICK && otpSurface) {
            val target = listOfNotNull(
                targetSelector?.text,
                targetSelector?.contentDescription,
                targetSelector?.viewId,
            ).joinToString(" ").lowercase()
            if (target.containsAny(confirmationTerms)) {
                return UiSafetyDecision(
                    allowed = false,
                    code = "OTP_CONFIRMATION_REQUIRES_USER",
                    message = "The verification code may be filled, but confirmation must be performed by the user.",
                )
            }
        }

        return UiSafetyDecision(true, "ALLOWED", "UI operation allowed.")
    }

    private fun String.containsAny(terms: List<String>): Boolean = terms.any(::contains)
}
