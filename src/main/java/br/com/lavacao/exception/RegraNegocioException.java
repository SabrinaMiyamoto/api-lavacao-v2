package br.com.lavacao.exception;

/** Lançada quando uma regra de negócio é violada, ex.: placa duplicada (HTTP 409). */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
