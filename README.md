# Card Tokenization Gateway & Validador de Cartões

Componente de borda e serviço de tokenização segura de cartões integrado ao ecossistema **AfroBank** (`afrobank-ledger`).

---

## 1. Visão Geral e Propósito

O **Card Tokenization Gateway** atua como a camada de entrada do ecossistema AfroBank. O projeto foi concebido para resolver o problema de redução de escopo de auditoria de segurança (PCI-DSS): o livro-razão contábil (`afrobank-ledger`) processa exclusivamente lançamentos financeiros atrelados a identificadores opacos (`card_token`), nunca manipulando ou persistindo o Número Primário da Conta (PAN) ou o Código de Segurança (CVV).

A aplicação opera sob o padrão **Dual-Mode**, garantindo acessibilidade pública imediata via GitHub Pages sem dependência de servidores remotos, com integração transparente ao ambiente conteinerizado via Docker.

---

## 2. Arquitetura Sistêmica e Dual-Mode

O sistema transiciona dinamicamente entre dois estados operacionais através de verificação de disponibilidade (*heartbeat*) com tempo limite de 1,5 segundo:

```
┌────────────────────────────────────────────────────────────────────────┐
│                        Interface Web (Front-end)                       │
│              https://julianachavespalm.github.io/validadorbandeiracartao│
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                  Heartbeat (Limite: 1,5 segundo)
                  GET http://localhost:8080/api/v1/cards/health-check
                                    │
            ┌───────────────────────┴───────────────────────┐
            │                                               │
     [Sem Resposta]                                  [Status 200 OK]
            │                                               │
            ▼                                               ▼
┌───────────────────────────────┐           ┌───────────────────────────────┐
│           Estado 1            │           │           Estado 2            │
│  Demonstração no Navegador    │           │  Conectado ao Backend Java 21 │
│       (Motor Local JS)        │           │    (Docker Compose / Redis)   │
├───────────────────────────────┤           ├───────────────────────────────┤
│ • Validação de Luhn local     │           │ • Validação completa na API   │
│ • Detecção de bandeira        │           │ • Geração de card_token real  │
│ • Simulação de token efêmero  │           │ • Persistência TTL no Redis   │
│ • Zero custo de infraestrutura│           │ • Respostas sob RFC 7807      │
└───────────────────────────────┘           └───────────────────────────────┘
```

---

## 3. Conformidade com Padrões PCI-DSS e Segurança

* **Isolamento de Contexto:** O livro-razão financeiro recebe apenas o token gerado (UUIDv4) para autorizações e reconciliação em partidas dobradas.
* **Proibição de Armazenamento de CVV:** O código verificador é utilizado estritamente em memória transitória para validação do emissor, sendo descartado antes da persistência.
* **Higiene em Logs:** O método `toString()` do Objeto de Valor `Pan` e do DTO de requisição mascara os dígitos intermediários (`4111 11** **** 1111`) e oculta o CVV (`***`).
* **Segregação de Portas:** A porta 8080 destina-se às APIs transacionais, enquanto a porta 8081 isola as métricas do Spring Actuator e Prometheus.
* **Respostas Padronizadas:** Falhas de validação de checksum ou cartões expirados utilizam o padrão RFC 7807 (*Problem Details*).

---

## 4. Núcleo de Domínio e Algoritmo de Luhn

A validação matemática do dígito verificador implementa a norma ISO/IEC 7812-1 em complexidade linear $O(n)$ sem alocações adicionais de memória:

* Processamento dos dígitos da direita para a esquerda;
* Duplicação dos dígitos em posições alternadas;
* Subtração de 9 para valores duplicados superiores a 9;
* Validação do somatório modular ($\text{soma} \pmod{10} = 0$).

---

## 5. Catálogo Especializado de Faixas de BIN da Bandeira Elo

O sistema contempla as faixas fragmentadas e dinâmicas da bandeira Elo no mercado brasileiro, prevenindo falsos-positivos com Visa e Discover:

