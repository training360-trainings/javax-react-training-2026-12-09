package employees;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public Flux<EmployeeDto> listEmployees() {
        return employeeService.listEmployees();
    }

    @PostMapping
    public Mono<ResponseEntity<EmployeeDto>> createEmployee(@Valid @RequestBody Mono<EmployeeDto> employee) {
        return employeeService
                .createEmployee(employee)
                .map(e -> ResponseEntity.created(URI.create(
                        "/api/employees/" + e.id()
                )).body(e));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<EmployeeDto>> findEmployeeById(@PathVariable("id") long id) {
        return employeeService
                .findEmployeeById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build())
                ;
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<EmployeeDto>> updateEmployee(@PathVariable("id") long id, @Valid @RequestBody Mono<EmployeeDto> employee) {
        return employeeService
                .updateEmployee(id, employee)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteEmployee(@PathVariable("id") long id) {
        return employeeService
                .deleteEmployee(id)
                .map(e -> ResponseEntity.noContent().<Void>build())
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
