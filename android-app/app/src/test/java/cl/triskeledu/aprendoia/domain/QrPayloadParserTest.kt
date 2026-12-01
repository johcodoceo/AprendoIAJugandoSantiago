package cl.triskeledu.aprendoia.domain

import org.junit.Assert.*
import org.junit.Test

class QrPayloadParserTest {
    private val valid = """{"type":"aprendo_ia_qr","version":1,"pointId":1,"videoTitle":"IA","videoUrl":"https://youtube.com/video","code":"demo-santiago-ia-01"}"""

    @Test fun validPayload() {
        val result = QrPayloadParser.parse(valid)
        assertNotNull(result)
        assertEquals(1L, result!!.pointId)
    }

    @Test fun rejectsOtherQr() {
        assertNull(QrPayloadParser.parse("https://google.com"))
        assertNull(QrPayloadParser.parse(valid.replace("aprendo_ia_qr", "otro_formato")))
    }

    @Test fun rejectsNonHttpsUrl() {
        assertNull(QrPayloadParser.parse(valid.replace("https://", "http://")))
    }

    @Test fun rejectsOversizedContent() {
        assertNull(QrPayloadParser.parse("x".repeat(2050)))
    }

    @Test fun onlyExpectedCatalogContentMatches() {
        val payload = QrPayloadParser.parse(valid)!!
        assertTrue(QrContentRules.matches(payload, 1, "IA", "https://youtube.com/video", "demo-santiago-ia-01"))
        assertFalse(QrContentRules.matches(payload, 1, "IA", "https://untrusted.test", "demo-santiago-ia-01"))
        assertFalse(QrContentRules.matches(payload, 2, "IA", "https://youtube.com/video", "demo-santiago-ia-01"))
    }
}
