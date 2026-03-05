package com.portfolio.gateway.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import com.fasterxml.jackson.databind.ObjectMapper;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// En WebFlux el manejo de errores es diferente a Spring MVC
// No usamos @RestControllerAdvice sino ErrorWebExceptionHandler
// @Order(-2) garantiza que este handler tiene prioridad sobre el default de Spring
@Slf4j
@Component
@Order(-2)
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    // ObjectMapper convierte objetos Java a JSON
    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules(); // Registra módulos para LocalDateTime

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        log.error("Global exception handler caught: {}", ex.getMessage());

        // Determinamos el status HTTP según el tipo de excepción
        HttpStatus status = determineStatus(ex);

        // Construimos el cuerpo del error
        Map<String, Object> errorBody = new HashMap<>();
        errorBody.put("timestamp", LocalDateTime.now().toString());
        errorBody.put("status", status.value());
        errorBody.put("error", status.getReasonPhrase());
        errorBody.put("message", ex.getMessage());
        errorBody.put("path", exchange.getRequest().getPath().value());

        // Escribimos la respuesta JSON
        return writeErrorResponse(exchange, status, errorBody);
    }

    // Determina el status HTTP según el tipo de excepción
    private HttpStatus determineStatus(Throwable ex) {
        String message = ex.getMessage() != null ? ex.getMessage().toLowerCase() : "";

        if (message.contains("not found")) {
            return HttpStatus.NOT_FOUND;
        } else if (message.contains("already exists") ||
                message.contains("duplicate")) {
            return HttpStatus.CONFLICT;
        } else if (message.contains("invalid") ||
                message.contains("unauthorized") ||
                message.contains("password")) {
            return HttpStatus.UNAUTHORIZED;
        } else if (message.contains("disabled")) {
            return HttpStatus.FORBIDDEN;
        } else {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    // Escribe la respuesta de error como JSON
    private Mono<Void> writeErrorResponse(ServerWebExchange exchange,
                                          HttpStatus status,
                                          Map<String, Object> errorBody) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders()
                .setContentType(MediaType.APPLICATION_JSON);

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(errorBody);
            DataBuffer buffer = exchange.getResponse()
                    .bufferFactory()
                    .wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception e) {
            log.error("Error writing error response: {}", e.getMessage());
            return exchange.getResponse().setComplete();
        }
    }
}