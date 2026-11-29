# ADR-003: Validação em Duas Camadas (Experiência no Cliente vs. Autoridade no Servidor)

## Status
Aprovada

## Contexto
Validações de máscara, detecção de bandeira e cálculo de Luhn melhoram a experiência do usuário se ocorrerem no momento da digitação. Contudo, dados vindos do navegador não são confiáveis sob a perspectiva de segurança de sistemas distribuídos.

## Decisão
Adotar o modelo de validação em duas camadas:
1. Camada de Apresentação (Cliente): Realiza validação preventiva no cliente para fins de usabilidade, fornecendo resposta instantânea e impedindo submissões com formato inválido.
2. Camada de Aplicação (Servidor): A API backend revalida todos os critérios de formato, comprimento, data de expiração e algoritmo de Luhn antes de emitir qualquer token, aplicando respostas formatadas conforme RFC 7807 (Problem Details).

Adicionalmente, a API aplica limitação de taxa de requisições (*Rate Limiting*) para mitigar tentativas automatizadas de enumeração (*Card Testing*).

## Consequências
- Positivas: Usabilidade ágil para o usuário final sem abrir mão da segurança no perímetro do backend.
- Negativas: Manutenção sincronizada das faixas de BIN no front-end e no back-end.
