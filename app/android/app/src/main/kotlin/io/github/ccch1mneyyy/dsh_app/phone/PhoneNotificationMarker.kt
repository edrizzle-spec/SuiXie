// SuiXie engine integration, modified 2026-12-26. SPDX-License-Identifier: AGPL-3.0-only
package io.github.ccch1mneyyy.dsh_app.phone

/** Visible on both the collapsed title and detached actions; never used to grant access. */
internal object PhoneNotificationMarker {
    private const val PREFIX = "随写AI" // l10n:keep accessibility ownership marker

    fun label(text: CharSequence): String = when {
        text.startsWith(PREFIX) || text.startsWith("Suixie AI") -> text.toString()
        text.toString() == "DSH Go" -> PREFIX
        else -> "$PREFIX $text"
    }

    /** App content and RemoteInput drafts are never attribution evidence. */
    fun onChrome(viewId: String?, editable: Boolean, text: CharSequence?,
                 description: CharSequence?): Boolean {
        if (editable) return false
        if (viewId == null || !viewId.startsWith("android:id/") && !viewId.startsWith("com.android.systemui:id/")) return false
        return viewId.substringAfterLast('/') in chromeSlots && (present(text) || present(description))
    }

    private val chromeSlots = setOf("title", "conversation_text_title", "conversation_title",
        "action0", "action_text", "notification_action_text", "short_critical_text")

    fun present(text: CharSequence?): Boolean = text != null &&
        (text.startsWith(PREFIX, true) || text.startsWith("[DSH]", true) || text.startsWith("Suixie AI", true))
}
