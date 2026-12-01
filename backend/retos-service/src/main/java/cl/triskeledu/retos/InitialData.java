package cl.triskeledu.retos;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InitialData {
    @Bean
    CommandLineRunner seedRetos(RetoRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Reto("Descubre la IA", "Observa el lugar y explica con tus palabras qué es una IA.", "Plaza de Armas", false));
                repository.save(new Reto("Cámara y reconocimiento", "Investiga cómo una app reconoce formas y códigos QR.", "Cerro Santa Lucía", false));
                repository.save(new Reto("Arte y algoritmos", "Compara una obra de arte con una imagen generada por IA.", "Museo de Bellas Artes", false));
            }
        };
    }
}
