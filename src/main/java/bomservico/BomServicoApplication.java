package bomservico;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BomServicoApplication {
    public static void main(String[] args) {
        SpringApplication.run(BomServicoApplication.class, args);
    }
}
