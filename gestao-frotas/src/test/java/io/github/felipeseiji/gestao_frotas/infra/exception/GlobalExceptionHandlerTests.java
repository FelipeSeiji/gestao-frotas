package io.github.felipeseiji.gestao_frotas.infra.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;

class GlobalExceptionHandlerTests {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void preservesNotFoundStatusAndBusinessMessage() throws Exception {
        var response = handler.handleException(new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Usuário não encontrado"), request());
        assertEquals(404, response.getStatusCode().value());
        var problem = assertInstanceOf(ProblemDetail.class, response.getBody());
        assertEquals("Usuário não encontrado", problem.getDetail());
        assertEquals("Recurso não encontrado", problem.getTitle());
    }

    @Test
    void hidesParserDetailsForInvalidJson() throws Exception {
        var exception = new HttpMessageNotReadableException(
                "internal parser detail and secret", new MockHttpInputMessage(new byte[0]));
        var response = handler.handleException(exception, request());
        assertEquals(400, response.getStatusCode().value());
        var problem = assertInstanceOf(ProblemDetail.class, response.getBody());
        assertFalse(problem.getDetail().contains("secret"));
        assertEquals("Requisição inválida", problem.getTitle());
    }

    @Test
    void preservesForbiddenInsteadOfReturningInternalError() {
        var response = handler.handleAccessDenied(new AccessDeniedException("internal details"));
        assertEquals(403, response.getStatusCode().value());
        assertEquals("Acesso negado", response.getBody().getTitle());
    }

    @Test
    void hidesUnexpectedExceptionDetails() {
        var response = handler.handleUnexpected(new IllegalStateException("database password"));
        assertEquals(500, response.getStatusCode().value());
        assertFalse(response.getBody().getDetail().contains("password"));
    }

    private ServletWebRequest request() {
        return new ServletWebRequest(new MockHttpServletRequest(), new MockHttpServletResponse());
    }
}
