package cl.triskeledu.retos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

@SpringBootApplication
public class RetosApplication {
    public static void main(String[] args) {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException error) {
            throw new IllegalStateException("No se pudo preparar la carpeta de datos H2", error);
        }
        SpringApplication.run(RetosApplication.class, args);
    }
}
