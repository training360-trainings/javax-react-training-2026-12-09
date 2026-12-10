class: inverse, center, middle

# Reaktív programozás Spring keretrendszerrel

---

class: inverse, center, middle

# Reaktív Kiáltvány

---

## Reaktív Kiáltvány

- Változó igényeknek való megfelelés
  - Elvárás az ezredmásodperces válaszidő, 100%-os rendelkezésre állás, petabyte méretű adatok kezelése, cloud futtatókörnyezet
  - Alkalmazások hibatűrőbbek, öngyógyítóak, flexibilisebbek
  - Reactive Manifesto szerint ezeket az igényeket a reaktív rendszerek képesek kielégíteni, a következő tulajdonságokkal
- [The Reactive Manifesto](https://www.reactivemanifesto.org/)
  - Reszponzivitás (Responsive): az alkalmazásnak minden esetben gyors választ kell adnia
  - Ellenállóképesség (Resilient): az alkalmazásnak reszponzívaknak kell maradnia hiba esetén is
  - Elaszticitás (Elastic): reszponzivitás nagy terhelés esetén is
  - Üzenetvezéreltség (Message-driven): rendszerek elemei aszinkron, nem blokkoló módon, üzenetekkel kommunikálnak

---

## Mit nem várhatunk?

- Klasszikus CRUD alkalmazásoknál, normál terhelés mellett nem tapasztalunk teljesítményjavulást
- Nagy terhelés és/vagy hibák megjelenése esetén mutatkozik meg az előnye

---

class: inverse, center, middle

# Reaktív rendszerek akadályozó tényezői Javaban

---

## Akadályozó tényezők

- A reaktív rendszerek fejlesztésének számos akadályozó tényezője van Javaban

---

## Akadályozó tényezők: <br /> Szinkron IO

- CPU arra vár, hogy beérkezzen az adat (pl. fájlrendszer, teljes http request, adatbázis result set)
- A megoldás létezik Java 1.4 óta: Java NIO (New IO), másnéven Non-blocking IO
- Operációs rendszer lehetőségeit használja ki (Linux, Windows)
- Nem várja meg az olvasás eredményét, hanem egy callback, mely visszahívásra kerül, ha előállt az adat
- CPU-t szabadít fel
- `java.nio.Buffer`, pl. `ByteBuffer` - olyan pufferterület, mely konkrétan az operációs rendszerhez kötött,
  így pl. fájl olvasáskor nem kell az operációs rendszer memóriájából a JVM memóriájába átmásolni, így CPU-t takarít meg
- `java.nio.channels.Channel`, pl. `AsynchronousFileChannel` - `Buffer` írás és olvasás, tipikusan fájl és socket felé vagy felől

---

## AsynchronousFileChannel

```java
public abstract Future<Integer> read​(ByteBuffer dst,
                                     long position)

public abstract <A> void read​(ByteBuffer dst,
                              long position,
                              A attachment,
                              CompletionHandler<Integer,? super A> handler)
```

Az `Attachment` a context tárolására való, ez köthető az aktuális olvasáshoz,
ebben lehet információt átadni a `CompletionHandler` példánynak

---

## NIO státusza

- Különösen hatékony, ha pl. fájlt kell kiszolgálni http-n, hiszen nem kell a JVM memóriába beolvasni
- Nem használjuk, túl alacsony szintű
- Kevés eszköz támogatja
- Bizonyos eszközök támogatják, pl. a Netty (NIO client server framework, hálózati alkalmazások fejlesztésére)
  - Szakít a klasszikus szinkron Servlet API hagyományokkal

---

## Akadályozó tényezők: <br /> Szálkezelés

- IO-ra várás blokkolja a szálakat
- Skálázás
  - Futtatás több szálon
  - Horizontális skálázás
- Problémák
  - 1 MB stack/thread (1000 szál esetén?)
  - Context switch, hiszen nincs annyi magos processzorunk

---

## Akadályozó tényezők: <br /> Kollekciók

- Magas absztrakciós szinten gondolkozunk, tipikusan entitások kollekciói
- Kollekciók esetén be kell gyűjteni az összes elemet
- Az `Iterator` és a `Stream` már jó előrelépés, azonban a _pull_-központúak

---

## Akadályozó tényezők: <br /> Push túlterhelés

- Amennyiben a termelő a saját ütemében állítja elő az adatot,
  túlterhelheti a fogyasztót
- Ez hálózati protokolloknál ismert jelenség, megoldása a flow control, vagy push back
- Több mechanizmus is van (lásd [Wikipedia](<https://en.wikipedia.org/wiki/Flow_control_(data)>)

---

## Akadályozó tényezők: <br /> Keretrendszer támogatás

- Hiánya
- Pl. Spring, Hibernate

---

class: inverse, center, middle

# Reaktív programozás

---

## Reaktív programozás

- Programozási paradigma, implementációs technika
- A rendszer az adatelemek folyamára reagál
- Aszinkron, nem blokkoló végrehajtás
- Back pressure: reaktív nevezéktanban mechanizmus arra, hogy a termelő ne árassza el a fogyasztót
- Non-blocking back pressure: fogyasztó kéri a következő x elemet, amit fel tud dolgozni
- Nem kivétel alapú hibakezelés, nem akasztja meg az adatfolyamot, tipikusan egy callback
- Tipikus felhasználási területei
  - Külső rendszerek hívása
  - Jelentős mennyiségű üzenet párhuzamos feldolgozása
  - Táblázatkezelés: egy cellát módosítva változik több cella tartalma

---

## Funkcionális <br /> reaktív programozás

- Funkcionális stílusban kivitelezett reaktív programozás
- Alapja a mellékhatás és állapot nélküli függvények
- Deklaratív
- Sok boilerplate kód eliminálása
- Könnyebb karbantarthatóság, jobb kódminőség
- Defacto standard megoldások
- Callback-hell ellen
- Újrafelhasználható operátorok

---

## Kitekintés: felhasználói <br /> felület (mobil) fejlesztés

- Android környezetben az RxJava elterjedt
- Szálkezelés megvalósításának egyszerűsítésére
  - Szálkezelés: felhasználói interakció, hálózat, szenzorok (pl. GPS), stb.
- Callback hell ellenszere
- Legjobb gyakorlatok (pl. a felhasználó közbülső interakcióját nem kell figyelembe venni
  - karakterenkénti szűrés, keresés - Throttling)

---

## Reaktív megvalósítások <br /> Javaban

- Eclipse Vert.x
- Akka ($)
- RxJava
- Project Reactor

---

## Reaktív megoldások <br /> együttműködésére

- [Reactive Streams specifikáció](https://www.reactive-streams.org/)
- Observer design pattern
- `Observer` interfész Java 9 óta deprecated
- Non-blocking back pressure, rejtett, ha magas szintű API-kat használunk

---

## Java 9 Flow API

<img src="images/java-9-flow-api.png" width="600" alt="Java 9 Flow API UML class diagram" />

---

class: inverse, center, middle

# Project Reactor

---

## Project Reactor

- Reactive Streamsre épülő reactive library
- Spring közeli
- Teljes ecosystem, nem kell magunk implementálni:
  - Reactor Netty: interprocess communication, HTTP, TCP, UDP kliens/szerver, Netty-re építve
  - Reactor Kafka: Kafka integráció
  - Reactor RabbitMQ: RabbitMQ integráció

---

## pom.xml

```xml
<dependency>
  <groupId>io.projectreactor</groupId>
  <artifactId>reactor-core</artifactId>
  <version>${reactor.version}</version>
</dependency>
```

---

## Típusos adatfolyamok

- `Mono<T>`: nulla vagy egy elem
- `Flux<T>`: n elem
- Implementálják a `Publisher` interfészt

---

## Flux létrehozása és <br /> feliratkozás

```java
Flux.just(new Employee("John Doe", 1970),
      new Employee("Jack Doe", 1980),
      new Employee("Jane Doe", 1990))
    .subscribe(System.out::println);
```

---

## Block

```java
Employee employee = Mono.just(new Employee("John Doe", 1970))
    .block();

Employee employee = Flux.just(new Employee("John Doe", 1970),
    new Employee("Jack Doe", 1980),
    new Employee("Jane Doe", 1990))
  .blockFirst(); // .blockLast()

List<Employee> employees = Flux.just(new Employee("John Doe", 1970),
      new Employee("Jack Doe", 1980),
      new Employee("Jane Doe", 1990))
    .collectList().block();
```

---

## Operátorok

<img src="images/flux.svg" width="600" />

[API dokumentáció](https://projectreactor.io/docs/core/release/api/)

---

## Marble diagram

<img src="images/mapForFlux.svg" width="600" />

---

## Közbülső operátorok

```java
Flux.just(
      new Employee("John Doe", 1970),
      new Employee("Jack Doe", 1980),
      new Employee("Jane Doe", 1990))
    .filter(e -> e.yearOfBirth() <= 1980)
    .map(Employee::name)
    .map(String::toUpperCase)
    .sort()
    .skip(1)
    .subscribe(System.out::println);
```

---

## Ugyanez Java 8 <br /> Stream API-val

```java
List.of( new Employee("John Doe", 1970),
      new Employee("Jack Doe", 1980),
      new Employee("Jane Doe", 1990))
    .stream()
    .filter(e -> e.yearOfBirth() <= 1980)
    .map(Employee::name)
    .map(String::toUpperCase)
    .sorted()
    .skip(1)
    .forEach(System.out::println);
```

---

## Mono és Flux közötti <br /> konvertálás

```java
Mono<Employee> employee = Flux.just(new Employee("John Doe", 1970))
  .single();

Mono<Employee> empty = Flux.just()
  .singleOrEmpty();

Flux<Employee> employees = Mono.just(new Employee("John Doe", 1970))
    .flux();
```

---

class: inverse, center, middle

# Hibakezelés

---

## Hiba

```java
Mono.just(new Employee("John Doe", 1970))
                .map(e -> e.getAgeAt(1960))
                .subscribe(System.out::println);
```

.small-code-14[

```
[ERROR] (main) Operator called default onErrorDropped - reactor.core.Exceptions$ErrorCallbackNotImplemented:
  java.lang.IllegalArgumentException: Birth after year 1960
reactor.core.Exceptions$ErrorCallbackNotImplemented: java.lang.IllegalArgumentException: Birth after year 1960
Caused by: java.lang.IllegalArgumentException: Birth after year 1960
	at training.empapp.Employee.getAgeAt(Employee.java:17)
```

]

---

## Hibakezelés

- `onErrorReturn()`, ha a hiba esetén a visszatérési érték egy statikus érték

.small-code-12[

```java
Mono.just(new Employee("John Doe", 1970))
    .map(e -> e.getAgeAt(1960))
    .onErrorReturn(-1)
    .subscribe(System.out::println);
```

]

- `onErrorResume()`, ha a visszatérési értéket is számolni kell

.small-code-12[

```java
Mono.just(new Employee("John Doe", 1970))
    .map(e -> e.getAgeAt(1960))
    .doOnError(System.out::println)
    .onErrorResume(t -> Mono.just(-1))
    .subscribe(System.out::println);
```

]

- Mindkét esetben befejeződik az elemek feldolgozása
- További két változat a kivétel szelektálására
  - Első paraméter a kivétel típusa
  - Első paraméter egy `Predicate` a hibára

---

## Folytatódjon az elemek <br /> feldolgozása

```java
Flux.just(new Employee("John Doe", 1980),
        new Employee("Jack Doe", 1970))
    .flatMap(
            e -> Mono.just(e).map(e2 -> e2.getAgeAt(1970))
                    .doOnError(System.out::println)
                    .onErrorResume(t -> Mono.just(0))
        )
        .subscribe(System.out::println);
```

---

## Hiba létrehozása

````java
Flux.just(new Employee("John Doe", 1980))
        .handle((e, sink) -> sink.error(new IllegalStateException("Invalid state")))
        .subscribe(System.out::println);```
````

---

class: inverse, center, middle

# Tesztelés

---

## pom.xml

```xml
<dependency>
    <groupId>io.projectreactor</groupId>
    <artifactId>reactor-test</artifactId>
    <version>${reactor.version}</version>
</dependency>
```

---

## Tesztelése

```java
Flux<String> employees = Flux.just(
      new Employee("John Doe", 1970),
      new Employee("Jack Doe", 1980),
      new Employee("Jane Doe", 1990))
    .filter(e -> e.yearOfBirth() <= 1980)
    .map(Employee::name)
    .map(String::toUpperCase)
    .sort()
    .skip(1);

StepVerifier.create(employees)
        .expectNext("JOHN DOE")
        .verifyComplete();
```

- `expectNextCount()`

```java
StepVerifier.create(employees)
                .expectNextMatches(name -> name.toLowerCase().contains("john"))
                .verifyComplete();
```

---

## Elvárt hiba

```java
@Test
void expectError() {
    var ages = Flux.just(new Employee("John Doe", 1970))
            .map(e -> e.getAgeIn(1960));

    StepVerifier
            .create(ages)
            .expectError(IllegalArgumentException.class)
            .verify();
}
```

---

class: inverse, center, middle

# További fontos operátorok

---

## flatMap használata

```java
Flux.just(
                new Employee("John Doe", 1980, List.of("Java", "Flux", "Python")),
                new Employee("Jane Doe", 1990, List.of("Java", "Mono", "JavaScript")),
                new Employee("Jack Smith", 2000, List.of("Python"))
        )
        .flatMap(e -> Flux.fromIterable(e.getSkills()))
        .distinct()
        .sort()
        .subscribe(System.out::println);
```

---

## Összehasonlítás

- flatMap: párhuzamosan, sorrendet mellőzve
- flatMapSequential: párhuzamosan, sorrendet megtartva
- concatMap: egymás után, sorrendet megtartva

---

class: inverse, center, middle

# Publisherek típusai, backpressure

---

## Hot publisher

- Azonnal létrehozza az elemeket, anélkül hogy feliratkozna egy subscriber
- Elemeket _eager_ módon hozza létre
- Nem ismételhető
- Pl. egérmozgatás, HTTP kérések kiszolgálása

```java
var values = Mono.just(getInitialValue());

public static int getInitialValue() {
    System.out.println("getInitialValue");
    return 5;
}
```

- Metódus `subscribe()` nélkül is lefut
- Két `subscribe()` esetén a második nem kap elemet

---

## Cold publisher

- Csak akkor hozza létre az elemeket, ha feliratkozik egy vagy több subscriber
- Elemeket _lazy_ módon hozza létre
- Ismételhető
- Pl. HTTP kérések küldése
- Hot publisher cold típusúvá alakítható a `defer()` metódussal

```java
var values = Mono.defer(() -> Mono.just(getInitialValue()));
```

- Metódus csak `subscribe()` hívással fut le
- Két `subscribe()` esetén a második is megkapja az elemet
- Coldból hot alakítható: `share()`, `replay()`

---

class: inverse, center, middle

# Backpressure

---

## Backpressure

- Mechanizmus, mely akkor alkalmazandó, ha túl sok elem jön be a consumerhez a publishertől
- Technikák: throttling, windows, buffers, dropping

---

## Automatikus <br /> backpressure kezelés

```java
Flux.range(1, Integer.MAX_VALUE)
        .log()
        .concatMap(x -> Mono.delay(Duration.ofMillis(100)), 1) // simulate that processing takes time
        .blockLast();
```

- A `range()` publisher képes olyan ütemben adni az elemeket, ahogy a consumer kéri

---

## Nincs backpressure kezelés

```java
Flux.interval(Duration.ofMillis(1))
        .onBackpressureDrop()
        .log()
        .concatMap(x -> Mono.delay(Duration.ofMillis(100)))
        .blockLast();
```

```plain
onError(reactor.core.Exceptions$OverflowException: Could not emit tick 1 due to lack of requests
    (interval doesn't support small downstream requests that replenish slower than the ticks))
```

- Az `interval()` publisher **nem** képes olyan ütemben adni az elemeket, ahogy a consumer kéri

---

## Explicit backpressure kezelés

```java
Flux.interval(Duration.ofMillis(1))
        .onBackpressureDrop()
        .log()
        .concatMap(x -> Mono.delay(Duration.ofMillis(100)))
        .blockLast();
```

- Kihagy elemeket

---

class: inverse, center, middle

# Szálkezelés

---

## publishOn és subscribeOn <br /> operátorok

https://www.jtechlog.hu/2024/01/31/project-reactor-szalkezeles.html

---

## Blokkoló művelet meghívása

```java
Mono blockingWrapper = Mono.fromCallable(() -> {
    return /* make a remote synchronous call */
});
blockingWrapper = blockingWrapper.subscribeOn(Schedulers.boundedElastic());
```

https://projectreactor.io/docs/core/release/reference/#faq.wrap-blocking

---

class: inverse, center, middle

# Keretrendszerek integrálása

---

## pom.xml

```xml
<dependency>
  <groupId>io.reactivex.rxjava3</groupId>
  <artifactId>rxjava</artifactId>
  <version>${rxjava.version}</version>
</dependency>
```

---

## RxJava megvalósítás

```java
var employees = List.of(
        new Employee("John Doe", 1970),
        new Employee("Jack Doe", 1980),
        new Employee("Jane Doe", 1990)
        );

Flowable.fromIterable(employees)
    .filter(employee -> employee.getYearOfBirth() <= 1980)
    .map(Employee::getName)
    .sort()
    .skip(1);
```

---

## Keretrendszerek <br /> integrálása

```java
var employees = List.of(
        new Employee("John Doe", 1970),
        new Employee("Jack Doe", 1980),
        new Employee("Jane Doe", 1990)
        );

Flux.from(Flowable.fromIterable(employees)
        .filter(employee -> employee.getYearOfBirth() <= 1980)
        .map(Employee::getName))
        .sort()
    	.skip(1);
```

---

class: inverse, center, middle

# Adatbáziskezelés R2DBC használatával

---

## Klasszikus RDBMS réteg

- JDBC
- Szinkron, blokkoló

---

## Reactive RDBMS

- R2DBC nyílt specifikáció
- Project Reactor és RxJava támogatás
- Implementációk: H2, MySQL/MariaDB, PostgreSQL, Oracle, Microsoft SQL Server
- Klasszikus funkciók: tranzakciókezelés, batch, LOB, unchecked és típusos kivételek
- Tudja használni pl. a Spring Data R2DBC vagy JOOQ
- Direktben nem érdemes használni

---

## Postgresql indítása

.small-code-12[

```shell
docker run -d -e POSTGRES_DB=employees -e POSTGRES_USER=employees -e POSTGRES_PASSWORD=employees -p 5432:5432 --name employees-postgres postgres
```

]

---

class: inverse, center, middle

# Webes fejlesztés

---

## Klasszikus Servlet API

<img src="images/ThreadPool.png" width="600" />

---

## Spring WebFlux

- Spring MVC alternatíva
- Spring MVC tapasztalataira építve
- Hasonló megközelítés, egymás mellett élő, független implementációk
- Reactive HTTP API-ra építve (Servlet API helyett)
- Default web konténer: Netty
- Router functions
- WebClient: non-blocking, reactive HTTP kliens
- Jól használható Websocket és SSE esetén

---

## Spring WebFlux

<img src="images/Non-blocking-request-processing.png" alt="Non-blocking request processing" width="900" />


---

class: inverse, center, middle

# Webes fejlesztés - lekérdezés

---

## Új Spring Boot projekt

- Lombok
- PostgreSQL Driver
- Spring Data R2DBCP
- Spring Reactive Web
- DevTools

## application.properties

```conf
spring.r2dbc.url=r2dbc:postgresql://localhost:5432/employees
spring.r2dbc.username=employees
spring.r2dbc.password=employees

logging.level.org.springframework.r2dbc=DEBUG
```

---

## Immutable entitás

```java
public record Employee(@Id Long id, String name) {

}
```

## Repository réteg

```java
public interface EmployeeRepository extends R2dbcRepository<Employee, Long> {

}

```

---

## Immutable DTO

```java
public record EmployeeDto(Long id, String name) {

}
```

---

## Service réteg

```java
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public Flux<EmployeeDto> listEmployees() {
        return employeeRepository
                .findAllDto();
    }
}
```


## Controller

```java
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public Flux<EmployeeDto> listEmployees() {
        return employeeService.listEmployees();
    }
}
```

---

class: inverse, center, middle

# Webes fejlesztés - módosítás

---

class: inverse, center, middle

# Webes fejlesztés - további 3 művelet

- findById
- update
- delete

---

class: inverse, center, middle

# Tranzakciókezelés

---

## Tranzakciókezelés

- Támogatott a `@Transactional` annotáció Spring Framework 5.2 M2 óta

```java
@Transactional
public Mono<EmployeeResource> createEmployee(Mono<EmployeeResource> command) {
    return command
            .map(employeeMapper::toEmployee)
            .flatMap(employeeRepository::save)
            .doOnNext(e -> log.info("Created employee: {}", e))
            .map(employeeMapper::toEmployeeResource)
            .handle((e, sink) -> sink.error(new IllegalStateException("Rollback")));
}
```

---

class: inverse, center, middle

# Validáció

---

## Validáció

- Jakarta Validation, `org.springframework.boot:spring-boot-starter-validation` függőség
- `@Valid` annotáció

---

## Problem Details

```java
@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ValidationExceptionHandler {

    @ExceptionHandler
    public Mono<ProblemDetail> handle(WebExchangeBindException exception) {
        return Mono.just(exception)
                .map(e -> {
                   var problemDetail = ProblemDetail.forStatusAndDetail(
                           HttpStatus.BAD_REQUEST, "Validation error"
                   );
                   problemDetail.setTitle("Validation");
                   problemDetail.setProperty("violation", exception
                           .getBindingResult()
                           .getFieldErrors()
                           .stream()
                           .map(fe -> new Violation(fe.getField(), fe.getDefaultMessage()))
                           .toList()
                   );
                   return problemDetail;
                });
    }

}
```

---

class: inverse, center, middle

# Üzleti hiba kezelése

---

## Repository

```java
Mono<Boolean> existsByName(String name);
```

---

## Üzleti réteg

```java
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
```

---

## Hibakezelés

```java
@ExceptionHandler
public Mono<ProblemDetail> handle(EmployeeAlreadyExistsException exception) {
    return Mono.just(exception)
            .map(e -> {
                var problemDetail = ProblemDetail.forStatusAndDetail(
                        HttpStatus.BAD_REQUEST, e.getMessage()
                );
                problemDetail.setTitle("Already exists");
                return problemDetail;
            });
}
```

---

class: inverse, center, middle

# AOP

---

## AOP

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

`@EnableAspectJAutoProxy` annotáció

---

## Aspect

```java
@Component
@Aspect
@Slf4j
public class LogAspect {

    @Around("execution(* employees.EmployeesService.*(..))")
    public Object logMethodCall(ProceedingJoinPoint joinpoint) throws Throwable {
            var start = System.currentTimeMillis();
            var result = joinpoint.proceed();
            log.info("Method: {}, time: {}", joinpoint.getSignature().getName(),
                    System.currentTimeMillis() - start);
            return result;
    }

}
```

---

## Visszatérési érték használata

```java
@Around("execution(* employees.EmployeesService.*(..))")
public Object upperEmployeesName(ProceedingJoinPoint joinpoint) throws Throwable {
    return ((Flux<EmployeeResource>) joinpoint.proceed())
            .doOnNext(e -> e.setName(e.getName().toUpperCase()));
}
```


---

class: inverse, center, middle

# WebFilter

---

## WebFilter

```java
@Component
@Slf4j
public class LogWebFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        var now = System.currentTimeMillis();

        var result = chain.filter(exchange);

        log.info("Request: {}, time: {}", exchange.getRequest().getPath(),
                System.currentTimeMillis() - now);
        return result;
    }
}
```

---

class: inverse, center, middle

# RouterFunction

---

## RouterFunction - lekérdezés

.small-code-14[

```java
@Configuration
@AllArgsConstructor
public class EmployeeHandler {

    private EmployeeService employeeService;

    @Bean
    public RouterFunction<ServerResponse> route() {
        return RouterFunctions
                .route(RequestPredicates.GET("/api/employees"), this::employees)
                .andRoute(RequestPredicates.GET("/api/employees/{id}"), this::findEmployeeById);
    }

    public Mono<ServerResponse> employees(ServerRequest request) {
        return ServerResponse
                .ok()
                .body(employeeService.listEmployees(), EmployeeResource.class);
    }

    public Mono<ServerResponse> findEmployeeById(ServerRequest request) {
        return ServerResponse.ok()
                .body(employeeService.findEmployeeById(Long.parseLong(request.pathVariable("id"))), EmployeeResource.class)
                .switchIfEmpty(ServerResponse.notFound().build());
    }

}
```

]

---

## RouterFunction - létrehozás

```java
@Bean
public RouterFunction<ServerResponse> route() {
    return RouterFunctions
            .route(RequestPredicates.GET("/api/employees"), this::employees)
            .andRoute(RequestPredicates.GET("/api/employees/{id}"), this::findEmployeeById)
            .andRoute(RequestPredicates.POST("/api/employees"), this::createEmployee)
            .andRoute(RequestPredicates.PUT("/api/employees/{id}"), this::updateEmployee)
            .andRoute(RequestPredicates.DELETE("/api/employees/{id}"), this::deleteEmployee);
}

public Mono<ServerResponse> createEmployee(ServerRequest request) {
    return employeeService.createEmployee(request.bodyToMono(EmployeeResource.class))
            .flatMap(employee ->
                ServerResponse
                    .created(URI.create(String.format("/api/employees/%d", employee.getId())))
                    .bodyValue(employee));
}
```

- Mivel `Mono` megy tovább, át kell írni a service réteget

---

## RouterFunction - <br /> módosítás, törlés

```java
public Mono<ServerResponse> updateEmployee(ServerRequest request) {
    return ServerResponse.ok()
            .body(employeeService.updateEmployee(
                Long.parseLong(request.pathVariable("id")),
                request.bodyToMono(EmployeeResource.class)),
                EmployeeResource.class);
}

public Mono<ServerResponse> deleteEmployee(ServerRequest request) {
    return employeeService
            .deleteEmployee(Long.parseLong(request.pathVariable("id")))
            .flatMap(v -> ServerResponse.noContent().build())
            .switchIfEmpty(ServerResponse.notFound().build());
}
```

]

---

## Validáció

```java
private Validator validator;

public Mono<ServerResponse> createEmployee(ServerRequest request) {
    return employeeService.createEmployee(
            request
                .bodyToMono(EmployeeResource.class)
                .doOnNext(this::validate))
        .flatMap(employee -> ServerResponse
            .created(URI.create(String.format("/api/employees/%d", employee.getId())))
            .bodyValue(employee));
}
```

---

class: inverse, center, middle

# Spring Security

---

## Spring Security

- Függőség
- `SecurityConfiguration`
- `User`
- `UserRepository`
- `UserService`


---

class: inverse, center, middle

# Webes fejlesztés - Template engine

---

## Thymeleaf

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

---

## Controller

.small-code-12[

```java
@Controller
@Slf4j
@AllArgsConstructor
public class EmployeeWebController {

    private EmployeeService employeeService;

    @GetMapping("/")
    public Mono<Rendering> listEmployees() {
        return Mono.just(
                Rendering.view("index")
                        .modelAttribute("employees", employeeService.listEmployees())
                        .modelAttribute("command", Mono.just(new EmployeeResource()))
                        .build()
        );
    }

    @PostMapping("/")
    public Mono<Rendering> createUserPost(Mono<EmployeeResource> command) {
        // Nincs Flash attribute: https://github.com/spring-projects/spring-framework/issues/20575
        return employeeService
                .createEmployee(command).map(user -> Rendering.redirectTo("/").build());
    }

}
```

]

---

class: inverse, center, middle

# SSE

---

## SSE

```java
@RestController
@RequestMapping("/api/counter")
public class CounterController {

    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> numbers() {

        return Flux.range(0, 10)
                .delayElements(Duration.ofSeconds(2))
                .map(this::event);
    }

    public ServerSentEvent<String> event(int i) {
        return  ServerSentEvent.<String> builder()
                .id(String.valueOf(i))
                .event("periodic-event")
                .data("SSE - " + LocalTime.now().toString())
                .build();
    }
}
```

---

## Séma inicializálás

- Flyway, blokkoló stack, JDBC

---

## CQRS - névkonvenció alapján

```java
Flux<EmployeeDto> findAllBy();

Mono<EmployeeDto> findResourceById(long id);
```

---

## CQRS - @Query annotációval

```java
@Query("select id, name from employee")
Flux<EmployeeDto> findAllBy();

@Query("select id, name from employee where id = :id")
Mono<EmployeeDto> findResourceById(@Param("id") long id);
```

---

class: inverse, center, middle

# MongoDB

---

## MongoDB elindítása

```shell
docker run -d -p27017:27017 --name employees-mongo mongo
```

---

## Alkalmazás előkészítése

`application.properties` fájlban:

```properties
spring.data.mongodb.database = employees
```

`pom.xml` függőség

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-data-mongodb-reactive</artifactId>
</dependency>
```

---

## Document

```java
@Document(collection = "employees")
@Data
@NoArgsConstructor
public class Employee {

    @Id
    private String id;

    private String name;

    public Employee(String name) {
        this.name = name;
    }

}
```

- Mivel az azonosító String, sok helyen át kell írni az attribútumokat, paramétereket

---

## Dao réteg - MongoDB

```java
public interface EmployeeRepository extends ReactiveMongoRepository<Employee, String> {

}
```

---

## Konzol

```shell
docker exec -it employees-mongo mongosh employees
```

```javascript
db.employees.find();

db.employees.insertOne({ name: "John Doe" });

db.employees.findOne({ _id: ObjectId("60780cf974bc5648cf220a96") });

db.employees.deleteOne({ _id: ObjectId("60780cf974bc5648cf220a96") });
```

---

class: inverse, center, middle

# Cache

---

## Cache

- Cache abstraction Spring Framework 6.1 óta működik, és nem a `Mono` és `Flux` példányokat cache-eli
- `cache()`, invalidálás miatt problémás

---

## Redis

- Van reaktív driver

```shell
docker run --name employees-redis -p 6379:6379 -d redis
```

---

## Függőség

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-data-redis-reactive</artifactId>
</dependency>
```

- Repo legyen `R2dbcRepository`

---

## Configuration

.small-code-14[

```java
@Configuration(proxyBeanMethods = false)
public class CacheConfig {

    @Bean
    public ReactiveRedisTemplate<Long, EmployeeDto> reactiveRedisTemplate(ReactiveRedisConnectionFactory connectionFactory) {
        JsonMapper objectMapper = JsonMapper.builder().build();
        RedisSerializer<EmployeeDto> redisSerializer = new JacksonJsonRedisSerializer<>(objectMapper, EmployeeDto.class);
        RedisSerializationContext<Long, EmployeeDto> context = RedisSerializationContext
                .<Long, EmployeeDto>newSerializationContext(RedisSerializer.string())
                .key(new GenericToStringSerializer<>(Long.class))
                .hashKey(new JacksonJsonRedisSerializer<>(Long.class))
                .value(redisSerializer)
                .hashValue(redisSerializer)
                .build();
        return new ReactiveRedisTemplate<>(connectionFactory, context);
    }
}
```

]

---

## Service

.small-code-14[

```java
public Mono<EmployeeResource> findEmployeeById(long id) {
    return reactiveRedisTemplate.opsForValue().get(id)
            .log()
            .switchIfEmpty(employeeRepository
                    .findResourceById(id)
                    .flatMap(resource -> reactiveRedisTemplate.opsForValue().set(id, resource).thenReturn(resource)))
            .log()
            ;
}

public Mono<EmployeeResource> updateEmployee(long id, Mono<EmployeeResource> command) {
    return command
            .zipWith(employeeRepository.findById(id))
            .doOnNext(t -> t.getT2().setName(t.getT1().getName()))
            .map(t -> t.getT2())
            .flatMap(e -> employeeRepository.save(e))
            .map(employeeMapper::toEmployeeResource)
            .flatMap(resource -> reactiveRedisTemplate.opsForValue().set(id, resource).thenReturn(resource))
            ;
}
```

]

---

class: inverse, center, middle

# Reactive WebClient

---

## Reactive WebClient helye

- Szinkron blokkoló HTTP protokoll
- Reactive WebClient
- `org.springframework.boot:spring-boot-starter-webflux` függőség

---

## Reactive WebClient

```java
private WebClient.Builder webClientBuilder;

private void printResponse() {
    var webClient = webClientBuilder.baseUrl("http://localhost:8080").build();
    var response = webClient.get().uri("/api/employees").retrieve().bodyToMono(String.class).block();
    log.info("Response: {}", response);
}
```

```java
private WebClient.Builder webClientBuilder;

private Flux<EmployeesResource> listEmployees() {
    var webClient = webClientBuilder.baseUrl("http://localhost:8080").build();
    return webClient.get().uri("/api/employees").retrieve().bodyToFlux(EmployeeResource.class);
}
```

---

class: inverse, center, middle

# HTTP interface

---

## Interfész

```java
@HttpExchange("/api/employees")
public interface EmployeesService {

    @GetExchange
    Flux<EmployeeResource> listEmployees();
}
```

---

## Implementáció

```java
@ImportHttpServices(group = "employees", types = EmployeeClient.class, clientType = HttpServiceGroup.ClientType.WEB_CLIENT)
```

`application.properties`

```
spring.http.serviceclient.employees.base-url=http://localhost:8080
```

---

## Meghívása

```java
employeeClient
                .listEmployees()
                .doOnNext(e -> log.info("Name: {}", e.name()))
                .blockLast();

```

---

## Több végpont meghívása

```java
Flux.just(1, 2, 3)
        .flatMap(i -> employeeService.findEmployeeById(i))
        .doOnNext(e -> log.info("Employee: {}", e))
        .blockLast();
```

Service oldalon:

```java
.delayElement(Duration.ofMillis(new Random().nextInt(3000)))
```

- A visszatérés sorrendjében kerülnek feldolgozásra az elemek,
  nem a hívás sorrendjében

---

class: inverse, center, middle

# Messaging

---

## Messaging helyzete

- [reactor-rabbitmq](https://github.com/spring-attic/reactor-rabbitmq) - The Reactor-RabbitMQ open-source project is no longer being maintained. Open-source support for this project ended on 2023-06-30.
- [reactor-kafka](https://github.com/spring-attic/reactor-kafka) - The Reactor Kafka open-source project is no longer being maintained. Open-source support for this project ended on 2026-06-30
- [spring-cloud-stream-binder-kafka-reactive](https://spring.io/blog/2025/05/20/reactor-kafka-discontinued)

---

class: inverse, center, middle

# RSocket

---

## RSocket

- Reactive Streams semantics between client-server, and server-server communication
- Binary protocol for use on byte stream transports such as TCP, WebSockets (reactor-netty), akka, Aeron (UDP)
- Különböző kommunikációs modellek [Introduction to RSocket](https://www.baeldung.com/rsocket)
  - Request/Response
  - Fire-and-Forget
  - Request/Stream (egy kérés, több válasz)
  - Channel (kétirányú adatfolyam)
- Java, Kotlin, JavaScript, Go, .NET, C++
- Natív Spring támogatás
- Spring server: [Getting Started With RSocket: Spring Boot Server](https://spring.io/blog/2020/03/02/getting-started-with-rsocket-spring-boot-server)
- Spring client: [Getting Started With RSocket: Spring Boot Client](https://spring.io/blog/2020/03/09/getting-started-with-rsocket-spring-boot-client)

---

## Ajánlott irodalom

- Craig Walls: Spring in Action (5. edition)
- Josh Long: Reactive Spring
- [GOTO 2019 • Reactive Spring • Josh Long](https://www.youtube.com/watch?v=1F10gr2pbvQ)
