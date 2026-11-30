package com.jantursky.autoscope.phone

import android.content.Context
import androidx.annotation.StringRes

/**
 * Text the phone shows, kept as a resource id until a view resolves it, so the models stay pure and
 * testable and the text follows the device language. [Raw] is text that is already final: values and
 * reasons from the report (English on purpose), numbers and names.
 */
sealed interface UiText {
    data class Res(@StringRes val id: Int, val args: List<Any> = emptyList()) : UiText

    data class Raw(val text: String) : UiText

    /** [parts] joined by [separator], each resolved on its own. */
    data class Joined(val parts: List<UiText>, val separator: String = ", ") : UiText
}

internal fun text(@StringRes id: Int, vararg args: Any): UiText = UiText.Res(id, args.toList())

internal fun String.raw(): UiText = UiText.Raw(this)

/** Resolves with the context's current language. Arguments that are [UiText] resolve first. */
fun UiText.resolve(context: Context): String = when (this) {
    is UiText.Raw -> text
    is UiText.Joined -> parts.joinToString(separator) { it.resolve(context) }
    is UiText.Res -> context.getString(id, *args.map { if (it is UiText) it.resolve(context) else it }.toTypedArray())
}
