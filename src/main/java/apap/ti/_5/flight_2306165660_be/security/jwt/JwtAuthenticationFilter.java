package apap.ti._5.flight_2306165660_be.security.jwt;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtClaimService jwtClaimService;
    private final JwtToAuthPrincipalConverter converter;

    /**
     * Filter the incoming request and check if the Authorization header is present.
     * If the header is present, decode the JWT token and set the authentication to the SecurityContextHolder.
     * If the header is not present, do nothing.
     * If the decoding of the JWT token fails, clear the SecurityContextHolder and do nothing.
     * After setting the authentication to the SecurityHolder, continue the filter chain.
     * @param request the incoming request
     * @param response the response to the incoming request
     * @param filterChain the filter chain to continue
     * @throws ServletException if the filter chain throws an exception
     * @throws IOException if the filter chain throws an exception
     */
    @SuppressWarnings("null")
    @Override
    public void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            Jwt jwt = jwtClaimService.decode(token);
            AuthPrincipal principal = converter.convert(jwt);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            principal,
                            null,
                            AuthorityUtils.createAuthorityList("ROLE_" + principal.getRole())
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
