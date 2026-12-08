package br.com.genuinovictor.bolsistas.folha;

import br.com.genuinovictor.bolsistas.comum.Cpf;

import java.math.BigDecimal;
import java.util.List;

public final class FolhaDtos {

    private FolhaDtos() {
    }

    public record LinhaFolha(Long bolsistaId, String nome, String cpf, String lotacao, String programa,
                             int diasPagos, BigDecimal valor) {

        static LinhaFolha de(Pagamento p) {
            var b = p.getBolsista();
            return new LinhaFolha(b.getId(), b.getNome(), Cpf.mascarar(b.getCpf()), b.getLotacao(), b.getPrograma(),
                    p.getDiasPagos(), p.getValor());
        }
    }

    public record TotalLotacao(String lotacao, long bolsistas, BigDecimal total) {
    }

    public record FolhaResponse(String competencia, int quantidade, BigDecimal total, int novosNestaExecucao,
                                List<TotalLotacao> porLotacao, List<LinhaFolha> pagamentos) {
    }
}
