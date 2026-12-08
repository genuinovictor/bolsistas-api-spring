package br.com.genuinovictor.bolsistas.folha;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Set;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    @EntityGraph(attributePaths = "bolsista") // carrega o bolsista junto, sem N+1 consultas
    List<Pagamento> findByCompetenciaOrderByBolsistaNome(String competencia);

    @Query(
            "select p.bolsista.id from Pagamento p where p.competencia = :competencia")
    Set<Long> idsJaPagos(String competencia);
}
