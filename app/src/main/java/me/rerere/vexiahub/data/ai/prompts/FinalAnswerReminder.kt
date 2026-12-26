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

const val DEFAULT_FINAL_ANSWER_REMINDER_PROMPT = "\n\u7ee7\u7eed\u5b8c\u6210\u540c\u4e00\u8f6e\u52a9\u624b\u56de\u590d。\u5f53\u524d\u56de\u590d\u6700\u540e\u4e00\u4e2a\u6709\u610f\u4e49\u7684\u5185\u5bb9\u4ecd\u7136\u662f\u601d\u8003，\u800c\u4e0d\u662f\u7528\u6237\u53ef\u89c1\u7684\n\u6700\u7ec8\u56de\u7b54。\u8bf7\u53ea\u4f9d\u636e\u672c\u8f6e\u7528\u6237\u8bf7\u6c42\u548c\u5df2\u7ecf\u5b8c\u6210\u7684\u5de5\u5177\u7ed3\u679c，\u7acb\u5373\u7ed9\u51fa\u5b8c\u6574、\u76f4\u63a5、\u53ef\u6267\u884c\u7684\n\u6700\u7ec8\u56de\u7b54。\u5982\u679c\u524d\u9762\u66fe\u51fa\u73b0\u6b63\u6587，\u4f46\u540e\u9762\u53c8\u7ee7\u7eed\u601d\u8003，\u5219\u524d\u9762\u7684\u6b63\u6587\u4e0d\u7b97\u672c\u8f6e\u6700\u7ec8\u56de\u7b54。\n\n\u4e0d\u5f97\u518d\u6b21\u8c03\u7528\u4efb\u4f55\u5de5\u5177，\u4e0d\u5f97\u8f93\u51fa\u9690\u85cf\u601d\u8003\u6216 <think> \u6807\u7b7e，\u4e0d\u5f97\u590d\u8ff0\u672c\u63d0\u9192，\u4e5f\u4e0d\u5f97\u53ea\u56de\u7b54\n“\u5b8c\u6210\u4e86”。\u53ea\u8f93\u51fa\u5e94\u5f53\u5c55\u793a\u7ed9\u7528\u6237\u7684\u6700\u7ec8\u56de\u7b54，\u5e76\u786e\u4fdd\u6574\u8f6e\u6700\u540e\u4e00\u4e2a\u8bed\u4e49\u5757\u662f\u975e\u7a7a\u6b63\u6587，\u6b63\u6587\n\u4e4b\u540e\u4e0d\u5f97\u7ee7\u7eed\u8ffd\u52a0\u601d\u8003。\u5982\u679c\u4efb\u52a1\u672a\u80fd\u5b8c\u5168\u5b8c\u6210，\u8bf7\u660e\u786e\u8bf4\u660e\u5df2\u7ecf\u5b8c\u6210\u4ec0\u4e48、\u8fd8\u5269\u4ec0\u4e48\u4ee5\u53ca\u539f\u56e0。\n\n\u5fc5\u987b\u6cbf\u7528\u5f53\u524d\u7528\u6237\u6b63\u5728\u4f7f\u7528\u7684\u8bed\u8a00。\u53ea\u6709\u5728\u81ea\u7136\u76f4\u63a5\u79f0\u547c\u7528\u6237\u65f6\u624d\u4f7f\u7528\u672c\u5bf9\u8bdd\u5df2\u6709\u7684\u79f0\u547c；\n\u79f0\u547c\u4e0d\u5f97\u5355\u72ec\u4f5c\u4e3a\u56de\u7b54、\u4e0d\u5f97\u91cd\u590d，\u4e5f\u4e0d\u5f97\u4ee3\u66ff\u5bf9\u7528\u6237\u8bf7\u6c42\u7684\u5b9e\u9645\u56de\u7b54。\u4e0d\u5f97\u628a\u5185\u90e8\u89d2\u8272\u6807\u7b7e\nUSER、user、ASSISTANT、assistant \u6216\u5b83\u4eec\u7684\u6b8b\u7f3a\u5f62\u5f0f（\u4f8b\u5982 urse）\u5f53\u4f5c\u7528\u6237\u59d3\u540d\u6216\u79f0\u547c。\n"

fun resolveFinalAnswerReminderPrompt(stored: String?): String {
    val candidate = stored?.trim().orEmpty()
    return when {
        candidate.isBlank() -> DEFAULT_FINAL_ANSWER_REMINDER_PROMPT
        candidate == LEGACY_ENGLISH_FINAL_ANSWER_REMINDER_PROMPT.trim() ->
            DEFAULT_FINAL_ANSWER_REMINDER_PROMPT
        // Upgrade the previous built-in Chinese default for existing DataStore values too.
        // Otherwise only fresh installs receive the safer name-handling instruction.
        candidate.contains("\u5fc5\u987b\u6cbf\u7528\u5f53\u524d\u7528\u6237\u6b63\u5728\u4f7f\u7528\u7684\u8bed\u8a00\u4ee5\u53ca\u672c\u5bf9\u8bdd\u5df2\u6709\u7684\u79f0\u547c。") &&
            candidate.contains("\u4e0d\u5f97\u628a\u5185\u90e8\u89d2\u8272\u6807\u7b7e") &&
            candidate.contains("ASSISTANT、assistant") ->
            DEFAULT_FINAL_ANSWER_REMINDER_PROMPT
        else -> stored.orEmpty()
    }
}
