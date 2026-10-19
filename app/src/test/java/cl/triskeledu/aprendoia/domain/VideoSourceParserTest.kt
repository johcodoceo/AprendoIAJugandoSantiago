package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VideoSourceParserTest {
    @Test fun `admite videos de YouTube con enlaces del catálogo`() {
        assertEquals(VideoSource.YouTube("aircAruvnKk"), VideoSourceParser.parse("https://www.youtube.com/watch?v=aircAruvnKk"))
        assertEquals(VideoSource.YouTube("IHZwWFHWa-w"), VideoSourceParser.parse("https://youtu.be/IHZwWFHWa-w?t=5"))
        assertEquals(VideoSource.YouTube("aircAruvnKk"), VideoSourceParser.parse("https://youtube.com/shorts/aircAruvnKk"))
    }

    @Test fun `admite mp4 por https`() {
        assertEquals(VideoSource.Mp4("https://ejemplo.cl/clase.mp4"), VideoSourceParser.parse("https://ejemplo.cl/clase.mp4"))
    }

    @Test fun `rechaza protocolos host falsos y urls no compatibles`() {
        assertNull(VideoSourceParser.parse("http://www.youtube.com/watch?v=aircAruvnKk"))
        assertNull(VideoSourceParser.parse("https://youtube.com.evil.test/watch?v=aircAruvnKk"))
        assertNull(VideoSourceParser.parse("javascript:alert('hola')"))
        assertNull(VideoSourceParser.parse("https://ejemplo.cl/pagina.html"))
        assertNull(VideoSourceParser.parse("https://www.youtube.com/watch?v=ab"))
    }
}
