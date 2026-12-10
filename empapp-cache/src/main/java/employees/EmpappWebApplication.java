package employees;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
//@EnableCaching
public class EmpappWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmpappWebApplication.class, args);
    }

}
