package cl.triskeledu.aprendoia.domain

/** Lugares habilitados para el jugador. Los ya descubiertos permanecen visibles en su historial. */
object CatalogVisibility {
    fun visiblePointIds(published: Set<Long>, discovered: Set<Long>): Set<Long> =
        published + discovered
}
