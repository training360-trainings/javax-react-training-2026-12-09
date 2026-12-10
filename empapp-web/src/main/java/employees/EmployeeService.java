package employees;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public Flux<EmployeeDto> listEmployees() {
        return employeeRepository
                .findAll()
                .map(EmployeeService::toDto);
    }

    public Mono<EmployeeDto> createEmployee(Mono<EmployeeDto> employee) {
        return employee
                .map(EmployeeService::createEmployee)
                .flatMap(employeeRepository::save)
                .map(EmployeeService::toDto);
    }

    public Mono<EmployeeDto> findEmployeeById(long id) {
        return employeeRepository
                .findById(id)
                .map(EmployeeService::toDto);
    }

    public Mono<EmployeeDto> updateEmployee(long id, Mono<EmployeeDto> employee) {
        return employeeRepository
                .findById(id)
                .zipWith(employee, (existing, dto) -> new Employee(existing.id(), dto.name()))
                .flatMap(employeeRepository::save)
                .map(EmployeeService::toDto);
    }

    public Mono<EmployeeDto> deleteEmployee(long id) {
        return employeeRepository
                .findById(id)
                .flatMap(e -> employeeRepository.delete(e).thenReturn(e))
                .map(EmployeeService::toDto);
    }

    private static Employee createEmployee(EmployeeDto e) {
        return Employee.createEmployee(e.name());
    }

    private static EmployeeDto toDto(Employee e) {
        return new EmployeeDto(e.id(), e.name());
    }

}
