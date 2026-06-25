package security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final AuthenticationEntryPoint AUTHENTICATION_ENTRY_POINT =
            new JsonAuthenticationEntryPoint();

    private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
                String username = parseUsername(token);

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Logic set Authentication vào SecurityContext (đã rút gọn)
                }
            } catch (JwtException ex) {
                SecurityContextHolder.clearContext();
                AUTHENTICATION_ENTRY_POINT.commence(
                        request,
                        response,
                        new BadCredentialsException("Invalid or tampered JWT token", ex)
                );
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private String parseUsername(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Central handler for all authentication failures originating from this filter.
     * Mirrors the role of a globally configured {@link AuthenticationEntryPoint} in
     * {@code SecurityFilterChain}, keeping response format in one place.
     */
    private static final class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

        @Override
        public void commence(
                HttpServletRequest request,
                HttpServletResponse response,
                AuthenticationException authException
        ) throws IOException {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());

            String message = authException.getMessage() != null
                    ? authException.getMessage()
                    : "Authentication failed";

            String body = String.format(
                    "{\"error\":\"Unauthorized\",\"message\":\"%s\"}",
                    escapeJson(message)
            );
            response.getWriter().write(body);
        }

        private static String escapeJson(String value) {
            return value
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
        }
    }
}
