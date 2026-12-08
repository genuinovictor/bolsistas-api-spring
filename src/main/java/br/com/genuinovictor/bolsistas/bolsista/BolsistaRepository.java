package br.com.genuinovictor.bolsistas.bolsista;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;

public interface BolsistaRepository extends JpaRepository<Bolsista, Long>, JpaSpecificationExecutor<Bolsista> {

    boolean existsByCpf(String cpf);

    /** Bolsistas ativos cuja vigência cruza o período informado. */
    List<Bolsista> findByStatusAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(
            StatusBolsista status, LocalDate fimPeriodo, LocalDate inicioPeriodo);

    static Specification<Bolsista> comStatus(StatusBolsista status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    static Specification<Bolsista> naLotacao(String lotacao) {
        return (root, query, cb) -> lotacao == null || lotacao.isBlank()
                ? null : cb.equal(cb.lower(root.get("lotacao")), lotacao.toLowerCase());
    }

    static Specification<Bolsista> nomeContem(String termo) {
        return (root, query, cb) -> termo == null || termo.isBlank()
                ? null : cb.like(cb.lower(root.get("nome")), "%" + termo.toLowerCase() + "%");
    }
}
