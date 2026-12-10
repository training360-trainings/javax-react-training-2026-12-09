package employees;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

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
}
