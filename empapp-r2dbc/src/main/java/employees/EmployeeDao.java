package employees;

import io.r2dbc.spi.Connection;
import io.r2dbc.spi.ConnectionFactory;
import io.r2dbc.spi.Result;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class EmployeeDao {

    private final ConnectionFactory connectionFactory;

    public EmployeeDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public Mono<Void> createTable() {
        return Flux.usingWhen(connectionFactory.create(),
                conn -> Flux.from(conn.createStatement("""
                    create table if not exists employees (id serial primary key, name varchar(255))
                   """).execute())
                        .flatMap(Result::getRowsUpdated),
                Connection::close
                ).then();
    }

    public Mono<Employee> save(Employee employee) {
        return Flux.usingWhen(connectionFactory.create(),
                c -> Flux.from(c.createStatement("""
                insert into employees(name) values ($1)
            """).bind("$1", employee.name())
                        .returnGeneratedValues("id")
                        .execute()
                ).flatMap(result -> result.map((row, metadata) -> row.get("id", Long.class))),
                Connection::close)
                .single()
                .map(id -> new Employee(id, employee.name()));
    }

    public Flux<Employee> list() {
        return Flux.usingWhen(connectionFactory.create(),
                c -> Flux.from(c.createStatement("select id, name from employees").execute())
                        .flatMap(result -> result.map((row, metadata) ->
                                new Employee(row.get("id", Long.class), row.get("name", String.class))
                                )),
                Connection::close
                )
        ;
    }
}
