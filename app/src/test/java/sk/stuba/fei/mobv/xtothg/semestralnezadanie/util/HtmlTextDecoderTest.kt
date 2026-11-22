package sk.stuba.fei.mobv.xtothg.semestralnezadanie.util

import org.junit.Assert.assertEquals
import org.junit.Test

class HtmlTextDecoderTest {

    @Test
    fun decode_htmlEntities_convertsToCleanText() {
        val rawText = "&quot;Hello World&quot; &amp; Don&#039;t stop"
        val decoded = HtmlTextDecoder.decode(rawText)
        assertEquals("\"Hello World\" & Don't stop", decoded)
    }

    @Test
    fun decode_nullOrEmpty_returnsEmptyString() {
        assertEquals("", HtmlTextDecoder.decode(null))
        assertEquals("", HtmlTextDecoder.decode(""))
    }
}
