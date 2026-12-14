package com.example.precarepregrancyai.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

private val HEADING = Regex("^#{1,6}\\s+")
private val BULLET = Regex("^\\s*[-*+]\\s+")
private val INLINE = Regex("\\*\\*(.+?)\\*\\*|__(.+?)__|(?<![*\\w])\\*(?!\\s)(.+?)(?<!\\s)\\*(?![*\\w])|`([^`]+)`")

/**
 * Renders the small subset of Markdown that Maya's answers use (from the rules engine and from the
 * AI models): **bold**, *italic*, `code`, # headings and "-" or "*" bullets. Anything else stays as text.
 */
fun chatMarkdown(text: String): AnnotatedString = buildAnnotatedString {
    text.replace("\r\n", "\n").split('\n').forEachIndexed { index, rawLine ->
        if (index > 0) append('\n')
        var line = rawLine
        if (HEADING.containsMatchIn(line)) {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { appendInline(line.replace(HEADING, "")) }
            return@forEachIndexed
        }
        if (BULLET.containsMatchIn(line)) {
            append("• ")
            line = line.replace(BULLET, "")
        }
        appendInline(line)
    }
}

private fun AnnotatedString.Builder.appendInline(line: String) {
    var last = 0
    for (m in INLINE.findAll(line)) {
        append(line.substring(last, m.range.first))
        val (bold, boldAlt, italic, code) = m.destructured
        when {
            bold.isNotEmpty() -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
            boldAlt.isNotEmpty() -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(boldAlt) }
            italic.isNotEmpty() -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(italic) }
            else -> withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(code) }
        }
        last = m.range.last + 1
    }
    append(line.substring(last))
}
