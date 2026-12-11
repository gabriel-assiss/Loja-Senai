package encomenda.projeto.dto;

import encomenda.projeto.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CadastroUsuarioRequest(
    @NotBlank String nome, @Email @NotBlank String email, @NotBlank String senha, Role role) {}
