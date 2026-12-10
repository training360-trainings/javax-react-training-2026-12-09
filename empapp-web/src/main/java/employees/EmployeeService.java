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

    public Mono<EmployeeDto> updateEmployee(Mono<EmployeeDto> employee) {
        return employee
                .map(EmployeeService::toEntity)
                .flatMap(employeeRepository::save)
                .map(EmployeeService::toDto);
    }

    public Mono<Void> deleteEmployee(long id) {
        return employeeRepository.deleteById(id);
    }

    private static Employee createEmployee(EmployeeDto e) {
        return Employee.createEmployee(e.name());
    }

    private static EmployeeDto toDto(Employee e) {
        return new EmployeeDto(e.id(), e.name());
    }

    private static Employee toEntity(EmployeeDto e) {
        return new Employee(e.id(), e.name());
    }


}
