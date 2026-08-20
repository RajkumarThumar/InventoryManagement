// Stretch goal: Authentication on write operations.
package com.Rajkumar.InventoryManagment.config;

import com.Rajkumar.InventoryManagment.exception.ApiError;
import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Set;

/**
 * Write-protection: requests that mutate data (POST/PUT/PATCH/DELETE) under
 * /api/** must present a matching X-API-KEY header. Reads (GET) stay open so
 * the product list, movement history, etc. can still be browsed freely.
 *
 * Runs before Spring MVC, so a rejected request never reaches a controller —
 * the same ApiError shape used by GlobalExceptionHandler is written directly
 * to the response here, for a consistent error contract across the API.
 */
@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private static final Set<String> WRITE_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

    private final ObjectMapper objectMapper;

    @Value("${app.api-key:}")
    private String configuredApiKey;

    public ApiKeyAuthFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        boolean protectedRoute = request.getRequestURI().startsWith("/api/")
                && WRITE_METHODS.contains(request.getMethod());

        if (configuredApiKey != null && !configuredApiKey.isBlank() && protectedRoute) {
            String provided = request.getHeader("X-API-KEY");
            if (provided == null || !provided.equals(configuredApiKey)) {
                writeUnauthorized(response, request.getRequestURI());
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletResponse response, String path) throws IOException {
        ApiError body = ApiError.builder()
                .timestamp(Instant.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .error(HttpStatus.UNAUTHORIZED.getReasonPhrase())
                .message("Missing or invalid X-API-KEY header")
                .path(path)
                .build();

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}