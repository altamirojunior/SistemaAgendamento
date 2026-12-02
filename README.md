# Sistema Integrado de Agendamento

Sistema desktop para organizar o atendimento ao cidadão em serviços públicos (Detran, Identidade, NAF, Procon e Assistência Social): cadastro do cidadão, agendamento em horário livre, emissão de senha e controle da fila do dia.

## Status do projeto

🚧 **Em desenvolvimento**: Projeto Integrador do curso Técnico em Desenvolvimento de Sistemas (Senac EAD).

## Objetivo do software

Acabar com as filas físicas desorganizadas e com o longo tempo de espera nas unidades de atendimento. O atendente marca o atendimento num horário livre, o cidadão recebe uma senha (ex.: `DET-001`) e é chamado por ela. A gerência mantém a lista de serviços e acompanha o movimento do dia.

## Funcionalidades (requisitos)

| Código | Funcionalidade |
|---|---|
| RF001 | Cadastro de cidadão; menor de 18 anos só com responsável maior de idade |
| RF002 | Consulta de subserviços de acordo com o serviço escolhido |
| RF003 | Agendamento em data e horário livres (sem dois agendamentos no mesmo horário) |
| RF004 | Geração e emissão da senha do atendimento |
| RF005 | Fila do dia: confirmar, concluir ou cancelar agendamentos |
| RF006 | Manutenção de serviços e subserviços (perfil Gerente) |
| RF007 | Login com perfil (Atendente ou Gerente) |

Requisitos não funcionais: integridade referencial no banco, agendamento gravado em transação, senhas guardadas como hash SHA-256 e telas acessíveis (contraste AA, atalhos de teclado e rótulos ligados aos campos).

## Tecnologias utilizadas

- **Java 17** com interface gráfica **Swing**
- **NetBeans** (projeto Ant)
- **MySQL 8** e **MySQL Workbench** (banco `si_agendamento`)
- **JDBC** com o driver MySQL Connector/J (`PreparedStatement`)
- **Git** e **GitHub** para versionamento

## Time de desenvolvedores

- Altamiro Mendes Júnior

## Como executar

1. No MySQL Workbench, execute o script `banco/si_agendamento.sql` (ele cria o banco com dados de teste).
2. Copie `db.properties.exemplo` para `db.properties` e coloque o usuário e a senha do seu MySQL. Esse arquivo não vai para o GitHub.
3. Abra a pasta do projeto no NetBeans e execute (a classe principal é `siagendamento.SistemaAgendamento`).
4. Entre com um dos usuários de teste: `maria` / `maria123` (Atendente) ou `joao` / `joao123` (Gerente).

## Etapas do Projeto Integrador

Cada etapa está marcada com uma tag no repositório (veja em *Tags*):

| Tag | Etapa | O que foi feito |
|---|---|---|
| `etapa1` | 1 | Documento de projeto revisado, diagrama de classes UML, classes do modelo e protótipo no `main()` |
| `etapa2` | 2 | Projeto de UX/UI: wireframes, mockups, fluxo de navegação, paleta de cores e acessibilidade |
| `etapa3` | 3 | Telas Swing com navegação e dados simulados |
| `etapa4` | 4 | Banco MySQL, conexão JDBC e DAOs definitivos |
| — | 5 | Repositório no GitHub e este README |

## Estrutura do projeto

```
banco/            script do banco de dados
docs/             documento de projeto, diagrama de classes e projeto de interfaces (UX/UI)
lib/              driver JDBC do MySQL
src/siagendamento/
    modelo/       classes do domínio (Servico, Subservico, Cidadao, Agendamento, Usuario)
    dao/          acesso ao banco (ConexaoFactory e um DAO por tabela)
    telas/        telas Swing (login, menu, cidadãos, agendamento, fila, serviços)
    util/         SenhaUtil (hash SHA-256)
```
