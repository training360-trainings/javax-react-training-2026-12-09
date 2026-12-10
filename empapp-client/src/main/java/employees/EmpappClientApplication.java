package employees;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.service.registry.HttpServiceGroup;
import org.springframework.web.service.registry.ImportHttpServices;

@SpringBootApplication
@ImportHttpServices(group = "employees", types = EmployeeClient.class, clientType = HttpServiceGroup.ClientType.WEB_CLIENT)
@RequiredArgsConstructor
@Slf4j
public class EmpappClientApplication implements CommandLineRunner {

    private final EmployeeClient employeeClient;

    public static void main(String[] args) {
        SpringApplication.run(EmpappClientApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        employeeClient
                .listEmployees()
                .doOnNext(e -> log.info("Name: {}", e.name()))
                .blockLast();
    }
}
