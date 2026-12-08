package br.com.lavacao.exception;

/** Lançada quando um registro não existe (HTTP 404). */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso, Integer id) {
        super(recurso + " com id " + id + " não encontrado(a)");
    }
}