* **Prefixos Exatos:** `401178`, `401179`, `438935`, `457631`, `457632`, `504175`, `627780`, `636297`, `636368`.
* **Faixas Dinâmicas:** `506699-506778`, `509000-509999`, `650031-650033`, `650035-650051`, `650405-650439`, `650485-650538`, `650541-650598`, `650700-650718`, `650720-650727`, `650901-650978`, `651652-651674`, `655000-655019`, `655021-655058`.

---

## 6. Guia de Execução

### Opção A: Execução Integrada com Docker Compose

Inicializa o serviço de tokenização em contêiner seguro e a instância do Redis 7:

```bash
docker compose up -d --build
```

Acompanhamento do status dos contêineres:

```bash
docker compose ps
```

### Opção B: Execução Local com Maven

Para executar a API diretamente na máquina com serviços auxiliares conteinerizados:

```bash
# 1. Inicializar o Redis autenticado
docker compose up -d redis

# 2. Executar a aplicação Spring Boot
./mvnw spring-boot:run
```

---

## 7. Contratos de Integração REST

### A. Diagnóstico Operacional (Porta 8081)

```bash
curl -i http://localhost:8081/actuator/health
```

### B. Emissão de Token de Cartão (Porta 8080)

```bash
curl -i -X POST http://localhost:8080/api/v1/cards/tokenize \
  -H "Content-Type: application/json" \
  -d '{
    "holderName": "JULIANA C PALM",
    "cardNumber": "5067001234567890",
    "expirationMonth": 12,
    "expirationYear": 2029,
    "cvv": "123"
  }'
```

**Resposta de Sucesso (HTTP 201 Created):**

```json
{
  "cardToken": "a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d",
  "brand": "ELO",
  "maskedPan": "5067 00** **** 7890",
  "luhnValid": true,
  "expiresAt": "2029-12-31T23:59:59Z",
  "tokenTtlSeconds": 900,
  "processedAt": "2026-11-29T17:30:00Z"
}
```

**Resposta de Erro por Checksum Inválido (HTTP 422 Unprocessable Entity — RFC 7807):**

```json
{
  "type": "https://afrobank.com/errors/invalid-card-checksum",
  "title": "Dígito verificador inválido",
  "status": 422,
  "detail": "O número fornecido não cumpre a equação matemática do Algoritmo de Luhn (ISO/IEC 7812-1).",
  "instance": "/api/v1/cards/tokenize"
}
```

---

## 8. Pirâmide de Testes e Governança

* **Testes de Domínio:** Verificações parametrizadas com JUnit 5 cobrindo exaustivamente limites numéricos, números de 13 a 19 dígitos e faixas da Elo.
* **Governança com ArchUnit:** Regras formais assegurando que o pacote `domain` permaneça isolado de frameworks web, bibliotecas externas ou persistência.
* **Testes de Integração REST:** Validação de contratos com MockMvc e formatação RFC 7807.
* **Testes Ponta a Ponta (E2E):** Selenide com padrão Page Object e relatórios executivos via Allure Framework.

Execução da suíte de testes:

```bash
./mvnw clean test
```

---

## 9. Registro de Decisões de Arquitetura (ADRs)

* [ADR-001: Isolamento de Contexto para Redução de Escopo PCI-DSS](docs/adr/ADR-001-isolamento-de-contexto-para-reducao-de-escopo-pci-dss.md)
* [ADR-002: Estratégia Dual-Mode com Degradação Graciosa no Front-end](docs/adr/ADR-002-estrategia-dual-mode-com-degradacao-graciosa-no-frontend.md)
* [ADR-003: Validação em Duas Camadas (Cliente vs. Servidor)](docs/adr/ADR-003-validacao-em-duas-camadas-cliente-vs-servidor.md)
* [ADR-004: Higiene Estrita de Dados e Sanitização de Observabilidade](docs/adr/ADR-004-higiene-estrita-de-dados-e-sanitizacao-de-observabilidade.md)

---

## 10. Autoria

**Juliana Chaves Palm**  
Engenheira de Software Backend & Especialista em Arquitetura de Sistemas Distribuídos  

* [LinkedIn](https://linkedin.com/in/julianachavespalm)
* [GitHub](https://github.com/julianachavespalm)