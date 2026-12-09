package employees;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

class EmployeeTest {

    @Test
    void elements() {
        Flux<String> names =
                Flux.just(new Employee(1L, "John Doe", 1970),
                        new Employee(2L, "Jane Doe", 1980))
                        .map(Employee::name);

        StepVerifier.create(names)
                .expectNext("John Doe")
                .expectNext("Jane Doe")
                .verifyComplete();
    }
}
