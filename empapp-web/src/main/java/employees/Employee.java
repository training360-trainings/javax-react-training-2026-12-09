package employees;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table(name = "employees")
public record Employee(@Id Long id, String name) {

    public static Employee createEmployee(String name) {
        return new Employee(null, name);
    }
}
