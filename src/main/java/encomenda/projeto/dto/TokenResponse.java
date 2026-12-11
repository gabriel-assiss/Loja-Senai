package encomenda.projeto.dto;

public record TokenResponse(String token, String tipo, Long idUsuario, String nome, String role) {}
