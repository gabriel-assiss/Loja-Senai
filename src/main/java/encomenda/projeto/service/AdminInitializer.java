package encomenda.projeto.service;

import encomenda.projeto.entity.Role;
import encomenda.projeto.entity.Usuario;
import encomenda.projeto.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** Cria a conta inicial de vendedor quando as credenciais são configuradas no ambiente. */
@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

  private final Environment environment;
  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;

  @Override
  public void run(ApplicationArguments args) {
    String email = environment.getProperty("ADMIN_EMAIL");
    String senha = environment.getProperty("ADMIN_PASSWORD");

    if (!StringUtils.hasText(email) && !StringUtils.hasText(senha)) {
      return;
    }
    if (!StringUtils.hasText(email) || !StringUtils.hasText(senha)) {
      throw new IllegalStateException(
          "Configure APP_ADMIN_EMAIL e APP_ADMIN_PASSWORD juntos para criar a conta inicial.");
    }

    if (usuarioRepository.findByEmail(email).isPresent()) {
      return;
    }

    usuarioRepository.save(
        new Usuario(null, "Administrador", email, passwordEncoder.encode(senha), Role.VENDEDOR));
  }
}
