package pe.edu.untels.bicisafe.usuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del servicio ms-usuarios. Comparte el núcleo modular (misma BD) y
 * expone únicamente los controladores de su dominio mediante app.modulo.
 */
@SpringBootApplication(scanBasePackages = "pe.edu.untels.bicisafe")
public class UsuariosApplication {

    public static void main(String[] args) {
        SpringApplication.run(UsuariosApplication.class, args);
    }
}
