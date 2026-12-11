package encomenda.projeto.dto;

import encomenda.projeto.entity.StatusProduto;
import jakarta.validation.constraints.*;

public record ProdutoRequest(
    @NotBlank String nome, @NotNull StatusProduto statusProduto, @NotNull Long idCategoria) {}
