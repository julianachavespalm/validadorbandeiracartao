# ADR-002: Estratégia Dual-Mode com Degradação Graciosa no Front-end

## Status
Aprovada

## Contexto
O GitHub Pages é uma rede estática que não suporta execução de código Java ou contêineres Docker. Hospedagens gratuitas em nuvem sofrem com suspensão por inatividade (*cold start* de até 60 segundos), gerando atrito para avaliadores e recrutadores que acessam o link de demonstração.

## Decisão
A interface web hospedada no GitHub Pages realiza uma checagem assíncrona (*heartbeat*) para a API local com limite de 1,5 segundo.

Em caso de ausência de resposta da porta 8080:
- O navegador assume a execução das regras de validação através do motor em JavaScript;
- O selo visual exibe: `[○] Modo: Demonstração no Navegador (Motor Local JS)`;
- A página opera sem erros visíveis ou bloqueios de tela.

Quando o avaliador executa `docker compose up -d` localmente:
- O *heartbeat* responde com sucesso;
- O selo transiciona para: `[●] Conectado: Backend Especialista Java 21 / Spring Boot 3 (Docker)`;
- As requisições passam a consumir o endpoint `POST /api/v1/cards/tokenize`.

## Consequências
- Positivas: Demonstração online acessível sem custo de servidor; compatibilidade com Docker local sem retrabalho de código; experiência do usuário contínua.
- Negativas: Duplicação controlada das regras de validação de Luhn no front-end para viabilizar o modo autônomo no navegador.
