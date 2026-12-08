package br.com.genuinovictor.bolsistas.comum;

/** Violação de regra de negócio: vira HTTP 422. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
