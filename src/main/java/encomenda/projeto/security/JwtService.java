package encomenda.projeto.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

  private final SecretKey chave;
  private final long expiracaoMs;

  public JwtService(
      @Value("${app.jwt.secret}") String segredo,
      @Value("${app.jwt.expiration-ms}") long expiracaoMs) {
    this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
    this.expiracaoMs = expiracaoMs;
  }

  public String gerar(UserDetails usuario) {
    Date agora = new Date();
    return Jwts.builder()
        .subject(usuario.getUsername())
        .issuedAt(agora)
        .expiration(new Date(agora.getTime() + expiracaoMs))
        .signWith(chave)
        .compact();
  }

  public String extrairEmail(String token) {
    return Jwts.parser()
        .verifyWith(chave)
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .getSubject();
  }

  public boolean valido(String token, UserDetails usuario) {
    try {
      return extrairEmail(token).equals(usuario.getUsername());
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }
}
