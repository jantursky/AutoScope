package com.jantursky.autoscope.phone

import com.jantursky.autoscope.R
import java.io.File
import java.util.Locale

/** English text of a [UiText], read from the default `strings.xml`, so tests can assert on what the user reads. */
private val ENGLISH: Map<String, String> by lazy<Map<String, String>> {
    val xml = File("src/main/res/values/strings.xml").readText()
    Regex("""<string name="([^"]+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL).findAll(xml).associate { match ->
        match.groupValues[1] to match.groupValues[2].replace("&gt;", ">").replace("&lt;", "<").replace("&amp;", "&").replace("\\'", "'").replace("\\u2192", "→")
    }
}

private val NAMES: Map<Int, String> by lazy<Map<Int, String>> { R.string::class.java.fields.associate { it.getInt(null) to it.name } }

val UiText.en: String
    get() = when (this) {
        is UiText.Raw -> text
        is UiText.Joined -> parts.joinToString(separator) { it.en }
        is UiText.Res -> String.format(Locale.ENGLISH, ENGLISH.getValue(NAMES.getValue(id)), *args.map { if (it is UiText) it.en else it }.toTypedArray())
    }
