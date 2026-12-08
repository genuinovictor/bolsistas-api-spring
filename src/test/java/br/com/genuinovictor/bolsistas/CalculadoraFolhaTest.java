package br.com.genuinovictor.bolsistas;

import br.com.genuinovictor.bolsistas.folha.CalculadoraFolha;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

class CalculadoraFolhaTest {

    private static final BigDecimal BOLSA = new BigDecimal("3000.00");
    private static final YearMonth NOVEMBRO = YearMonth.of(2026, 11); // 30 dias

    @Test
    void mesCheioPagaValorIntegral() {
        var r = CalculadoraFolha.calcular(BOLSA, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), NOVEMBRO);
        assertThat(r.diasPagos()).isEqualTo(30);
        assertThat(r.valor()).isEqualByComparingTo("3000.00");
    }

    @Test
    void entradaNoMeioDoMesPagaProporcional() {
        var r = CalculadoraFolha.calcular(BOLSA, LocalDate.of(2026, 11, 16), LocalDate.of(2027, 11, 15), NOVEMBRO);
        assertThat(r.diasPagos()).isEqualTo(15);
        assertThat(r.valor()).isEqualByComparingTo("1500.00");
    }

    @Test
    void saidaNoMeioDoMesPagaProporcional() {
        var r = CalculadoraFolha.calcular(BOLSA, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 11, 10), NOVEMBRO);
        assertThat(r.diasPagos()).isEqualTo(10);
        assertThat(r.valor()).isEqualByComparingTo("1000.00");
    }

    @Test
    void foraDaVigenciaNaoPaga() {
        var r = CalculadoraFolha.calcular(BOLSA, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31), NOVEMBRO);
        assertThat(r.diasPagos()).isZero();
        assertThat(r.valor()).isEqualByComparingTo("0");
    }

    @Test
    void arredondaParaCentavos() {
        var r = CalculadoraFolha.calcular(new BigDecimal("1000.00"), LocalDate.of(2026, 11, 30), LocalDate.of(2027, 1, 1), NOVEMBRO);
        assertThat(r.valor()).isEqualByComparingTo("33.33");
    }
}
