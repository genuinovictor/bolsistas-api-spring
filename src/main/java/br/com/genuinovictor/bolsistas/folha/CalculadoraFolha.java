package br.com.genuinovictor.bolsistas.folha;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/**
 * Regra de cálculo, isolada e sem dependências para ser fácil de testar.
 * Quem entra ou sai no meio do mês recebe proporcional aos dias de vigência.
 */
public final class CalculadoraFolha {

    private CalculadoraFolha() {
    }

    public record Resultado(int diasPagos, BigDecimal valor) {
    }

    public static Resultado calcular(BigDecimal valorMensal, LocalDate inicio, LocalDate fim, YearMonth competencia) {
        LocalDate primeiro = competencia.atDay(1);
        LocalDate ultimo = competencia.atEndOfMonth();
        LocalDate de = inicio.isAfter(primeiro) ? inicio : primeiro;
        LocalDate ate = fim.isBefore(ultimo) ? fim : ultimo;
        if (ate.isBefore(de)) {
            return new Resultado(0, BigDecimal.ZERO.setScale(2));
        }
        int dias = (int) ChronoUnit.DAYS.between(de, ate) + 1;
        int diasNoMes = competencia.lengthOfMonth();
        if (dias == diasNoMes) {
            return new Resultado(dias, valorMensal.setScale(2, RoundingMode.HALF_EVEN));
        }
        BigDecimal valor = valorMensal.multiply(BigDecimal.valueOf(dias))
                .divide(BigDecimal.valueOf(diasNoMes), 2, RoundingMode.HALF_EVEN);
        return new Resultado(dias, valor);
    }
}
