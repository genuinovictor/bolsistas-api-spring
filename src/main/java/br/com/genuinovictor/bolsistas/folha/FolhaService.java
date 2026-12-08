package br.com.genuinovictor.bolsistas.folha;

import br.com.genuinovictor.bolsistas.bolsista.Bolsista;
import br.com.genuinovictor.bolsistas.bolsista.BolsistaRepository;
import br.com.genuinovictor.bolsistas.bolsista.StatusBolsista;
import br.com.genuinovictor.bolsistas.comum.RegraNegocioException;
import br.com.genuinovictor.bolsistas.folha.FolhaDtos.FolhaResponse;
import br.com.genuinovictor.bolsistas.folha.FolhaDtos.LinhaFolha;
import br.com.genuinovictor.bolsistas.folha.FolhaDtos.TotalLotacao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FolhaService {

    private final BolsistaRepository bolsistas;
    private final PagamentoRepository pagamentos;

    public FolhaService(BolsistaRepository bolsistas, PagamentoRepository pagamentos) {
        this.bolsistas = bolsistas;
        this.pagamentos = pagamentos;
    }

    /**
     * Gera a folha da competência para os bolsistas ativos e vigentes no mês.
     * É idempotente: rodar de novo só inclui quem ainda não tinha pagamento.
     */
    @Transactional
    public FolhaResponse gerar(String competencia) {
        YearMonth mes = parse(competencia);
        if (mes.isAfter(YearMonth.now().plusMonths(1))) {
            throw new RegraNegocioException("Não é possível gerar folha com mais de um mês de antecedência");
        }
        Set<Long> jaPagos = pagamentos.idsJaPagos(mes.toString());
        List<Bolsista> elegiveis = bolsistas.findByStatusAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(
                StatusBolsista.ATIVO, mes.atEndOfMonth(), mes.atDay(1));

        int novos = 0;
        for (Bolsista b : elegiveis) {
            if (jaPagos.contains(b.getId())) {
                continue;
            }
            var r = CalculadoraFolha.calcular(b.getValorMensal(), b.getDataInicio(), b.getDataFim(), mes);
            if (r.diasPagos() > 0) {
                pagamentos.save(new Pagamento(b, mes.toString(), r.diasPagos(), r.valor()));
                novos++;
            }
        }
        return montar(mes.toString(), novos);
    }

    @Transactional(readOnly = true)
    public FolhaResponse consultar(String competencia) {
        return montar(parse(competencia).toString(), 0);
    }

    private FolhaResponse montar(String competencia, int novos) {
        List<LinhaFolha> linhas = pagamentos.findByCompetenciaOrderByBolsistaNome(competencia).stream()
                .map(LinhaFolha::de).toList();
        BigDecimal total = linhas.stream().map(LinhaFolha::valor).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<TotalLotacao> porLotacao = linhas.stream()
                .collect(Collectors.groupingBy(LinhaFolha::lotacao))
                .entrySet().stream()
                .map(e -> new TotalLotacao(e.getKey(), e.getValue().size(),
                        e.getValue().stream().map(LinhaFolha::valor).reduce(BigDecimal.ZERO, BigDecimal::add)))
                .sorted(Comparator.comparing(TotalLotacao::total).reversed())
                .toList();
        return new FolhaResponse(competencia, linhas.size(), total, novos, porLotacao, linhas);
    }

    private static YearMonth parse(String competencia) {
        try {
            return YearMonth.parse(competencia);
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Competência deve estar no formato AAAA-MM, por exemplo 2026-11");
        }
    }
}
