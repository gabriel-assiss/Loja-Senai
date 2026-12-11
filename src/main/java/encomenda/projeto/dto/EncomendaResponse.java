package encomenda.projeto.dto;

import encomenda.projeto.entity.StatusEncomenda;
import java.time.LocalDateTime;
import java.util.List;

public record EncomendaResponse(
    Long id,
    Long idCliente,
    String descricao,
    StatusEncomenda statusEncomenda,
    LocalDateTime dataEncomenda,
    LocalDateTime dataEntrega,
    List<ItemEncomendaResponse> itensEncomenda) {}
