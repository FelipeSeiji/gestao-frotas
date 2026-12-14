# Busca por e-mail e recuperação de senha

## Endpoints

| Método | Caminho | Acesso |
| --- | --- | --- |
| GET | `/api/users/by-email?email=ana@example.com` | Administrador |
| POST | `/api/auth/password/forgot` | Público |
| POST | `/api/auth/password/reset` | Público, mediante token válido |

Solicitação de recuperação:

```json
{"email":"ana@example.com"}
```

A resposta é `202` com a mesma mensagem para contas existentes ou inexistentes. O processamento de consulta e envio ocorre em uma fila assíncrona limitada. Falhas de envio não são expostas ao solicitante.

Redefinição:

```json
{
  "token":"token recebido no link",
  "password":"Uma nova senha longa e exclusiva",
  "passwordConfirmation":"Uma nova senha longa e exclusiva"
}
```

O sucesso retorna `204`. O exemplo de token acima é ilustrativo; o token real contém 43 caracteres gerados pelo servidor.

## Configuração por instalação

Configure estas variáveis no ambiente da aplicação:

| Variável | Finalidade |
| --- | --- |
| `SMTP_HOST` | Servidor SMTP |
| `SMTP_PORT` | Porta, padrão 587 |
| `SMTP_USERNAME` | Usuário de envio |
| `SMTP_PASSWORD` | Credencial de envio |
| `SMTP_AUTH` | Autenticação SMTP, padrão `true` |
| `MAIL_FROM` | Endereço remetente |
| `PASSWORD_RESET_URL` | URL HTTPS fixa da página Angular, por exemplo `https://frotas.empresa.local/redefinir-senha` |

STARTTLS é obrigatório. Credenciais reais não devem ser versionadas. Sem remetente e URL configurados, o envio fica desabilitado e a resposta pública permanece genérica. O endpoint não retorna o token.

O link inclui `#token=...`. A futura página Angular deverá ler esse fragmento, removê-lo do histórico com `history.replaceState` e enviar o token no corpo do POST de redefinição. O fragmento não é enviado ao servidor em requisições HTTP da página. A página deverá usar política `Referrer-Policy: no-referrer` e não carregar recursos de terceiros.

## Controles implementados

- Token com 32 bytes de aleatoriedade criptográfica e armazenamento somente de seu SHA-256.
- Validade de 15 minutos; nova solicitação substitui o token anterior.
- Bloqueio pessimista da linha do usuário durante a redefinição, para consumo único dentro da transação.
- Exclusão do token após uso e invalidação quando o e-mail é alterado.
- Nova senha com Argon2id e confirmação obrigatória, sem login automático.
- Limites por conta, IP e globais, aplicados antes de consultar a existência da conta.
- Limites em memória com quantidade máxima de chaves e fila assíncrona limitada.
- Tokens e senhas omitidos das respostas e da representação textual do DTO.
- URL de recuperação configurada pela instalação, sem usar o cabeçalho Host da requisição.

Os limites usam janelas de 15 minutos: 3 solicitações por e-mail, 10 por IP e 100 globais; para redefinição, 20 tentativas por IP e 100 globais. O IP vem de `getRemoteAddr`, sem confiar diretamente em cabeçalhos encaminhados pelo cliente. Os contadores são locais à instância e reiniciam com a aplicação; em múltiplas instâncias será necessário um limitador compartilhado. Em ambientes com proxy, configure o tratamento de IPs somente para proxies confiáveis.

## Validação e pendências

Os testes unitários cobrem geração e armazenamento de tokens, expiração, consumo lógico, confirmação de senha, limitação e busca por e-mail. Eles não substituem a validação de concorrência no PostgreSQL nem o teste de envio com um SMTP de homologação.

A configuração de banco e as migrações ainda estão pendentes. A tabela `users` precisará das colunas `password_reset_token_hash` (varchar 64, única e opcional) e `password_reset_expires_at` (instante opcional).

A autenticação dos usuários persistidos, a criação do primeiro administrador, o frontend de redefinição, a notificação de senha alterada e a revogação das sessões existentes ainda precisam ser implementados. O fluxo não deve ser considerado pronto para produção antes dessas integrações.

Referência: [OWASP — Forgot Password Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Forgot_Password_Cheat_Sheet.html).
