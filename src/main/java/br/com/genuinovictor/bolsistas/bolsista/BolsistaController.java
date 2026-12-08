package br.com.genuinovictor.bolsistas.bolsista;

import br.com.genuinovictor.bolsistas.bolsista.BolsistaDtos.AtualizacaoRequest;
import br.com.genuinovictor.bolsistas.bolsista.BolsistaDtos.BolsistaResponse;
import br.com.genuinovictor.bolsistas.bolsista.BolsistaDtos.CadastroRequest;
import br.com.genuinovictor.bolsistas.bolsista.BolsistaDtos.StatusRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/bolsistas")
@Tag(name = "Bolsistas", description = "Cadastro e situação dos bolsistas")
public class BolsistaController {

    private final BolsistaService servico;

    public BolsistaController(BolsistaService servico) {
        this.servico = servico;
    }

    @PostMapping
    @Operation(summary = "Cadastra um bolsista")
    public ResponseEntity<BolsistaResponse> cadastrar(@Valid @RequestBody CadastroRequest req) {
        Bolsista b = servico.cadastrar(req);
        var local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(b.getId()).toUri();
        return ResponseEntity.created(local).body(BolsistaResponse.de(b));
    }

    @GetMapping
    @Operation(summary = "Lista bolsistas com filtros e paginação")
    public Page<BolsistaResponse> listar(@RequestParam(required = false) StatusBolsista status,
                                         @RequestParam(required = false) String lotacao,
                                         @RequestParam(required = false) String busca,
                                         @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable pagina) {
        return servico.listar(status, lotacao, busca, pagina).map(BolsistaResponse::de);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha um bolsista")
    public BolsistaResponse buscar(@PathVariable Long id) {
        return BolsistaResponse.de(servico.buscar(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza dados cadastrais (o CPF não pode ser alterado)")
    public BolsistaResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtualizacaoRequest req) {
        return BolsistaResponse.de(servico.atualizar(id, req));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Suspende, reativa ou desliga um bolsista")
    public BolsistaResponse mudarStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req) {
        return BolsistaResponse.de(servico.mudarStatus(id, req.status()));
    }
}
