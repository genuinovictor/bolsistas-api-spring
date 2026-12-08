package br.com.genuinovictor.bolsistas;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // cada teste é desfeito no fim, o banco volta ao estado inicial
class ApiIntegracaoTest {

    private static final String CPF_LIVRE = "296.749.430-56";

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    private String corpo(String cpf, String inicio, String fim) {
        return """
                {"nome":"Teste da Silva","cpf":"%s","email":"teste@exemplo.org","programa":"Tecnologia",
                 "lotacao":"Monteiro","valorMensal":3000.00,"dataInicio":"%s","dataFim":"%s"}
                """.formatted(cpf, inicio, fim);
    }

    private long cadastrar(String inicio, String fim) throws Exception {
        MvcResult r = mvc.perform(post("/api/bolsistas").contentType(MediaType.APPLICATION_JSON).content(corpo(CPF_LIVRE, inicio, fim)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();
        return json.readTree(r.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void cadastraEMascaraCpf() throws Exception {
        long id = cadastrar("2026-01-01", "2026-12-31");
        mvc.perform(get("/api/bolsistas/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cpf").value("***.749.430-**"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    void rejeitaCpfInvalidoComMensagemPorCampo() throws Exception {
        mvc.perform(post("/api/bolsistas").contentType(MediaType.APPLICATION_JSON).content(corpo("123.456.789-00", "2026-01-01", "2026-12-31")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.cpf").value("CPF inválido"));
    }

    @Test
    void rejeitaCpfDuplicado() throws Exception {
        mvc.perform(post("/api/bolsistas").contentType(MediaType.APPLICATION_JSON).content(corpo("529.982.247-25", "2026-01-01", "2026-12-31")))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void rejeitaVigenciaInvertida() throws Exception {
        mvc.perform(post("/api/bolsistas").contentType(MediaType.APPLICATION_JSON).content(corpo(CPF_LIVRE, "2026-12-31", "2026-01-01")))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void filtraPorStatusELotacao() throws Exception {
        mvc.perform(get("/api/bolsistas").param("status", "ATIVO").param("lotacao", "joão pessoa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    void naoReativaBolsistaDesligado() throws Exception {
        long id = cadastrar("2026-01-01", "2026-12-31");
        mvc.perform(patch("/api/bolsistas/" + id + "/status").contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DESLIGADO\"}"))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/bolsistas/" + id + "/status").contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ATIVO\"}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void bolsistaInexistenteRetorna404() throws Exception {
        mvc.perform(get("/api/bolsistas/999999")).andExpect(status().isNotFound());
    }

    @Test
    void geraFolhaProporcionalEIdempotente() throws Exception {
        YearMonth mes = YearMonth.now().minusMonths(1);
        long id = cadastrar(mes.atDay(1).plusDays(mes.lengthOfMonth() / 2).toString(), mes.plusYears(1).atEndOfMonth().toString());

        JsonNode primeira = folha(post("/api/folhas/" + mes));
        JsonNode linha = linhaDo(primeira, id);
        assertThat(linha.get("diasPagos").asInt()).isLessThan(mes.lengthOfMonth());
        assertThat(linha.get("valor").decimalValue()).isLessThan(new java.math.BigDecimal("3000.00"));

        JsonNode segunda = folha(post("/api/folhas/" + mes));
        assertThat(segunda.get("novosNestaExecucao").asInt()).isZero();
        assertThat(segunda.get("quantidade").asInt()).isEqualTo(primeira.get("quantidade").asInt());
    }

    @Test
    void bolsistaSuspensoNaoEntraNaFolha() throws Exception {
        YearMonth mes = YearMonth.now().minusMonths(1);
        long id = cadastrar(mes.atDay(1).toString(), mes.plusYears(1).atEndOfMonth().toString());
        mvc.perform(patch("/api/bolsistas/" + id + "/status").contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SUSPENSO\"}"));
        assertThat(linhaDo(folha(post("/api/folhas/" + mes)), id)).isNull();
    }

    @Test
    void competenciaInvalida() throws Exception {
        mvc.perform(post("/api/folhas/novembro")).andExpect(status().isUnprocessableEntity());
    }

    private JsonNode folha(org.springframework.test.web.servlet.RequestBuilder req) throws Exception {
        String s = mvc.perform(req).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(s);
    }

    private static JsonNode linhaDo(JsonNode folha, long id) {
        for (JsonNode p : folha.get("pagamentos")) {
            if (p.get("bolsistaId").asLong() == id) {
                return p;
            }
        }
        return null;
    }
}
