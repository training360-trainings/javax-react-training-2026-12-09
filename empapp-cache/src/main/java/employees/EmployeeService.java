package employees;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    private final ReactiveRedisTemplate<Long, EmployeeDto> redisTemplate;

//    @Cacheable(cacheNames = "employees")
    public Flux<EmployeeDto> listEmployees() {
        return employeeRepository
                .findAllDto();
    }

//    @CacheEvict(cacheNames = "employees", allEntries = true)
    public Mono<EmployeeDto> createEmployee(Mono<EmployeeDto> employee) {
        return employee

                .flatMap(dto -> employeeRepository.existsByName(dto.name())
                        .flatMap(exists -> exists ?
                                Mono.error(new EmployeeAlreadyExistsException("Already exists: " + dto.name())) :
                                Mono.just(dto)
                                ))
                .map(EmployeeService::createEmployee)
                .flatMap(employeeRepository::save)
                .map(EmployeeService::toDto);
    }

    public Mono<EmployeeDto> findEmployeeById(long id) {
        return redisTemplate
                .opsForValue()
                .get(id)
                .switchIfEmpty(
                        employeeRepository.findDtoById(id)
                                .flatMap(dto -> redisTemplate.opsForValue().set(id, dto)
                                .thenReturn(dto))
                );
    }

//    @CacheEvict(cacheNames = "employees", allEntries = true)
    public Mono<EmployeeDto> updateEmployee(long id, Mono<EmployeeDto> employee) {
        return employeeRepository
                .findById(id)
                .zipWith(employee, (existing, dto) -> new Employee(existing.id(), dto.name()))
                .flatMap(employeeRepository::save)
                .map(EmployeeService::toDto)
                .flatMap(dto -> redisTemplate.opsForValue().set(id, dto)
                        .thenReturn(dto));
    }

//    @CacheEvict(cacheNames = "employees", allEntries = true)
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
