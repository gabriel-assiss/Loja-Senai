package encomenda.projeto.dto;

import encomenda.projeto.entity.StatusProduto;

public record ProdutoResponse(
    Long id, String nome, StatusProduto statusProduto, Long idCategoria, String nomeCategoria) {}
