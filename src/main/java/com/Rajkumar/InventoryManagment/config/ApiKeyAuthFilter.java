package com.Rajkumar.InventoryManagment.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * Lightweight write-protection: requests that mutate data (POST/PUT/PATCH/DELETE)
 * under /api/** must present a matching X-API-KEY header. Reads stay open.
 * Disabled by default (empty key) so the app still runs out of the box for the
 * evaluation walkthrough; set APP_API_KEY to turn it on.
 */
@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private static final Set<String> WRITE_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

    @Value("${app.api-key:}")
    private String configuredApiKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        boolean protectedRoute = request.getRequestURI().startsWith("/api/")
                && WRITE_METHODS.contains(request.getMethod());

        if (configuredApiKey != null && !configuredApiKey.isBlank() && protectedRoute) {
            String provided = request.getHeader("X-API-KEY");
            if (provided == null || !provided.equals(configuredApiKey)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write(
                        "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Missing or invalid X-API-KEY header\"}");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
