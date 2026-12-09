package employees;

import java.util.List;

public record Employee(Long id, String name, int yearOfBirth, List<String> skills) {

    public int getAgeAt(int year) {
        if (yearOfBirth > year) {
            throw new IllegalArgumentException("year must be greater then year of birth");
        }
        return year - yearOfBirth;
    }

    public Employee(Long id, String name, int yearOfBirth) {
        this(id, name, yearOfBirth, List.of());
    }
}
