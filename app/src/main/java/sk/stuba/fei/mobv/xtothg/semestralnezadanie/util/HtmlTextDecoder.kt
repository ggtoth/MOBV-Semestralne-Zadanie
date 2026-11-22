package sk.stuba.fei.mobv.xtothg.semestralnezadanie.util

import androidx.core.text.HtmlCompat

object HtmlTextDecoder {
    fun decode(htmlText: String?): String {
        if (htmlText.isNullOrEmpty()) return ""
        return try {
            HtmlCompat.fromHtml(htmlText, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()
        } catch (e: Throwable) {
            // Fallback for JVM unit test environment where android.text.Html is unmocked
            htmlText.replace("&quot;", "\"")
                .replace("&#039;", "'")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .trim()
        }
    }
}
