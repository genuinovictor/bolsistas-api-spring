package br.com.genuinovictor.bolsistas.bolsista;

import br.com.genuinovictor.bolsistas.bolsista.BolsistaDtos.AtualizacaoRequest;
import br.com.genuinovictor.bolsistas.bolsista.BolsistaDtos.CadastroRequest;
import br.com.genuinovictor.bolsistas.comum.Cpf;
import br.com.genuinovictor.bolsistas.comum.NaoEncontradoException;
import br.com.genuinovictor.bolsistas.comum.RegraNegocioException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BolsistaService {

    private final BolsistaRepository repositorio;

    public BolsistaService(BolsistaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional
    public Bolsista cadastrar(CadastroRequest req) {
        String cpf = Cpf.normalizar(req.cpf());
        if (repositorio.existsByCpf(cpf)) {
            throw new RegraNegocioException("Já existe bolsista com este CPF");
        }
        return repositorio.save(new Bolsista(req.nome(), cpf, req.email(), req.programa(), req.lotacao(),
                req.valorMensal(), req.dataInicio(), req.dataFim()));
    }

    @Transactional(readOnly = true)
    public Page<Bolsista> listar(StatusBolsista status, String lotacao, String busca, Pageable pagina) {
        Specification<Bolsista> filtro = Specification.where(BolsistaRepository.comStatus(status))
                .and(BolsistaRepository.naLotacao(lotacao))
                .and(BolsistaRepository.nomeContem(busca));
        return repositorio.findAll(filtro, pagina);
    }

    @Transactional(readOnly = true)
    public Bolsista buscar(Long id) {
        return repositorio.findById(id).orElseThrow(() -> new NaoEncontradoException("Bolsista " + id + " não encontrado"));
    }

    @Transactional
    public Bolsista atualizar(Long id, AtualizacaoRequest req) {
        Bolsista b = buscar(id);
        b.atualizar(req.nome(), req.email(), req.programa(), req.lotacao(), req.valorMensal(), req.dataInicio(), req.dataFim());
        return b;
    }

    @Transactional
    public Bolsista mudarStatus(Long id, StatusBolsista novo) {
        Bolsista b = buscar(id);
        b.mudarStatus(novo);
        return b;
    }
}
