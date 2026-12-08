package br.com.genuinovictor.bolsistas.folha;

import br.com.genuinovictor.bolsistas.bolsista.Bolsista;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bolsista_id")
    private Bolsista bolsista;

    @Column(nullable = false, length = 7)
    private String competencia;

    @Column(name = "dias_pagos", nullable = false)
    private int diasPagos;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "gerado_em", nullable = false)
    private LocalDateTime geradoEm = LocalDateTime.now();

    protected Pagamento() {
    }

    public Pagamento(Bolsista bolsista, String competencia, int diasPagos, BigDecimal valor) {
        this.bolsista = bolsista;
        this.competencia = competencia;
        this.diasPagos = diasPagos;
        this.valor = valor;
    }

    public Long getId() { return id; }
    public Bolsista getBolsista() { return bolsista; }
    public String getCompetencia() { return competencia; }
    public int getDiasPagos() { return diasPagos; }
    public BigDecimal getValor() { return valor; }
    public LocalDateTime getGeradoEm() { return geradoEm; }
}
