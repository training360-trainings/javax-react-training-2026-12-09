package employees;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
// Ez túl általános, több perzisztens technológia esetén specializálni kell: import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface EmployeeRepository extends R2dbcRepository<Employee, Long> {

    @Query("select id, name from employees")
    Flux<EmployeeDto> findAllDto();

    @Query("select id, name from employees where id = :id")
    Mono<EmployeeDto> findDtoById(@Param("id") long id);

    Mono<Boolean> existsByName(String name);
}
