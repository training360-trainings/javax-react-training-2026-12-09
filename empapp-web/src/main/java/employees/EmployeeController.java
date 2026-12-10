package employees;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
    public Mono<ResponseEntity<EmployeeDto>> createEmployee(@RequestBody Mono<EmployeeDto> employee) {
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
    public Mono<EmployeeDto> updateEmployee(@PathVariable("id") long id, @RequestBody Mono<EmployeeDto> employee) {
        return employeeService.updateEmployee(employee);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteEmployee(@PathVariable("id") long id) {
        return employeeService.deleteEmployee(id);
    }
}
