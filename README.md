<div align="center">

# 🎓 Bolsistas API — Java + Spring Boot

**API REST para gerir bolsistas de programas públicos: cadastro com validação, ciclo de vida e folha de pagamento mensal com cálculo proporcional.**

![Java](https://img.shields.io/badge/Java-21-1E4D7B?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-1E4D7B?style=flat-square&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Flyway-1E4D7B?style=flat-square&logo=postgresql&logoColor=white)
![Swagger](https://img.shields.io/badge/OpenAPI-Swagger-1E4D7B?style=flat-square&logo=swagger&logoColor=white)
![CI](https://github.com/genuinovictor/bolsistas-api-spring/actions/workflows/ci.yml/badge.svg)

</div>

---

## O problema

Programas de bolsa (extensão rural, pesquisa, tecnologia) costumam controlar centenas de bolsistas em planilhas. Os erros mais comuns custam dinheiro público: pagar quem já foi desligado, pagar o mês cheio para quem entrou no dia 20, duplicar um pagamento ao rodar a folha duas vezes, ou expor o CPF de todo mundo.

Esta API resolve cada um deles com uma regra explícita e testada.

## Regras de negócio

| Regra | Como funciona |
|---|---|
| **CPF válido e único** | Validação dos dígitos verificadores com uma anotação Bean Validation própria (`@CpfValido`) e restrição `UNIQUE` no banco |
| **CPF mascarado (LGPD)** | O CPF completo nunca sai da API: as respostas mostram `***.982.247-**` |
| **Ciclo de vida** | `ATIVO ⇄ SUSPENSO → DESLIGADO`. Desligamento é definitivo |
| **Folha proporcional** | Quem entra ou sai no meio do mês recebe pelos dias de vigência: entrar no dia 16 de um mês de 30 dias rende 15/30 da bolsa |
| **Folha idempotente** | Gerar a mesma competência de novo não duplica pagamentos, garantido no código e por `UNIQUE (bolsista, competência)` no banco |
| **Só ativos recebem** | Suspensos e desligados ficam fora da folha automaticamente |
| **Edição concorrente** | `@Version` (lock otimista): se duas pessoas editarem o mesmo bolsista, a segunda recebe `409` em vez de sobrescrever a primeira |

## Endpoints

Documentação interativa em **http://localhost:8080/swagger-ui.html** com a aplicação rodando.

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/bolsistas` | Cadastra, retornando `201` e o header `Location` |
| `GET` | `/api/bolsistas?status=&lotacao=&busca=&page=&size=` | Lista com filtros combináveis e paginação |
| `GET` | `/api/bolsistas/{id}` | Detalha |
| `PUT` | `/api/bolsistas/{id}` | Atualiza dados cadastrais (o CPF é imutável) |
| `PATCH` | `/api/bolsistas/{id}/status` | Suspende, reativa ou desliga |
| `POST` | `/api/folhas/{AAAA-MM}` | Gera a folha da competência |
| `GET` | `/api/folhas/{AAAA-MM}` | Consulta a folha com totais por lotação |

Os erros seguem o padrão **RFC 7807 (Problem Details)**:

```json
{ "status": 400, "detail": "Dados inválidos", "campos": { "cpf": "CPF inválido" } }
```

Exemplo de folha gerada:

```json
{
  "competencia": "2026-11",
  "quantidade": 4,
  "total": 11200.00,
  "novosNestaExecucao": 4,
  "porLotacao": [{ "lotacao": "João Pessoa", "bolsistas": 2, "total": 6500.00 }],
  "pagamentos": [{ "nome": "Ana Beatriz Lima", "cpf": "***.982.247-**", "diasPagos": 30, "valor": 2500.00 }]
}
```

## Como rodar

```bash
git clone https://github.com/genuinovictor/bolsistas-api-spring.git
cd bolsistas-api-spring

docker compose up --build   # API + PostgreSQL em http://localhost:8080
# ou, sem Docker (banco H2 em memória):
mvn spring-boot:run
mvn verify                  # testes + relatório de cobertura em target/site/jacoco
```

O banco é criado pelo **Flyway** e já vem com 6 bolsistas fictícios. Exemplos de requisição em [`docs/requests.http`](docs/requests.http).

## Arquitetura

```
src/main/java/.../bolsistas/
├── bolsista/   entidade, repositório com Specifications, serviço, controller, DTOs (records)
├── folha/      CalculadoraFolha (regra pura), Pagamento, serviço e controller
└── comum/      validação de CPF, exceções e tratador global de erros
src/main/resources/db/migration/   versões do banco (Flyway)
```

- **Pacotes por funcionalidade**, e não por camada: tudo sobre folha fica em `folha/`.
- **Regra de cálculo isolada:** `CalculadoraFolha` não depende de Spring nem de banco, então é testada com testes unitários rápidos.
- **DTOs como `record`:** a entidade JPA nunca é exposta na API.
- **`ddl-auto: validate`:** quem cria o banco é o Flyway. O Hibernate só confere se o mapeamento bate com ele.
- **`@EntityGraph`** na consulta da folha evita o problema de N+1 consultas.

## Testes

- **Unitários:** validação de CPF (válidos, inválidos, repetidos, máscara) e cálculo da folha (mês cheio, entrada e saída no meio do mês, fora da vigência, arredondamento).
- **Integração (MockMvc + banco real em memória):** cadastro, CPF duplicado e inválido, vigência invertida, filtros, transições proibidas, `404`, folha proporcional, idempotência e exclusão de suspensos.

---

<div align="center">
Feito por <a href="https://www.linkedin.com/in/joaovictorgenuino/">João Victor Genuino</a> · Licença MIT · Todos os dados são fictícios
</div>
