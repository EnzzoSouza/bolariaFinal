# Bolaria – Sistema de Gestão de Pedidos e Clientes

**Autor:** Enzzo Arantes de Campos Souza (2024002757)
**Disciplina:** ECOT11A – Laboratório de Engenharia de Software I (UNIFEI) – Prof. Edvard

Aplicação desktop que ajuda uma bolaria local a organizar pedidos, agenda de produção e histórico de clientes.
O dono (**Administrador**) cadastra clientes, produtos e pedidos; os **Padeiros** acompanham a agenda e
atualizam o status de cada pedido (Pendente → Em produção → Finalizado → Entregue).

**Tecnologias:** Java 17+, Swing (`javax.swing`), JDBC, PostgreSQL, JUnit 5, Maven.

## Como executar

### Pré-requisitos
- JDK 17 ou superior
- Maven 3.9+
- Docker (para o banco PostgreSQL)

### Passo a passo
1. **Subir o banco de dados** (na pasta do projeto):
   ```bash
   docker compose up -d
   ```
   (em instalações antigas do Docker, use `docker-compose up -d`). O banco `bolaria` fica em `localhost:5432`
   com usuário e senha `bolaria`. Para usar outro banco, defina as variáveis de ambiente
   `BOLARIA_DB_URL`, `BOLARIA_DB_USER` e `BOLARIA_DB_PASSWORD`.

   > Se você já tinha rodado uma versão anterior deste projeto (antes da criptografia dos dados do
   > cliente), recrie o volume do banco com `docker compose down -v` antes de subir de novo — os
   > clientes cadastrados antes ficariam ilegíveis, misturados com os novos dados cifrados.
2. **Executar o sistema** – escolha uma das opções:
   - Pelo Maven: `mvn compile exec:java`
   - Gerando o jar: `mvn package` e depois `java -jar target/bolaria.jar`
   - Pelo VS Code: abra `src/main/java/br/unifei/bolaria/Main.java` e clique em *Run* (extensão *Extension Pack for Java*).

Na primeira execução as tabelas são criadas automaticamente, junto com os usuários iniciais e três produtos de exemplo.
Se o banco não estiver no ar, o sistema mostra uma mensagem de erro e fecha.

### Usuários iniciais
| Perfil | Nome | Senha | O que vê |
|---|---|---|---|
| Administrador | `admin` | `admin123` | Abas Agenda, Pedidos, Clientes e Produtos |
| Padeiro | `padeiro` | `padeiro123` | Somente a aba Agenda |

> Troque essas senhas antes de qualquer uso real.

### Criptografia dos dados do cliente (RNF07 / RE01)
O nome, o telefone e o endereço de cada cliente são cifrados (AES-256-GCM) antes de serem gravados no
banco. A chave vem da variável de ambiente `BOLARIA_CHAVE`; se ela não existir, uma chave fixa de
desenvolvimento é usada (**não é segura para dados reais**). Para rodar com uma chave própria:
```bash
export BOLARIA_CHAVE="uma-frase-secreta-apenas-sua"   # no Windows (PowerShell): $env:BOLARIA_CHAVE="..."
```
Defina a mesma chave sempre que rodar o sistema com o mesmo banco; se ela mudar, os dados já gravados
deixam de poder ser decifrados.

### Importar clientes de uma planilha Excel (RF10 / RNF11)
Na aba **Clientes**, o botão **Importar planilha...** lê um arquivo `.xlsx` cuja primeira linha tenha as
colunas **Nome**, **Telefone** e **Endereco** (em qualquer ordem, com ou sem acento). Cada linha seguinte
vira um cliente novo; linhas com algum desses campos vazio são rejeitadas, e ao final aparece quantas
linhas foram importadas e quantas foram rejeitadas (com o motivo de cada rejeição). A importação de
pedidos históricos da planilha não foi implementada nesta versão, por falta de um formato definido com
o cliente para o histórico de pedidos; fica como melhoria futura.

### Testes automatizados
```bash
mvn test
```
Testam as regras RN01 (cancelamento), RN02 (data), RN03 (sequência de status), o alerta de urgência (RNF05),
o hash de senhas, a criptografia dos dados do cliente (RNF07) e a importação de planilha (RF10 / RNF11),
usando repositórios em memória (não precisam do banco).

## Funcionalidades implementadas

| Nível do MVP | Funcionalidade | Requisitos |
|---|---|---|
| Básico | Tela de login com nome e senha e dois perfis de acesso | RF01, RNF06 |
| Básico | Janela principal e cadastro de pedido (status inicial Pendente) | RF04 |
| Intermediário | CRUD de clientes e produtos com persistência em PostgreSQL | RF02, RF03, RNF08 |
| Intermediário | Edição de pedido (bloqueada após entrar em produção) e cancelamento com confirmação | RF05, RF06, RNF04, RNF10 |
| Intermediário | Histórico do cliente (mais recente primeiro) e busca por nome | RF09 |
| Avançado | Agenda por dia, atualização automática (a cada 60 s) e controle de status em sequência | RF07, RF08, RNF12, RN03 |
| Avançado | Alerta visual (vermelho + aviso) para pedidos em produção com entrega em até 2 h | RNF05 |
| Avançado | Validação de campos obrigatórios (borda vermelha) e da data de retirada | RNF09, RN02 |
| Avançado | Importação de clientes de uma planilha Excel, com relatório de importados/rejeitados | RF10, RNF11 |
| Avançado | Dados pessoais do cliente (nome, telefone, endereço) cifrados no banco (AES-256-GCM) | RNF07, RE01 |

**Ainda não implementado:** importação de pedidos históricos da planilha (só os clientes são importados).
As senhas são guardadas como hash (PBKDF2 com sal); os dados do cliente, cifrados com AES-GCM — ver as
seções acima.

## Estrutura do projeto
```
src/main/java/br/unifei/bolaria/
  Main.java, Contexto.java   ponto de entrada e objetos compartilhados
  model/                     Cliente, Produto, Pedido, ItemPedido, Usuario e enums
  repository/                interfaces de acesso a dados
  repository/jdbc/           implementação com JDBC (PostgreSQL) e criação das tabelas
  service/                   regras de negócio (RN01–RN03), autenticação e importação de planilha
  security/                  hash de senhas e criptografia dos dados do cliente
  ui/                        janelas Swing (login, agenda, pedidos, clientes, produtos)
src/test/java/               testes JUnit
docker-compose.yml           banco PostgreSQL
```
