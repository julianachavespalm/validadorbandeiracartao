# ADR-004: Higiene Estrita de Dados e Sanitização de Observabilidade

## Status
Aprovada

## Contexto
Vazamentos acidentais de dados de cartão em logs, rastreamentos de exceção e ferramentas de telemetria constituem falhas críticas de segurança em meios de pagamento e violam diretrizes internacionais de conformidade.

## Decisão
Implementar mecanismos defensivos de higiene e sanitização de dados:
1. Proibição categórica de persistência de código de segurança (CVV) em qualquer camada permanente ou transitória;
2. Sobrescrita compulsória do método `toString()` no Objeto de Valor `Pan` e no DTO `TokenizeCardRequest`, assegurando que o número do cartão seja sempre mascarado no formato `4111 11** **** 1111` e o CVV omitido (`***`);
3. Proibição de passagem de número de cartão como parâmetro de URL (métodos GET);
4. Isolamento das portas operacionais: porta 8080 para APIs de negócio e porta 8081 para telemetria e sondas de saúde do Spring Actuator.

## Consequências
- Positivas: Prevenção de vazamento de dados sensíveis em arquivos de log, agregadores de telemetria (ELK, Datadog) e respostas de erro; conformidade defensiva com PCI-DSS.
- Negativas: Necessidade de validações contínuas em revisões de código para assegurar que novas classes mantenham o mesmo padrão de sanitização.
