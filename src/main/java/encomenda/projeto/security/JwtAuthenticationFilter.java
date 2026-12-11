package encomenda.projeto.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  private final JwtService jwt;
  private final UserDetailsService users;

  protected void doFilterInternal(HttpServletRequest q, HttpServletResponse s, FilterChain c)
      throws ServletException, IOException {
    String h = q.getHeader("Authorization");
    if (h != null && h.startsWith("Bearer "))
      try {
        var u = users.loadUserByUsername(jwt.extrairEmail(h.substring(7)));
        if (jwt.valido(h.substring(7), u))
          SecurityContextHolder.getContext()
              .setAuthentication(
                  new UsernamePasswordAuthenticationToken(u, null, u.getAuthorities()));
      } catch (RuntimeException ignored) {
      }
    c.doFilter(q, s);
  }
}
