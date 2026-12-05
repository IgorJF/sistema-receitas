# Acervo Culinário — Sistema de Receitas

Trabalho da disciplina de Banco de Dados. Aplicação web para organizar receitas:
cada usuário cadastra suas próprias receitas, monta livros de receitas e gerencia seus próprios cadastros auxiliares.

## Funcionalidades

- Cadastro e login de usuários (senhas criptografadas com BCrypt)
- **Livros de receitas**: criar, editar, excluir e adicionar/remover receitas
- **Receitas**: título, tipo de prato, tempo, rendimento, imagem, tags, descrição e modo de preparo passo a passo
- **Ingredientes da receita**: quantidade e unidade de medida de cada ingrediente
- **Ingredientes**: ingredientes padrão do sistema, e sendo possível o usuário criar seus próprios
- **Cadastros auxiliares** (tags, categorias de ingrediente, tipos de prato, unidades de medida):
  itens padrão do sistema (somente leitura) + itens próprios de cada usuário
- **Minha conta**: trocar a foto de perfil por URL ou upload do computador
- Avisos e confirmações ao excluir itens em uso

## Requisitos 

| Programa | Versão | Observação |
|---|---|---|
| **Java JDK** | 21 |
| **MySQL Server** | 8.x | Usuário `root` com senha `root` (ou ajuste o `application.properties`) |
| MySQL Workbench | qualquer | Opcional, só para rodar os scripts SQL com mais facilidade |

> **Não é preciso instalar o Maven**: o projeto já vem com o Maven Wrapper (`mvnw` / `mvnw.cmd`),
> que baixa tudo sozinho na primeira execução.

## Passo a passo para rodar o projeto

### 1. Criar o banco de dados

Rode os scripts da pasta `querys/` **nesta ordem**, no MySQL Workbench ou no terminal:

1. `create_database.sql` — cria o banco `sistema_receitas`
2. `create_tables.sql` — cria as tabelas
3. `inserts.sql` — insere os dados de exemplo (usuários, receitas, ingredientes etc.)

Pelo terminal:

```bash
mysql -u root -p < querys/create_database.sql
mysql -u root -p sistema_receitas < querys/create_tables.sql
mysql -u root -p sistema_receitas < querys/inserts.sql
```

### 2. Conexão com o banco

Arquivo `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/sistema_receitas
spring.datasource.username=root
spring.datasource.password=root
```

### 3. Rodar a aplicação

Na pasta do projeto (onde está o `pom.xml`):

**Windows (PowerShell ou CMD):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

**http://localhost:8080**

### 4. Entrar no sistema

Crie uma conta em **Criar nova conta** ou use um dos usuários de exemplo do `inserts.sql`, por exemplo:

- **E-mail:** `ana.silva1@email.com`
- **Senha:** `senha_001`

> As senhas do `inserts.sql` estão em texto puro. Ao iniciar, a aplicação criptografa
> automaticamente (BCrypt) as senhas que ainda não estão criptografadas.

## Como compilar / gerar o .jar

```powershell
# só compilar
.\mvnw.cmd compile

# gerar o .jar em target/ (os testes precisam do MySQL rodando; para pular: -DskipTests)
.\mvnw.cmd clean package -DskipTests

# rodar o .jar gerado
java -jar target/sistema-receitas-0.0.1-SNAPSHOT.jar
```

## Estrutura do projeto

```
sistema-receitas/
├── querys/                         Scripts SQL
│   ├── create_database.sql         Cria o banco
│   ├── create_tables.sql           Cria as tabelas (DDL)
│   └── inserts.sql                 Dados de exemplo
├── src/main/java/br/ufes/
│   ├── SistemaReceitasApplication.java   Classe principal (inicia o Spring Boot)
│   ├── controller/                 Controllers: recebem as requisições e escolhem a tela
│   ├── model/                      Um pacote por módulo (usuario, receita, livroreceita,
│   │   └── <modulo>/               ingrediente, tag, tipoprato, unidademedida, ...)
│   │       ├── I<X>Service.java    Interface do serviço (regras de negócio)
│   │       ├── <X>DTO.java         Objeto usado entre controller e telas
│   │       └── internal/
│   │           ├── <X>.java        Entidade JPA (mapeia a tabela)
│   │           └── <X>ServiceImpl.java   Implementação das regras e validações
│   └── repository/                 Interfaces Spring Data JPA (acesso ao banco)
├── src/main/resources/
│   ├── application.properties      Configuração (banco, upload)
│   ├── templates/                  Telas HTML (Thymeleaf), uma pasta por módulo
│   └── static/assets/css/          Estilos (home.css, acesso.css)
├── uploads/avatars/                Fotos de perfil enviadas (criada automaticamente)
├── pom.xml                         Dependências (Maven)
└── mvnw / mvnw.cmd                 Maven Wrapper
```

### Tecnologias

- **Java 21** + **Spring Boot 4** (Spring MVC, Spring Data JPA / Hibernate)
- **Thymeleaf** para as telas
- **MySQL 8**
- **Bootstrap 5** e **Bootstrap Icons** (via CDN)
- **BCrypt** (spring-security-crypto) para as senhas
- **HTML** 
- **CSS**
