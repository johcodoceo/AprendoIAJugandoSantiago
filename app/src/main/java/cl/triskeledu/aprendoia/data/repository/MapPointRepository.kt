package cl.triskeledu.aprendoia.data.repository

import cl.triskeledu.aprendoia.data.local.MapPointDao
import cl.triskeledu.aprendoia.data.local.MapPointEntity

class MapPointRepository(private val dao: MapPointDao) {
    val points = dao.observeAll()

    /** Inserta puntos académicos por id sin reemplazar modificaciones futuras. */
    suspend fun seedDefaults() = dao.insertDefaults(
        listOf(
            MapPointEntity(
                1, "Plaza de Armas",
                "Centro histórico de Santiago, rodeado de edificios patrimoniales. Punto de práctica para descubrir una futura cápsula de inteligencia artificial.",
                -33.4372, -70.6506, true
            ),
            MapPointEntity(
                2, "Cerro Santa Lucía",
                "Cerro urbano de jardines y miradores. Ideal para vincular recorridos históricos con contenido educativo.",
                -33.4408, -70.6422, true
            ),
            MapPointEntity(
                3, "Museo Nacional de Bellas Artes",
                "Museo situado junto al Parque Forestal, dedicado a las artes visuales y la cultura.",
                -33.4359, -70.6432, true
            ),
            MapPointEntity(
                4, "Palacio de La Moneda",
                "Edificio histórico y sede del Poder Ejecutivo de Chile, ubicado en el centro de Santiago.",
                -33.4429, -70.6539, true
            ),
            MapPointEntity(
                5, "Barrio Lastarria",
                "Sector cultural con calles patrimoniales, librerías y espacios de encuentro.",
                -33.4393, -70.6382, true
            ),
            MapPointEntity(
                6, "Parque Forestal",
                "Espacio público junto al río Mapocho con senderos, áreas verdes y actividades culturales.",
                -33.4354, -70.6391, false
            )
        )
    )
}
