package cl.triskeledu.aprendoia.domain

/** Reglas de negocio comprobables sin Android. */
object SelfieRules {
    fun validEvidence(faceFound: Boolean, matchingQr: Boolean) = faceFound && matchingQr
    fun eligiblePlace(isTourist: Boolean, qrDiscovered: Boolean) = isTourist && qrDiscovered
    fun qualifies(isTourist: Boolean, qrDiscovered: Boolean, faceFound: Boolean, matchingQr: Boolean) =
        eligiblePlace(isTourist, qrDiscovered) && validEvidence(faceFound, matchingQr)
}
