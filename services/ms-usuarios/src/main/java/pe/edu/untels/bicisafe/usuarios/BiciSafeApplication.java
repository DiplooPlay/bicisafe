package pe.edu.untels.bicisafe.usuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
public class BiciSafeApplication {

	public static void main(String[] args) {
		SpringApplication.run(BiciSafeApplication.class, args);
	}

}
