package encomenda.projeto.exception;

public class ConflitoNegocioException extends RuntimeException {
  public ConflitoNegocioException(String mensagem) {
    super(mensagem);
  }
}
