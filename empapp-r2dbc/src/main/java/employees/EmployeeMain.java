package employees;

import io.r2dbc.spi.ConnectionFactories;

public class EmployeeMain {

    static void main() {
        var connectionFactory = ConnectionFactories.get("r2dbc:postgresql://employees:employees@localhost:5432/employees");

        var dao = new EmployeeDao(connectionFactory);

        dao
                .createTable()
                .then(dao.save(new Employee(null, "John Doe")))
                .doOnNext(System.out::println)
                .thenMany(dao.list())
                .doOnNext(System.out::println)
                .blockLast();
        // subscribe nem jó, mert daemon háttérszálon van a hálózatkezelés,
        // és a subscribe nem várja be, előbb kilép az alkalmazás
    }
}
