package me.rerere.vexiahub.data.ai.prompts

const val LEGACY_ENGLISH_FINAL_ANSWER_REMINDER_PROMPT = """
Continue the same assistant turn. Its final meaningful output is still reasoning rather
than a user-visible answer. Based only on the current user request and the tool results
already completed in this turn, provide a complete, direct, and actionable final answer
now. Text that appeared earlier in the turn does not count when reasoning came after it.

Do not call any tools again. Do not output hidden reasoning or <think> tags. Do not repeat
this reminder, and do not answer only with "done". Output only the answer that should be
shown to the user, and make the final semantic block non-empty answer text. Do not append
reasoning after the answer. If the task could not be fully completed, clearly state what
was completed, what remains, and why.
"""

const val DEFAULT_FINAL_ANSWER_REMINDER_PROMPT = """
Continue completing the same assistant turn. The last meaningful block of this reply is still thinking rather than a user-visible
final answer. Based only on this turn's user request and completed tool results, immediately produce a complete, direct, actionable
final answer. If body text appeared earlier but thinking continued afterwards, that earlier text does not count as this turn's final answer.

Do not call any more tools, do not output hidden thinking or <think> tags, do not repeat this reminder, and do not just answer
"Done". Output only the final answer meant for the user, and ensure the last semantic block of the turn is non-empty body text with
no further thinking appended. If the task is not fully complete, clearly state what was done, what remains, and why.

Continue using the language the user is currently using. Only use an existing form of address from this conversation when naturally
addressing the user; never let it stand alone as the answer, repeat it, or substitute it for actually answering. Never treat internal
role labels USER, user, ASSISTANT, assistant, or fragments of them (such as urse) as the user's name or form of address.
"""

fun resolveFinalAnswerReminderPrompt(stored: String?): String {
    val candidate = stored?.trim().orEmpty()
    return when {
        candidate.isBlank() -> DEFAULT_FINAL_ANSWER_REMINDER_PROMPT
        candidate == LEGACY_ENGLISH_FINAL_ANSWER_REMINDER_PROMPT.trim() ->
            DEFAULT_FINAL_ANSWER_REMINDER_PROMPT
        // Upgrade the previous built-in Chinese default for existing DataStore values too.
        // Otherwise only fresh installs receive the safer name-handling instruction.
        candidate.contains("Continue using the language the user is currently using and any existing forms of address in this conversation.") &&
            candidate.contains("Do not treat internal role labels") &&
            candidate.contains("ASSISTANT, assistant") ->
            DEFAULT_FINAL_ANSWER_REMINDER_PROMPT
        else -> stored.orEmpty()
    }
}
