# ADR-001: Isolamento de Contexto para Redução de Escopo de Segurança

## Status
Aprovada

## Contexto
Em conformidade com boas práticas de segurança financeira inspiradas em padrões PCI-DSS, o livro-razão contábil (`afrobank-ledger`) nunca deve manipular ou armazenar o número primário da conta (PAN) ou o código verificador (CVV). A exposição de dados brutos de cartão em tabelas transacionais contábeis amplia o escopo regulatório de conformidade e eleva o risco em caso de incidentes de segurança.

## Decisão
Criar um serviço de borda dedicado (`Card Tokenization Gateway`) que recebe o PAN, valida o dígito verificador e a faixa de BIN, armazena um registro temporário no Redis com tempo de vida útil de 15 minutos e devolve um `card_token` opaco (UUIDv4).

O `afrobank-ledger` recebe apenas esse identificador opaco para autorizações e lançamentos em partidas dobradas, garantindo que o núcleo contábil permaneça com dados sensíveis isolados.

## Consequências
- Positivas: Redução drástica do escopo de auditoria PCI-DSS no livro-razão contábil; eliminação do armazenamento de PAN em bancos relacionais principais; isolamento de responsabilidades.
- Negativas: Necessidade de um salto de rede adicional para troca do token por dados transitórios quando o autorizador for acionado.
