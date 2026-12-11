package encomenda.projeto.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record EncomendaRequest(
    @NotBlank String descricao, @NotEmpty List<@Valid ItemEncomendaRequest> itensEncomenda) {}
