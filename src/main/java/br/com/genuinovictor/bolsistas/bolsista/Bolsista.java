package br.com.genuinovictor.bolsistas.bolsista;

import br.com.genuinovictor.bolsistas.comum.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Bolsista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String programa;

    @Column(nullable = false)
    private String lotacao;

    @Column(name = "valor_mensal", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMensal;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_fim", nullable = false)
    private LocalDate dataFim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusBolsista status = StatusBolsista.ATIVO;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    /** Controle otimista: impede que duas edições simultâneas se sobrescrevam. */
    @Version
    private Long versao;

    protected Bolsista() {
    }

    public Bolsista(String nome, String cpf, String email, String programa, String lotacao,
                    BigDecimal valorMensal, LocalDate dataInicio, LocalDate dataFim) {
        this.cpf = cpf;
        atualizar(nome, email, programa, lotacao, valorMensal, dataInicio, dataFim);
    }

    public void atualizar(String nome, String email, String programa, String lotacao,
                          BigDecimal valorMensal, LocalDate dataInicio, LocalDate dataFim) {
        if (dataFim.isBefore(dataInicio)) {
            throw new RegraNegocioException("A data de fim não pode ser anterior à data de início");
        }
        this.nome = nome;
        this.email = email;
        this.programa = programa;
        this.lotacao = lotacao;
        this.valorMensal = valorMensal;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    public void mudarStatus(StatusBolsista novo) {
        if (!status.proximos().contains(novo)) {
            throw new RegraNegocioException("Não é possível mudar de " + status + " para " + novo);
        }
        this.status = novo;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCpf() { return cpf; }
    public String getEmail() { return email; }
    public String getPrograma() { return programa; }
    public String getLotacao() { return lotacao; }
    public BigDecimal getValorMensal() { return valorMensal; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public StatusBolsista getStatus() { return status; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
