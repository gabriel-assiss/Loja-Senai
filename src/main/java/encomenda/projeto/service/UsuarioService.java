package encomenda.projeto.service;

import encomenda.projeto.dto.CadastroUsuarioRequest;
import encomenda.projeto.entity.Role;
import encomenda.projeto.entity.Usuario;
import encomenda.projeto.exception.RegraNegocioException;
import encomenda.projeto.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {
  private final UsuarioRepository r;
  private final PasswordEncoder e;

  public Usuario cadastrar(CadastroUsuarioRequest x) {
    if (r.findByEmail(x.email()).isPresent())
      throw new RegraNegocioException("E-mail já cadastrado");
    return r.save(new Usuario(null, x.nome(), x.email(), e.encode(x.senha()), Role.CLIENTE));
  }
}
