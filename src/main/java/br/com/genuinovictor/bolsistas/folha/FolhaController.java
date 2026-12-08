package br.com.genuinovictor.bolsistas.folha;

import br.com.genuinovictor.bolsistas.folha.FolhaDtos.FolhaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/folhas")
@Tag(name = "Folha de pagamento", description = "Geração e consulta da folha mensal")
public class FolhaController {

    private final FolhaService servico;

    public FolhaController(FolhaService servico) {
        this.servico = servico;
    }

    @PostMapping("/{competencia}")
    @Operation(summary = "Gera a folha da competência (AAAA-MM). Pode ser repetida sem duplicar pagamentos.")
    public FolhaResponse gerar(@PathVariable String competencia) {
        return servico.gerar(competencia);
    }

    @GetMapping("/{competencia}")
    @Operation(summary = "Consulta a folha já gerada, com totais por lotação")
    public FolhaResponse consultar(@PathVariable String competencia) {
        return servico.consultar(competencia);
    }
}
