# PetAdota — Sistema Web de Adoção de Animais

[![CI](https://github.com/Cris-ss/pet-adota-sistema-web/actions/workflows/ci.yml/badge.svg)](https://github.com/Cris-ss/pet-adota-sistema-web/actions/workflows/ci.yml)

Aplicação web em **Java 17 + Spring Boot** para cadastro e gestão de animais disponíveis para adoção.
O sistema expõe tanto uma **API REST** quanto uma **interface web** (renderizada com Thymeleaf) para
realizar o CRUD completo de animais, com validação de dados e tratamento centralizado de erros.

> Artefato Maven: `com.sistematiza:pet-sistematiza` · Pacote base: `com.sistematiza.pet_sistematiza`

---

## Índice

- [O que o sistema faz](#o-que-o-sistema-faz)
- [Tecnologias utilizadas](#tecnologias-utilizadas)
- [Arquitetura e estrutura do projeto](#arquitetura-e-estrutura-do-projeto)
- [Entidades / Modelos](#entidades--modelos)
- [Endpoints](#endpoints)
  - [API REST (`/api/animais`)](#api-rest-apianimais)
  - [Interface Web (`/web/animais`)](#interface-web-webanimais)
- [Tratamento de erros](#tratamento-de-erros)
- [Como rodar localmente (com H2)](#como-rodar-localmente-com-h2)
- [Banco de dados H2](#banco-de-dados-h2)
- [Testes](#testes)
- [Observações e limitações conhecidas](#observações-e-limitações-conhecidas)

---

## O que o sistema faz

O PetAdota gerencia um catálogo de animais para adoção. Para cada animal é possível:

- **Cadastrar** um novo animal (nome, tipo, idade, raça, status de adoção, URL de imagem e descrição);
- **Listar** todos os animais cadastrados (em formato de cards ou em tabela detalhada);
- **Visualizar os detalhes** de um animal específico;
- **Editar** os dados de um animal;
- **Excluir** um animal do sistema.

Todas as operações estão disponíveis de duas formas:

| Camada | Finalidade | Formato |
|---|---|---|
| **API REST** (`/api/animais`) | Integração / consumo programático | JSON |
| **Web MVC** (`/web/animais`) | Uso pelo navegador | Páginas HTML (Thymeleaf) |

As regras de validação de campos são compartilhadas entre as duas camadas, pois estão declaradas
diretamente na entidade `Animal` via Bean Validation.

---

## Tecnologias utilizadas

| Categoria | Tecnologia | Versão |
|---|---|---|
| Linguagem | Java | 17 |
| Framework | Spring Boot | 3.5.0 |
| Web / REST | `spring-boot-starter-web` (Spring MVC) | — |
| Template engine | `spring-boot-starter-thymeleaf` | — |
| Persistência | `spring-boot-starter-data-jpa` (Hibernate) | — |
| Validação | `spring-boot-starter-validation` (Hibernate Validator / Jakarta Bean Validation) | — |
| Banco de dados | H2 Database (em memória) | runtime |
| Produtividade | Spring Boot DevTools | runtime |
| Testes | `spring-boot-starter-test` (JUnit 5, Spring Test) | test |
| Build | Maven (via Maven Wrapper) | 3.9.9 |

---

## Arquitetura e estrutura do projeto

O projeto segue uma arquitetura em camadas clássica do Spring (Controller → Service → Repository → Model):

```
src/main/java/com/sistematiza/pet_sistematiza/
├── PetSistematizaApplication.java        # Classe principal (@SpringBootApplication)
├── controller/
│   ├── AnimalController.java             # API REST (@RestController) - JSON
│   ├── AnimalWebController.java          # Interface web (@Controller) - Thymeleaf
│   └── RootController.java               # Redireciona "/" -> /web/animais/home
├── service/
│   └── AnimalService.java                # Regras de negócio / orquestração do CRUD
├── repository/
│   └── AnimalRepository.java             # Acesso a dados (Spring Data JPA)
├── model/
│   └── Animal.java                       # Entidade JPA + regras de validação
└── exception/
    ├── GlobalExceptionHandler.java       # Tratamento global de exceções (@ControllerAdvice)
    └── ResourceNotFoundException.java     # Exceção de recurso não encontrado (404)

src/main/resources/
├── application.properties                # Configuração (H2, JPA, console H2)
├── static/images/                        # logo.png, placeholder.jpg
└── templates/                            # Páginas Thymeleaf
    ├── home-animais.html                 # Home: animais em cards
    ├── animais.html                      # Lista detalhada em tabela
    ├── animal-detalhes.html              # Detalhes de um animal
    └── animal-form.html                  # Formulário de cadastro/edição

src/test/java/com/sistematiza/pet_sistematiza/
├── PetSistematizaApplicationTests.java   # Teste de carga do contexto Spring
└── controller/
    └── AnimalControllerTests.java        # Testes da API REST
```

**Responsabilidades:**

- **`AnimalController`** — camada REST. Recebe/retorna JSON, usa `@Valid` no corpo da requisição e
  devolve códigos HTTP apropriados (`201 Created`, `200 OK`, `204 No Content`).
- **`AnimalWebController`** — camada web. Popula o `Model`, trata o `BindingResult` de validação,
  usa `RedirectAttributes` para mensagens *flash* de sucesso/erro e retorna nomes de templates.
- **`RootController`** — mapeia a raiz `/` e redireciona para `/web/animais/home`.
- **`AnimalService`** — centraliza o CRUD: `cadastrarAnimal`, `listarTodosAnimais`,
  `buscarAnimalPorId` (lança `ResourceNotFoundException` se não existir), `atualizarAnimal`
  (copia campo a campo para a entidade existente) e `deletarAnimal` (valida existência antes de excluir).
- **`AnimalRepository`** — interface `JpaRepository<Animal, Long>`, sem métodos customizados.
- **`GlobalExceptionHandler`** — converte exceções em respostas padronizadas
  (ver [Tratamento de erros](#tratamento-de-erros)).

---

## Entidades / Modelos

### `Animal` (`@Entity`)

Tabela gerada automaticamente pelo Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

| Campo | Tipo | Restrições / Validação | Obrigatório |
|---|---|---|---|
| `id` | `Long` | `@Id`, `@GeneratedValue(strategy = IDENTITY)` | gerado |
| `nome` | `String` | `@NotBlank` — "O nome do animal é obrigatório." | ✅ |
| `tipo` | `String` | `@NotBlank` — "O tipo do animal é obrigatório (Ex: Cachorro, Gato)." | ✅ |
| `idade` | `Integer` | `@NotNull` + `@PositiveOrZero` — "A idade não pode ser negativa." | ✅ |
| `raca` | `String` | — | ❌ |
| `statusAdocao` | `String` | `@NotBlank` — "O status de adoção é obrigatório." | ✅ |
| `imagemUrl` | `String` | — (URL da foto do animal) | ❌ |
| `descricao` | `String` | — | ❌ |

No formulário web, `statusAdocao` é preenchido por um `<select>` com as opções
**Disponível**, **Em processo de adoção** e **Adotado**.

---

## Endpoints

Porta padrão: **`http://localhost:8080`**

### API REST (`/api/animais`)

Controlador: `AnimalController` — consome e produz **JSON**.

| Método | Rota | Descrição | Corpo (request) | Resposta |
|---|---|---|---|---|
| `POST` | `/api/animais` | Cadastra um novo animal | `Animal` (JSON) | `201 Created` + `Animal` criado |
| `GET` | `/api/animais` | Lista todos os animais | — | `200 OK` + `List<Animal>` |
| `GET` | `/api/animais/{id}` | Busca um animal por ID | — | `200 OK` + `Animal` / `404` se não existir |
| `PUT` | `/api/animais/{id}` | Atualiza um animal existente | `Animal` (JSON) | `200 OK` + `Animal` atualizado / `404` |
| `DELETE` | `/api/animais/{id}` | Remove um animal | — | `204 No Content` / `404` |

**Exemplos com `curl`:**

```bash
# Cadastrar
curl -X POST http://localhost:8080/api/animais \
  -H "Content-Type: application/json" \
  -d '{
        "nome": "Rex",
        "tipo": "Cachorro",
        "idade": 3,
        "raca": "Vira-lata",
        "statusAdocao": "Disponível",
        "imagemUrl": "https://exemplo.com/rex.jpg",
        "descricao": "Dócil e brincalhão."
      }'

# Listar todos
curl http://localhost:8080/api/animais

# Buscar por ID
curl http://localhost:8080/api/animais/1

# Atualizar
curl -X PUT http://localhost:8080/api/animais/1 \
  -H "Content-Type: application/json" \
  -d '{ "nome": "Rex", "tipo": "Cachorro", "idade": 4, "raca": "Vira-lata", "statusAdocao": "Adotado" }'

# Deletar
curl -X DELETE http://localhost:8080/api/animais/1
```

### Interface Web (`/web/animais`)

Controladores: `AnimalWebController` (rotas `/web/animais/**`) e `RootController` (raiz `/`) —
retornam páginas **HTML** renderizadas com Thymeleaf.

| Método | Rota | Descrição | Template |
|---|---|---|---|
| `GET` | `/` | Redireciona para `/web/animais/home` (`RootController`) | redireciona para `/web/animais/home` |
| `GET` | `/web/animais` | Lista detalhada dos animais (tabela) | `animais.html` |
| `GET` | `/web/animais/home` | Página principal com os animais em cards | `home-animais.html` |
| `GET` | `/web/animais/detalhes/{id}` | Detalhes de um animal | `animal-detalhes.html` |
| `GET` | `/web/animais/novo` | Formulário de cadastro (animal vazio) | `animal-form.html` |
| `POST` | `/web/animais/salvar` | Cria (se `id` nulo) ou atualiza um animal; revalida e reexibe o formulário em caso de erro | redireciona para `/web/animais/home` |
| `GET` | `/web/animais/editar/{id}` | Formulário preenchido para edição | `animal-form.html` |
| `GET` | `/web/animais/deletar/{id}` | Exclui o animal e redireciona | redireciona para `/web/animais` |

> Ponto de entrada no navegador: **`http://localhost:8080/`** (redireciona para
> `http://localhost:8080/web/animais/home`).

Mensagens de sucesso/erro são passadas como *flash attributes* (`mensagemSucesso` / `mensagemErro`)
e exibidas nas páginas após redirecionamentos.

---

## Tratamento de erros

`GlobalExceptionHandler` (`@ControllerAdvice`) padroniza as respostas de erro da API:

| Exceção | Status HTTP | Corpo da resposta |
|---|---|---|
| `ResourceNotFoundException` | `404 Not Found` | `{ timestamp, message, details }` |
| `MethodArgumentNotValidException` (falha de `@Valid`) | `400 Bad Request` | Mapa `{ campo: mensagem }` com os erros de validação |
| `Exception` (qualquer outra) | `500 Internal Server Error` | `{ timestamp, message, details }` |

Na camada web, erros de validação não redirecionam: o formulário é reexibido com as mensagens
ao lado de cada campo (`th:errors`).

---

## Como rodar localmente (com H2)

### Pré-requisitos

- **JDK 17+** instalado e no `PATH` (`java -version`).
- Não é necessário instalar Maven — o projeto inclui o **Maven Wrapper** (`mvnw` / `mvnw.cmd`).
- Não é necessário instalar banco de dados — o **H2 roda em memória**, embutido na aplicação.

### Passos

```bash
# 1. Clonar o repositório
git clone https://github.com/Cris-ss/pet-adota-sistema-web.git
cd pet-adota-sistema-web

# 2. (Opcional) Compilar e rodar os testes
./mvnw clean test          # Linux/macOS
mvnw.cmd clean test        # Windows

# 3. Subir a aplicação
./mvnw spring-boot:run     # Linux/macOS
mvnw.cmd spring-boot:run   # Windows
```

A aplicação sobe em **`http://localhost:8080`**.

Alternativamente, gere e execute o JAR:

```bash
./mvnw clean package
java -jar target/pet-sistematiza-0.0.1-SNAPSHOT.jar
```

### Acessos rápidos

| Recurso | URL |
|---|---|
| Raiz (redireciona para a home) | http://localhost:8080/ |
| Interface web (home) | http://localhost:8080/web/animais/home |
| Lista detalhada | http://localhost:8080/web/animais |
| API REST | http://localhost:8080/api/animais |
| Console do H2 | http://localhost:8080/h2-console |

---

## Banco de dados H2

Configuração em `src/main/resources/application.properties`:

| Propriedade | Valor |
|---|---|
| `spring.datasource.url` | `jdbc:h2:mem:petadotadb` |
| `spring.datasource.username` | `admin` |
| `spring.datasource.password` | *(vazio)* |
| `spring.jpa.hibernate.ddl-auto` | `update` (schema criado/atualizado automaticamente) |
| `spring.jpa.show-sql` | `true` (SQL logado no console) |
| `spring.h2.console.enabled` | `true` |
| `spring.h2.console.path` | `/h2-console` |

**Para acessar o console do H2** (`http://localhost:8080/h2-console`), use:

- **JDBC URL:** `jdbc:h2:mem:petadotadb`
- **User Name:** `admin`
- **Password:** *(deixe em branco)*

> Por ser um banco **em memória**, todos os dados são perdidos ao encerrar a aplicação.
> Não há carga inicial de dados (*seed*) — o sistema inicia sem nenhum animal cadastrado.

---

## Testes

```bash
./mvnw verify        # Linux/macOS
mvnw.cmd verify      # Windows
```

- **`AnimalControllerTests`**: percorre a API REST com MockMvc e H2 (cadastro, validação, busca, atualização,
  exclusão e `404` para animal inexistente).
- **`PetSistematizaApplicationTests`**: confirma que o contexto Spring sobe.

Os testes rodam no GitHub Actions a cada push na `main` e em cada pull request.

---

## Observações e limitações conhecidas

- **Sem persistência durável:** o H2 é *in-memory*; os dados não sobrevivem a um restart.
- **Sem autenticação/autorização:** todos os endpoints (inclusive exclusão) são públicos.
- **Exclusão via `GET`:** as rotas web `/web/animais/deletar/{id}` e `/web/animais/editar` usam `GET`
  (o navegador confirma via `confirm()` no JavaScript), o que não segue a semântica REST.
- **DevTools ativo:** o `spring-boot-devtools` está incluído — bom para desenvolvimento
  (reinício automático), remova para builds de produção se desejar.
