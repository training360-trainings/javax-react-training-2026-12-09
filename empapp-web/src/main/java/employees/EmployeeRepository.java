package employees;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
// Ez túl általános, több perzisztens technológia esetén specializálni kell: import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface EmployeeRepository extends R2dbcRepository<Employee, Long> {
}
