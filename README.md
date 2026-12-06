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

## Pré-requisitos para rodar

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
├── docs/                           Requisitos e matriz de rastreabilidade (.docx/.pdf)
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

## Documentação do projeto

- [Requisitos](docs/Requisitos.pdf) 
- [Matriz de Rastreabilidade](https://github.com/IgorJF/sistema-receitas/blob/main/docs/Matriz%20de%20Rastreabilidade.pdf)
- [Dicionaário de Dados](https://github.com/IgorJF/sistema-receitas/blob/main/docs/Dicion%C3%A1rio%20de%20dados.pdf)

## Referências

### Spring Boot e Spring Framework

- [Spring Initializr](https://start.spring.io/): geração do projeto inicial
- [Documentação de referência do Spring Boot](https://docs.spring.io/spring-boot/reference/)
- [Spring Boot: acesso a bancos SQL](https://docs.spring.io/spring-boot/reference/data/sql.html)
- [Spring Boot: lista de propriedades do application.properties](https://docs.spring.io/spring-boot/appendix/application-properties/index.html)
- [Guia: Accessing data with MySQL](https://spring.io/guides/gs/accessing-data-mysql)
- [Guia: Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content)
- [Spring Framework: container IoC e beans](https://docs.spring.io/spring-framework/reference/core/beans.html)
- [Spring Framework: anotação @Bean](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html)
- [Spring Framework: injeção de dependência](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)
- [Spring Web MVC (@Controller, @GetMapping, @PostMapping)](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Spring Framework: @Transactional](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)

### Persistência (JPA, Hibernate, Spring Data)

- [Jakarta Persistence 3.2 (especificação JPA)](https://jakarta.ee/specifications/persistence/3.2/)
- [Documentação de referência do Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/)
- [Spring Data JPA: consultas pelo nome do método (query methods)](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html)
- [Hibernate ORM: documentação](https://hibernate.org/orm/documentation/)
- [Hibernate ORM: guia do usuário](https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html)

### Banco de dados (MySQL)

- [MySQL 8.0 Reference Manual](https://dev.mysql.com/doc/refman/8.0/en/)
- [MySQL: CREATE TABLE](https://dev.mysql.com/doc/refman/8.0/en/create-table.html)
- [MySQL: restrições de chave estrangeira (FOREIGN KEY)](https://dev.mysql.com/doc/refman/8.0/en/create-table-foreign-keys.html)
- [MySQL Connector/J (driver JDBC)](https://dev.mysql.com/doc/connector-j/en/)
- [MySQL Workbench: manual](https://dev.mysql.com/doc/workbench/en/)
- [MySQL Workbench: criando uma conexão](https://dev.mysql.com/doc/workbench/en/wb-getting-started-tutorial-create-connection.html)

### Telas e front-end

- [Thymeleaf: documentação](https://www.thymeleaf.org/documentation.html)
- [Tutorial: Using Thymeleaf](https://www.thymeleaf.org/doc/tutorials/3.1/usingthymeleaf.html)
- [Tutorial: Thymeleaf + Spring](https://www.thymeleaf.org/doc/tutorials/3.1/thymeleafspring.html)
- [Bootstrap 5.3](https://getbootstrap.com/docs/5.3/getting-started/introduction/)
- [Bootstrap Icons](https://icons.getbootstrap.com/)
- [MDN: expressões regulares em JavaScript](https://developer.mozilla.org/pt-BR/docs/Web/JavaScript/Guide/Regular_expressions)

### Segurança e Java

- [Spring Security: armazenamento de senhas (BCrypt)](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html)
- [Java 21: API](https://docs.oracle.com/en/java/javase/21/docs/api/)
- [Java 21: java.util.regex.Pattern](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/regex/Pattern.html)
- [Apache Maven Wrapper](https://maven.apache.org/tools/wrapper/)

### Bibliografia da disciplina

- WAZLAWICK, Raul Sidnei. *Análise e Projeto de Sistemas de Informação Orientados a Objetos*. Capítulo 2 (requisitos).
- PUGA, Sandra; FRANÇA, Edson; GOYA, Milton. *Banco de Dados: Implementação em SQL, PL/SQL e Oracle 11g*. Capítulo 6 (dicionário de dados).

## Requisitos do sistema

Requisitos formatados conforme Wazlawick (Cap. 2). Os requisitos funcionais são **evidentes** (executados com conhecimento do usuário) ou **ocultos** (executados pelo sistema sem conhecimento explícito do usuário). Cada um traz seus requisitos não funcionais, com categoria e classificação **Permanente** (obrigatório) ou **Desejável**.

Versão formatada: [docs/Requisitos.pdf](docs/Requisitos.pdf) · Matriz de rastreabilidade: [docs/Matriz_Rastreabilidade.pdf](docs/Matriz_Rastreabilidade.pdf)

### Requisitos funcionais

| Código | Requisito | Tipo |
|---|---|---|
| [RF01](#rf01--cadastrar-usuário) | Cadastrar usuário | Evidente |
| [RF02](#rf02--autenticar-usuário) | Autenticar usuário | Evidente |
| [RF03](#rf03--gerenciar-conta-do-usuário) | Gerenciar conta do usuário | Evidente |
| [RF04](#rf04--manter-livros-de-receitas) | Manter livros de receitas | Evidente |
| [RF05](#rf05--vincular-receitas-a-livros) | Vincular receitas a livros | Evidente |
| [RF06](#rf06--manter-receitas) | Manter receitas | Evidente |
| [RF07](#rf07--manter-ingredientes-da-receita) | Manter ingredientes da receita | Evidente |
| [RF08](#rf08--manter-ingredientes) | Manter ingredientes | Evidente |
| [RF09](#rf09--manter-categorias-de-ingrediente) | Manter categorias de ingrediente | Evidente |
| [RF10](#rf10--manter-unidades-de-medida) | Manter unidades de medida | Evidente |
| [RF11](#rf11--manter-tipos-de-prato) | Manter tipos de prato | Evidente |
| [RF12](#rf12--manter-tags) | Manter tags | Evidente |
| [RF13](#rf13--pesquisar-e-filtrar-registros) | Pesquisar e filtrar registros | Evidente |
| [RF14](#rf14--consultar-detalhes) | Consultar detalhes | Evidente |
| [RF15](#rf15--exibir-tela-inicial) | Exibir tela inicial | Evidente |
| [RF16](#rf16--registrar-datas-automaticamente) | Registrar datas automaticamente | Oculto |
| [RF17](#rf17--remover-vínculos-em-cascata) | Remover vínculos em cascata | Oculto |
| [RF18](#rf18--criptografar-senhas-existentes) | Criptografar senhas existentes | Oculto |

#### RF01 – Cadastrar usuário

**Oculto:** ( )  
**Descrição:** O visitante deverá ser capaz de criar uma conta no sistema informando nome, e-mail e senha. A data de cadastro é registrada automaticamente.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF1.1 – E-mail único | Não pode existir mais de um usuário com o mesmo e-mail. | Integridade |  | X |
| RNF1.2 – Senha criptografada | A senha deve ser armazenada criptografada com BCrypt, nunca em texto puro. | Segurança |  | X |

#### RF02 – Autenticar usuário

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de entrar no sistema (login) informando e-mail e senha, e de sair (logout). Após a autenticação, o usuário é direcionado à tela inicial.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF2.1 – Controle de acesso | Todas as telas, exceto login e cadastro, só podem ser acessadas por usuário autenticado; caso contrário, o sistema redireciona para o login. | Segurança |  | X |
| RNF2.2 – Sessão | O usuário autenticado é mantido em sessão HTTP até o logout. | Implementação |  | X |

#### RF03 – Gerenciar conta do usuário

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de consultar os dados da sua conta e de definir, trocar ou remover sua foto de perfil, informando uma URL ou enviando uma imagem do computador.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF3.1 – Formato da imagem | Somente arquivos JPG, PNG ou WEBP de até 2 MB são aceitos. | Interface |  | X |
| RNF3.2 – Tamanho da URL | A URL da foto deve ter no máximo 255 caracteres. | Integridade |  | X |

#### RF04 – Manter livros de receitas

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de cadastrar, consultar, alterar e excluir seus livros de receitas. Para o cadastro devem ser considerados os campos: nome, descrição e imagem de capa (URL). A data de criação é registrada automaticamente.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF4.1 – Campos obrigatórios | O nome do livro é obrigatório e deve ter no máximo 120 caracteres. | Integridade |  | X |
| RNF4.2 – Propriedade | Somente o dono do livro pode visualizá-lo, alterá-lo ou excluí-lo. | Segurança |  | X |
| RNF4.3 – Confirmação de exclusão | A exclusão de um livro exige confirmação do usuário; as receitas não são excluídas, apenas desvinculadas do livro. | Interface |  | X |

#### RF05 – Vincular receitas a livros

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de adicionar receitas a um livro de receitas e de removê-las do livro. Uma receita pode pertencer a vários livros e um livro pode conter várias receitas. Também deve ser possível criar uma nova receita diretamente a partir da tela do livro, já vinculada a ele.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF5.1 – Vínculo único | Uma mesma receita não pode ser adicionada duas vezes ao mesmo livro. | Integridade |  | X |
| RNF5.2 – Propriedade | O usuário só pode vincular suas próprias receitas aos seus próprios livros. | Segurança |  | X |

#### RF06 – Manter receitas

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de cadastrar, consultar, alterar e excluir suas receitas. Para o cadastro devem ser considerados os campos: título, tipo de prato, descrição, tempo médio de preparo (minutos), rendimento (quantidade e unidade, ex.: porções, pessoas), imagem (URL), tags e modo de preparo dividido em passos ordenados e numerados. O autor e a data de criação são registrados automaticamente.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF6.1 – Campos obrigatórios | Título (até 150 caracteres) e tipo de prato são obrigatórios. | Integridade |  | X |
| RNF6.2 – Valores válidos | Tempo de preparo e rendimento, quando informados, devem ser maiores que zero. | Integridade |  | X |
| RNF6.3 – Seleção de opções | Tipo de prato e tags são escolhidos entre itens cadastrados (padrão do sistema ou do próprio usuário), evitando redundância. | Interface |  | X |
| RNF6.4 – Cadastro rápido | Durante o cadastro da receita é possível criar um novo tipo de prato ou tag em uma janela modal, sem sair da tela. | Interface | X |  |
| RNF6.5 – Autoria | Somente o autor pode visualizar, alterar ou excluir a receita. | Segurança |  | X |

#### RF07 – Manter ingredientes da receita

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de adicionar ingredientes a uma receita, informando ingrediente, quantidade e unidade de medida, bem como alterar a quantidade/unidade e remover ingredientes da receita.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF7.1 – Quantidade válida | A quantidade é obrigatória, deve ser maior que zero e ter no máximo 2 casas decimais. | Integridade |  | X |
| RNF7.2 – Unidade obrigatória | Toda quantidade deve estar vinculada a uma unidade de medida cadastrada. | Integridade |  | X |
| RNF7.3 – Sem repetição | Um mesmo ingrediente não pode ser adicionado duas vezes à mesma receita. | Integridade |  | X |

#### RF08 – Manter ingredientes

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de cadastrar, consultar, alterar e excluir ingredientes próprios, informando nome e categoria. Os ingredientes padrão do sistema ficam disponíveis a todos os usuários somente para consulta.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF8.1 – Campos obrigatórios | Nome (até 100 caracteres) e categoria são obrigatórios. | Integridade |  | X |
| RNF8.2 – Sem duplicidade | Não é permitido cadastrar ingrediente com o mesmo nome de um ingrediente padrão. | Integridade |  | X |
| RNF8.3 – Exclusão bloqueada | Não é possível excluir um ingrediente utilizado em alguma receita; o sistema informa em quantas receitas ele é usado. | Integridade |  | X |

#### RF09 – Manter categorias de ingrediente

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de cadastrar, consultar, alterar e excluir categorias de ingrediente próprias (ex.: grãos, legumes, carnes, laticínios), informando o nome.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF9.1 – Nome único | O nome é obrigatório (até 60 caracteres) e não pode repetir para o mesmo usuário nem coincidir com uma categoria padrão. | Integridade |  | X |
| RNF9.2 – Itens padrão | Categorias padrão do sistema não podem ser alteradas nem excluídas. | Segurança |  | X |
| RNF9.3 – Exclusão bloqueada | Não é possível excluir uma categoria que possua ingredientes vinculados. | Integridade |  | X |

#### RF10 – Manter unidades de medida

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de cadastrar, consultar, alterar e excluir unidades de medida próprias, informando nome e sigla (ex.: xícara/xíc, grama/g, mililitro/mL).

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF10.1 – Sigla única | Nome (até 40 caracteres) e sigla (até 15 caracteres) são obrigatórios; a sigla não pode repetir para o mesmo usuário nem coincidir com uma unidade padrão. | Integridade |  | X |
| RNF10.2 – Itens padrão | Unidades padrão do sistema não podem ser alteradas nem excluídas. | Segurança |  | X |
| RNF10.3 – Exclusão bloqueada | Não é possível excluir uma unidade usada em ingredientes de receitas. | Integridade |  | X |

#### RF11 – Manter tipos de prato

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de cadastrar, consultar, alterar e excluir tipos de prato próprios (ex.: entrada, prato principal, sobremesa, petisco), informando o nome.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF11.1 – Nome único | O nome é obrigatório (até 60 caracteres) e não pode repetir para o mesmo usuário nem coincidir com um tipo padrão. | Integridade |  | X |
| RNF11.2 – Itens padrão | Tipos de prato padrão do sistema não podem ser alterados nem excluídos. | Segurança |  | X |
| RNF11.3 – Exclusão bloqueada | Não é possível excluir um tipo de prato utilizado por alguma receita. | Integridade |  | X |

#### RF12 – Manter tags

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de cadastrar, consultar, alterar e excluir tags próprias (ex.: sem glúten, sem lactose, apimentado, vegano), informando o nome.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF12.1 – Nome único | O nome é obrigatório (até 50 caracteres) e não pode repetir para o mesmo usuário nem coincidir com uma tag padrão. | Integridade |  | X |
| RNF12.2 – Itens padrão | Tags padrão do sistema não podem ser alteradas nem excluídas. | Segurança |  | X |
| RNF12.3 – Aviso de uso | Ao excluir uma tag usada em receitas, o sistema avisa quantas receitas serão afetadas e pede confirmação; os vínculos são removidos. | Interface |  | X |

#### RF13 – Pesquisar e filtrar registros

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de pesquisar receitas pelo título e filtrá-las por tipo de prato e por tag; pesquisar livros pelo nome; e pesquisar ingredientes pelo nome e filtrá-los por categoria.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF13.1 – Resposta imediata | Os filtros são aplicados na própria tela, sem recarregar a página. | Eficiência | X |  |

#### RF14 – Consultar detalhes

**Oculto:** ( )  
**Descrição:** O usuário deverá ser capaz de visualizar os detalhes de uma receita (dados gerais, ingredientes com quantidades e unidades, passos do modo de preparo, tags e livros em que está) e de um livro (dados e receitas vinculadas).

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF14.1 – Propriedade | Somente registros do próprio usuário podem ser visualizados. | Segurança |  | X |

#### RF15 – Exibir tela inicial

**Oculto:** ( )  
**Descrição:** Após o login, o sistema deverá exibir uma tela inicial com um resumo dos livros, receitas e ingredientes do usuário, com atalhos para as áreas de Livros, Receitas e Cadastros auxiliares.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF15.1 – Navegação | O menu deve dar acesso às áreas Início, Livros, Receitas, Cadastros e Minha conta. | Interface |  | X |

#### RF16 – Registrar datas automaticamente

**Oculto:** (X)  
**Descrição:** O sistema deverá registrar automaticamente a data/hora de cadastro do usuário, a data/hora de criação da receita e a data de criação do livro, sem intervenção do usuário.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF16.1 – Valor padrão | As datas são preenchidas pelo banco (DEFAULT CURRENT_TIMESTAMP / CURRENT_DATE) e não podem ser alteradas posteriormente. | Implementação |  | X |

#### RF17 – Remover vínculos em cascata

**Oculto:** (X)  
**Descrição:** Ao excluir uma receita, o sistema deverá remover automaticamente seus ingredientes, tags e vínculos com livros; ao excluir um livro, deverá remover seus vínculos com receitas; ao excluir uma tag, seus vínculos com receitas.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF17.1 – Integridade referencial | Implementado por chaves estrangeiras com ON DELETE CASCADE. | Integridade |  | X |

#### RF18 – Criptografar senhas existentes

**Oculto:** (X)  
**Descrição:** Ao iniciar, o sistema deverá identificar senhas armazenadas em texto puro (ex.: carga inicial de dados) e criptografá-las automaticamente com BCrypt.

| Requisito não funcional | Restrição | Categoria | Desejável | Permanente |
|---|---|---|:-:|:-:|
| RNF18.1 – Segurança de senhas | Nenhuma senha pode permanecer em texto puro após a inicialização. | Segurança |  | X |

### Requisitos não funcionais gerais

| Requisito | Restrição | Categoria |
|---|---|---|
| RNF01 – Plataforma | Aplicação web acessível por navegador, desenvolvida em Java 21 com Spring Boot e Thymeleaf. | Implementação |
| RNF02 – SGBD | Os dados são persistidos em banco relacional MySQL 8. | Implementação |
| RNF03 – Interface responsiva | As telas utilizam Bootstrap 5 e adaptam-se a diferentes tamanhos de tela. | Interface |
| RNF04 – Mensagens | Toda operação deve exibir mensagem de sucesso ou de erro clara ao usuário. | Interface |
| RNF05 – Transações | Operações de gravação são executadas em transações, garantindo consistência dos dados. | Tolerância a falhas |