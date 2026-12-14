package io.github.felipeseiji.gestao_frotas.infra.exception;

import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        List<Map<String, String>> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of("field", error.getField(), "message",
                        error.getDefaultMessage() == null ? "Valor inválido" : error.getDefaultMessage()))
                .toList();
        ProblemDetail problem = problem(status, "Verifique os campos informados");
        problem.setProperty("errors", errors);
        return handleExceptionInternal(exception, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail response;
        if (body instanceof ProblemDetail existing && existing.getProperties() != null
                && existing.getProperties().containsKey("errors")) {
            response = existing;
        } else {
            String detail = defaultMessage(status.value());
            if (exception instanceof ResponseStatusException responseStatus
                    && status.is4xxClientError() && responseStatus.getReason() != null) {
                detail = responseStatus.getReason();
            }
            response = problem(status, detail);
        }
        return super.handleExceptionInternal(exception, response, headers, status, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(problem(HttpStatus.CONFLICT, "A operação conflita com os dados cadastrados"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(problem(HttpStatus.FORBIDDEN, "Você não tem permissão para realizar esta operação"));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthentication(AuthenticationException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(problem(HttpStatus.UNAUTHORIZED, "É necessário autenticar-se para acessar este recurso"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception exception) {
        logger.error("Falha inesperada ao processar requisição: " + exception.getClass().getName());
        return ResponseEntity.internalServerError()
                .body(problem(HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro interno. Tente novamente mais tarde"));
    }

    private ProblemDetail problem(HttpStatusCode status, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(switch (status.value()) {
            case 400 -> "Requisição inválida";
            case 401 -> "Autenticação necessária";
            case 403 -> "Acesso negado";
            case 404 -> "Recurso não encontrado";
            case 405 -> "Método não permitido";
            case 406 -> "Formato de resposta não disponível";
            case 409 -> "Conflito de dados";
            case 415 -> "Formato de conteúdo não suportado";
            case 429 -> "Limite de requisições excedido";
            default -> status.is5xxServerError() ? "Erro interno" : "Erro na requisição";
        });
        return problem;
    }

    private String defaultMessage(int status) {
        return switch (status) {
            case 400 -> "Verifique o formato e os parâmetros da requisição";
            case 401 -> "É necessário autenticar-se para acessar este recurso";
            case 403 -> "Você não tem permissão para realizar esta operação";
            case 404 -> "O recurso solicitado não foi encontrado";
            case 405 -> "O método HTTP não é permitido para este recurso";
            case 406 -> "O formato de resposta solicitado não está disponível";
            case 409 -> "A operação conflita com os dados cadastrados";
            case 415 -> "O formato de conteúdo enviado não é suportado";
            case 429 -> "Muitas requisições. Tente novamente mais tarde";
            default -> status >= 500 ? "Ocorreu um erro interno. Tente novamente mais tarde"
                    : "Não foi possível processar a requisição";
        };
    }
}
