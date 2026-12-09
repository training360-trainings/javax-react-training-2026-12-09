package employees;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

public class EmployeeMain {

    static void main() {
        // Mono - 0..1 - Optional
        // Flux - 0..n - Stream

        List<Long> ids = Flux.just(
                new Employee(1L, "John Doe", 1970),
                new Employee(2L, "Jack Doe", 1975),
                new Employee(3L, "Jane Doe", 1980)
        )
                .doOnNext(System.out::println)
                .filter(e -> e.name().startsWith("Ja"))
                .map(e -> e.id())
                .collectList()
                .block();

        System.out.println(ids);

        Flux.just(
                new Employee(1L, "John Doe", 1970),
                new Employee(2L, "Jack Doe", 1975),
                new Employee(3L, "Jane Doe", 1980)
        )
                .map(e -> e.getAgeAt(1960))
//                .onErrorReturn(-1)
                .onErrorResume(t -> Mono.just(t.getMessage().length()))
                .subscribe(System.out::println);

        Flux.just(
                new Employee(1L, "John Doe", 1970),
                new Employee(2L, "Jack Doe", 1975),
                new Employee(3L, "Jane Doe", 1980)
        ).flatMap(
                e -> Mono.just(e).map(e2 -> e2.getAgeAt(1975))
                        .doOnError(System.out::println)
                        .onErrorReturn(-1)
        )
                .subscribe(System.out::println);

        Flux.just(
                new Employee(1L, "John Doe", 1970, List.of("Java", "Python")),
                new Employee(2L, "Jack Doe", 1975, List.of("Java", "JavaScript")),
                new Employee(3L, "Jane Doe", 1980, List.of("Java", "Go", "Rust"))
        )
                .flatMapIterable(Employee::skills)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .filter(counts -> !counts.isEmpty())
                .map(counts -> {
                    long max = Collections.max(counts.values());
                    return counts.entrySet().stream()
                            .filter(entry -> entry.getValue() == max)
                            .map(Map.Entry::getKey)
                            .toList();
                })
                .subscribe(System.out::println);
    }
}
