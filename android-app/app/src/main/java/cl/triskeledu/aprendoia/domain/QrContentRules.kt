package cl.triskeledu.aprendoia.domain

/** Reglas de correspondencia desacopladas de Compose y de Room. */
object QrContentRules {
    fun matches(
        payload: QrPayload,
        expectedPointId: Long,
        expectedTitle: String,
        expectedUrl: String,
        expectedCode: String
    ): Boolean = payload.pointId == expectedPointId &&
        payload.videoTitle == expectedTitle &&
        payload.videoUrl == expectedUrl &&
        payload.code == expectedCode
}
