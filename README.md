# Gestão de Frotas

Sistema web de gestão de veículos para uso em intranet, com backend em **Java e Spring Boot**, frontend em **Angular** e banco de dados **PostgreSQL**.

A proposta é permitir que uma empresa obtenha o projeto pelo GitHub e hospede sua própria instalação. Cada instalação atenderá uma empresa, com banco de dados, usuários e veículos próprios.

> **Status: backend inicial em desenvolvimento.** O módulo de usuários tem CRUD com CQRS, busca por e-mail, Argon2id, tratamento global de erros e recuperação de senha. A autenticação com usuários persistidos, PostgreSQL e migrações, SMTP de homologação, frontend Angular e distribuição ainda estão pendentes. Não há versão pronta para produção.

## Sumário

- [Objetivo](#objetivo)
- [Modelo de distribuição](#modelo-de-distribuição)
- [Escopo da primeira versão](#escopo-da-primeira-versão)
- [Perfis de acesso](#perfis-de-acesso)
- [Fluxo de utilização](#fluxo-de-utilização)
- [Telas previstas](#telas-previstas)
- [Modelo de domínio](#modelo-de-domínio)
- [Regras de negócio e segurança](#regras-de-negócio-e-segurança)
- [Arquitetura e tecnologias](#arquitetura-e-tecnologias)
- [Como obter o projeto](#como-obter-o-projeto)
- [Instalação e operação](#instalação-e-operação)
- [Roteiro de desenvolvimento](#roteiro-de-desenvolvimento)
- [Validação prevista](#validação-prevista)
- [Contribuição](#contribuição)
- [Licença](#licença)

## Objetivo

Centralizar o cadastro de veículos e o controle de acesso dos funcionários em uma interface acessível pelo navegador na rede da empresa.

O projeto também tem finalidade educacional e de portfólio: praticar o desenvolvimento de uma aplicação completa, desde a modelagem e a API até os formulários no Angular, os testes e a distribuição.

## Modelo de distribuição

O sistema será **auto-hospedado**, com uma instalação independente para cada empresa.

```text
Empresa A → Angular + API Spring Boot + PostgreSQL próprios
Empresa B → Angular + API Spring Boot + PostgreSQL próprios
```

As empresas poderão utilizar o mesmo código-fonte, mas não compartilharão a aplicação nem o banco. Não haverá cadastro público de várias empresas em um serviço centralizado.

A entidade `Empresa` identificará a organização que utiliza aquela instalação. O primeiro acesso permitirá configurar essa organização e criar seu administrador.

## Escopo da primeira versão

| Área | Funcionalidades previstas |
| --- | --- |
| Configuração inicial | Cadastrar o nome da empresa e criar o primeiro administrador |
| Autenticação | Entrar, sair e alterar a própria senha |
| Empresa | Consultar e editar o nome da organização |
| Usuários | Cadastrar, listar e editar usuários e seus perfis |
| Veículos | Cadastrar, listar, consultar, editar e excluir veículos |
| Consulta | Buscar veículos por placa ou modelo, filtrar por situação e paginar resultados |

### Fora do escopo inicial

Motoristas, saída e devolução de veículos, abastecimentos, despesas, manutenções, planos de manutenção, rastreamento por GPS e cobrança de assinaturas não fazem parte desta versão.

Esses recursos poderão ser avaliados em versões futuras, após a conclusão do cadastro de frotas.

## Perfis de acesso

| Ação | `ADMINISTRATOR` | `MANAGER` | `USER` |
| --- | :---: | :---: | :---: |
| Consultar veículos | Sim | Sim | Sim |
| Cadastrar e editar veículos | Sim | Sim | Não |
| Excluir veículos | Sim | Não | Não |
| Gerenciar usuários, perfis e empresa | Sim | Não | Não |
| Consultar a própria conta e alterar a senha | Sim | Sim | Sim |

A tabela representa a política prevista. Atualmente, os services de CRUD e busca de usuários estão restritos a `ADMINISTRATOR`; as funcionalidades de veículos, empresa e conta ainda não existem. O cadastro administrativo cria usuários com `USER`, e a edição administrativa permite alterar o perfil. A autenticação dos usuários do banco e a criação do primeiro administrador ainda precisam ser integradas. Ocultar um botão no Angular não substitui autorização no backend.
## Fluxo de utilização

1. A empresa obtém o código-fonte e prepara o ambiente de execução.
2. No primeiro acesso, configura o nome da empresa e os dados do administrador.
3. O backend encerra a configuração inicial e bloqueia novos cadastros por essa rota.
4. O administrador entra no sistema e cadastra os demais usuários.
5. Administradores e gestores cadastram e consultam os veículos.
6. Os funcionários acessam o sistema pelo navegador, conforme as permissões de seu perfil.

## Telas previstas

| Tela | Conteúdo |
| --- | --- |
| Configuração inicial | Nome da empresa, nome, e-mail e senha do administrador |
| Login | E-mail e senha |
| Veículos | Lista, busca, filtro, paginação e ações permitidas |
| Cadastro e edição de veículo | Dados de identificação, categoria, quilometragem e situação |
| Detalhes do veículo | Consulta completa do cadastro |
| Usuários | Listagem, cadastro e edição de usuários e perfis |
| Minha empresa | Consulta e edição do nome da empresa |
| Minha conta | Consulta dos próprios dados e alteração de senha |

A listagem de veículos será a página inicial após o login. As telas deverão apresentar mensagens de validação, carregamento, falha e ausência de resultados.

## Modelo de domínio

```mermaid
classDiagram
direction LR

class Empresa {
  +UUID id
  +String nome
}

class Usuario {
  +UUID id
  +String nome
  +String email
  +String senhaHash
  +Perfil perfil
}

class Veiculo {
  +UUID id
  +String placa
  +String marca
  +String modelo
  +Integer ano
  +String categoria
  +BigDecimal kmAtual
  +SituacaoVeiculo situacao
}

Empresa "1" -- "0..*" Usuario : possui
Empresa "1" -- "0..*" Veiculo : possui
```

### Entidades

| Entidade | Responsabilidade |
| --- | --- |
| `Empresa` | Identificar a única empresa configurada na instalação |
| `Usuario` | Representar um funcionário com credenciais e perfil de acesso |
| `Veiculo` | Armazenar os dados dos veículos da frota |

O diagrama apresenta o modelo de negócio previsto. Atualmente, apenas `User` e `Role` estão implementados, com DTOs, controller, repository e services separados em comandos e consultas. `Empresa`, `Veiculo` e seus relacionamentos ainda serão implementados. Os nomes do código são em inglês e as mensagens de validação são em português.

### Enumerações

| Tipo | Valores previstos |
| --- | --- |
| `Perfil` | `ADMINISTRATOR`, `MANAGER`, `USER` |
| `SituacaoVeiculo` | `ATIVO`, `INATIVO` |

`SituacaoVeiculo` indica se o cadastro está em uso. Não representa disponibilidade em tempo real, pois esta versão não terá controle de viagens ou manutenção.

Não há campo de documento/CNPJ na empresa, nem campos booleanos `ativo` nas entidades.

## Regras de negócio e segurança

### Configuração da instalação

- Apenas uma empresa poderá ser configurada por instalação.
- A empresa e o primeiro administrador deverão ser criados na mesma transação.
- A configuração inicial será permitida somente enquanto a instalação não estiver configurada.
- Requisições simultâneas não poderão criar duas configurações iniciais.
- Após a configuração, novos usuários serão criados exclusivamente por um administrador autenticado.

### Usuários e autenticação

- O e-mail deverá ser único na instalação, com uma política consistente de normalização.
- Senhas serão armazenadas como hash por um algoritmo apropriado para senhas.
- A API nunca retornará o hash de senha.
- A alteração da própria senha exigirá a senha atual.
- A empresa deverá manter pelo menos um administrador; não será permitido rebaixar o último administrador para gestor.
- A autorização será verificada no backend em cada operação protegida.
- O mecanismo de autenticação e de encerramento da sessão será definido na implementação.

### Veículos

- A placa será obrigatória e única na instalação, após normalização.
- Nome da marca, modelo, ano, categoria, quilometragem e situação deverão ser validados.
- A quilometragem não poderá ser negativa.
- O cadastro aceitará as situações `ATIVO` e `INATIVO`.
- A exclusão será restrita a administradores e terá confirmação na interface.
- A API deverá tratar conflitos de cadastro e registros inexistentes com mensagens adequadas.

## Arquitetura e tecnologias

| Parte | Tecnologia prevista | Responsabilidade |
| --- | --- | --- |
| Backend | Java e Spring Boot | API REST e regras de negócio |
| Segurança | Spring Security | Autenticação e autorização |
| Persistência | Spring Data JPA | Acesso aos dados |
| Validação | Bean Validation | Validação das entradas |
| Frontend | Angular | Navegação, formulários e consumo da API |
| Banco de dados | PostgreSQL | Persistência dos cadastros |
| Ambiente | Docker Compose | Execução dos componentes da instalação |

O backend utiliza Java 25, Spring Boot 4.2.0 e Maven Wrapper. O PostgreSQL tem driver configurado como dependência, mas a conexão e as migrações ainda não estão configuradas. A versão do Angular será definida na inicialização do frontend.

### Organização da aplicação

O backend será um **monólito modular**, organizado por funcionalidade: empresa, usuário, autenticação e veículo.

Na divisão MVC, o Angular assume a apresentação, os controllers REST recebem as requisições e as entidades representam os dados do domínio. Services concentram as regras de negócio e repositories realizam a persistência. DTOs definem as entradas e saídas da API, evitando expor diretamente as entidades.

```text
Navegador / Angular
        ↓ HTTP
Controllers REST
        ↓
Services
        ↓
Repositories / JPA
        ↓
PostgreSQL
```

O banco será acessado pelo backend. O frontend não terá acesso direto ao PostgreSQL.

## Como obter o projeto

```bash
git clone https://github.com/FelipeSeiji/gestao-frotas.git
cd gestao-frotas
git switch development
```

| Branch | Finalidade |
| --- | --- |
| `main` | Referência principal do projeto; versões utilizáveis serão identificadas quando existirem |
| `development` | Integração do desenvolvimento |

O backend está na pasta `gestao-frotas/`. É possível compilar o projeto e executar os testes unitários com Java 25. **A execução integrada ainda depende da configuração do banco, das migrações e da autenticação; não há versão pronta para instalação.**

## Backend disponível

O código está organizado em `domain.user` (model, DTOs, repository, services CQRS e controllers) e `infra` (segurança, configuração, e-mail e tratamento de erros).

| Método | Endpoint | Função |
| --- | --- | --- |
| POST | `/api/users` | Cadastrar usuário comum |
| GET | `/api/users` | Listar usuários com paginação |
| GET | `/api/users/{id}` | Consultar por UUID |
| GET | `/api/users/by-email?email=...` | Consultar por e-mail |
| PUT | `/api/users/{id}` | Editar nome, e-mail e perfil |
| DELETE | `/api/users/{id}` | Excluir usuário |
| POST | `/api/auth/password/forgot` | Solicitar recuperação de senha |
| POST | `/api/auth/password/reset` | Redefinir senha usando token |

Os endpoints `/api/users` exigem administrador. Os dois endpoints de recuperação são públicos e possuem limites de solicitações. O token expira em 15 minutos, tem uso único e é persistido somente como hash. As permissões declaradas ainda precisam de testes de integração com a autenticação real.

A configuração de SMTP, o contrato da API e as limitações estão em [Recuperação de senha](docs/recuperacao-senha.md).

### Compilar e executar os testes unitários

Com o JDK 25 selecionado no `JAVA_HOME`, execute na raiz do repositório:

```powershell
cd gestao-frotas
.\mvnw.cmd -DskipTests package
.\mvnw.cmd "-Dtest=UserCommandServiceTests,UserQueryServiceTests,PasswordRecoveryServiceTests,PasswordRecoveryRateLimiterTests,SecurityConfigTests,GlobalExceptionHandlerTests" test
```

Em Linux/macOS, use `./mvnw` no lugar de `.\mvnw.cmd`.

Esses comandos não iniciam o servidor nem testam envio real de e-mail. O fluxo completo ainda exige configuração de PostgreSQL, migrações, primeiro administrador, autenticação dos usuários persistidos e revogação das sessões após redefinição de senha. A página Angular de recuperação e a notificação de senha alterada também estão pendentes.
## Instalação e operação

A distribuição prevista usará Docker Compose para iniciar o frontend, o backend e o banco. O comando de inicialização será documentado quando os arquivos correspondentes existirem.

Antes de uma versão ser indicada para uso por empresas, a documentação deverá cobrir:

- Pré-requisitos e configuração das variáveis de ambiente.
- Configuração das credenciais do banco, sem senhas padrão compartilhadas.
- Endereço e portas para acesso na intranet.
- Configuração de HTTPS e do ambiente de rede.
- Persistência dos dados em volume próprio.
- Backup e restauração do PostgreSQL.
- Atualização da aplicação e execução de migrações do banco.
- Diagnóstico de problemas e consulta aos logs.

Credenciais, arquivos `.env` reais, cópias de banco e dados de funcionários não deverão ser versionados. A instalação e a manutenção do ambiente ficarão sob responsabilidade da empresa que hospedar o sistema.

## Roteiro de desenvolvimento

- [x] Definir o modelo de uma instalação por empresa.
- [x] Definir as entidades e o escopo inicial.
- [x] Criar o repositório e a branch `development`.
- [x] Inicializar o backend Spring Boot.
- [ ] Inicializar o frontend Angular.
- [x] Implementar CRUD de usuários com CQRS, DTOs e validação.
- [x] Configurar Argon2id e tratamento global de erros.
- [x] Implementar o fluxo backend de recuperação de senha e seus testes unitários.
- [ ] Configurar PostgreSQL e migrações do banco.
- [ ] Implementar a configuração inicial da empresa e do administrador.
- [ ] Implementar autenticação e autorização por perfil.
- [ ] Implementar o cadastro completo de veículos.
- [ ] Implementar a administração de usuários e da empresa.
- [ ] Implementar a tela de conta e a alteração de senha.
- [ ] Validar regras de negócio e fluxos de acesso.
- [ ] Preparar Docker Compose e documentação de instalação.
- [ ] Documentar backup, restauração e atualização.
- [ ] Publicar uma versão demonstrável com dados fictícios.

## Validação prevista

Os testes deverão verificar comportamentos relevantes, incluindo:

- Configuração inicial executada uma única vez, inclusive sob concorrência.
- Falha na configuração sem deixar empresa ou administrador parcialmente criados.
- Rejeição de e-mails e placas duplicados.
- Bloqueio de operações administrativas para gestores.
- Proteção de endpoints contra acesso sem autenticação.
- Preservação de pelo menos um administrador.
- Alteração de senha somente com a senha atual correta.
- Cadastro, edição, consulta e exclusão de veículos.
- Fluxo completo entre as telas Angular, a API e o banco de dados.

Há 20 testes unitários passando para comandos e consultas de usuários, Argon2id, tratamento de erros, recuperação de senha e limitação de solicitações. Os testes usam mocks e não comprovam integração com PostgreSQL, SMTP ou autenticação HTTP. O teste inicial de contexto ainda depende do banco e não faz parte dessa contagem.

## Contribuição

Sugestões e relatos de problemas podem ser registrados nas [issues do projeto](https://github.com/FelipeSeiji/gestao-frotas/issues).

Para contribuir com código, crie uma branch a partir de `development`, descreva a mudança e sua validação e abra um pull request para essa mesma branch. Mantenha as contribuições alinhadas ao escopo da primeira versão.

## Licença

A licença de uso e distribuição ainda será definida em um arquivo `LICENSE`. O objetivo de distribuição para empresas não substitui a definição desses termos. Este repositório ainda não deve ser tratado como uma versão liberada para uso em produção.
