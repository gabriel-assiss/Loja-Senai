package encomenda.projeto.dto;

import jakarta.validation.constraints.NotNull;

public record ItemEncomendaRequest(@NotNull Long idProduto) {}
