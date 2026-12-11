package encomenda.projeto.controller;

import encomenda.projeto.dto.CadastroUsuarioRequest;
import encomenda.projeto.dto.LoginRequest;
import encomenda.projeto.dto.TokenResponse;
import encomenda.projeto.entity.Usuario;
import encomenda.projeto.repository.UsuarioRepository;
import encomenda.projeto.security.JwtService;
import encomenda.projeto.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

  private final UsuarioService usuarioService;
  private final UsuarioRepository usuarioRepository;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;

  @PostMapping("/cadastro")
  public TokenResponse cadastro(@Valid @RequestBody CadastroUsuarioRequest request) {
    return criarRespostaToken(usuarioService.cadastrar(request));
  }

  @PostMapping("/login")
  public TokenResponse login(@Valid @RequestBody LoginRequest request) {
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.email(), request.senha()));
    Usuario usuario = usuarioRepository.findByEmail(request.email()).orElseThrow();
    return criarRespostaToken(usuario);
  }

  private TokenResponse criarRespostaToken(Usuario usuario) {
    return new TokenResponse(
        jwtService.gerar(usuario),
        "Bearer",
        usuario.getId(),
        usuario.getNome(),
        usuario.getRole().name());
  }
}
