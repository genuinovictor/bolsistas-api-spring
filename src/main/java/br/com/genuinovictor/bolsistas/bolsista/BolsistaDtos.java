package br.com.genuinovictor.bolsistas.bolsista;

import br.com.genuinovictor.bolsistas.comum.Cpf;
import br.com.genuinovictor.bolsistas.comum.CpfValido;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class BolsistaDtos {

    private BolsistaDtos() {
    }

    public record CadastroRequest(
            @NotBlank @Size(max = 120) String nome,
            @NotBlank @CpfValido String cpf,
            @NotBlank @Email String email,
            @NotBlank @Size(max = 80) String programa,
            @NotBlank @Size(max = 80) String lotacao,
            @NotNull @DecimalMin(value = "0.01", message = "deve ser maior que zero")
            @DecimalMax(value = "20000.00", message = "acima do teto de bolsa") BigDecimal valorMensal,
            @NotNull LocalDate dataInicio,
            @NotNull LocalDate dataFim) {
    }

    public record AtualizacaoRequest(
            @NotBlank @Size(max = 120) String nome,
            @NotBlank @Email String email,
            @NotBlank @Size(max = 80) String programa,
            @NotBlank @Size(max = 80) String lotacao,
            @NotNull @DecimalMin(value = "0.01", message = "deve ser maior que zero")
            @DecimalMax(value = "20000.00", message = "acima do teto de bolsa") BigDecimal valorMensal,
            @NotNull LocalDate dataInicio,
            @NotNull LocalDate dataFim) {
    }

    public record StatusRequest(@NotNull StatusBolsista status) {
    }

    /** O CPF nunca sai completo da API. */
    public record BolsistaResponse(Long id, String nome, String cpf, String email, String programa, String lotacao,
                                   BigDecimal valorMensal, LocalDate dataInicio, LocalDate dataFim,
                                   StatusBolsista status) {

        public static BolsistaResponse de(Bolsista b) {
            return new BolsistaResponse(b.getId(), b.getNome(), Cpf.mascarar(b.getCpf()), b.getEmail(), b.getPrograma(),
                    b.getLotacao(), b.getValorMensal(), b.getDataInicio(), b.getDataFim(), b.getStatus());
        }
    }
}
