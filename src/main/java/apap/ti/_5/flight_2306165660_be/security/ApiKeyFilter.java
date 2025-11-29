package apap.ti._5.flight_2306165660_be.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    @Value("${flight-be.app.api-key}")
    private String apiKey;

    private final List<String> protectedPaths = List.of(
            "/api/bill/create",
            "/api/bill/update/*"
    );

    /**
     * Filters the incoming request based on the path.
     * If the path is in the list of protected paths, the filter will check if the request has a valid API key.
     * If the API key is invalid, the filter will return a 401 Unauthorized status and write "Invalid API Key" to the response.
     * If the path is not in the list of protected paths, the filter will pass the request to the next filter in the chain.
     *
     * @param request the incoming request
     * @param response the response to be returned
     * @param filterChain the filter chain to be passed to
     * @throws ServletException if the filter chain throws an exception
     * @throws IOException if the filter chain throws an exception
     */
    @SuppressWarnings("null")
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        boolean needApiKey = protectedPaths.stream()
                .anyMatch(path::startsWith);

        if (needApiKey) {
            String requestApiKey = request.getHeader("API-KEY");

            if (requestApiKey == null || !requestApiKey.equals(apiKey)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid API Key");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
