# Booknook — Reading Tracker (Entrega 2, full stack)

Biblioteca pessoal, lista de desejos e registro de leitura.
**Front-end:** HTML + CSS + JavaScript puros (ES modules), sem frameworks.
**Back-end:** Java 21 + Spring Boot 4.1 (Spring Web MVC, Spring Data JPA, Bean Validation) + banco H2 em arquivo.

## Membros da equipe
| Nome | Matrícula |
|------|-----------|
| Ana Flávia dos Santos Peixoto | 2026.2.08.001 |
| Giovane Cabral Pires Gonçalves | 2026.1.08.037 |
| Rafael Silva Barroso Csizmar de Oliveira | 2025.1.08.043 |
| Raphael Donizette da Silva Alves | 2026.1.08.046 |

## Vídeo da Entrega 2
_link do vídeo (YouTube não listado / Google Drive com acesso por link)_

## Como executar
Pré-requisito: **Java 21 ou mais novo** (desenvolvido e testado com Java 21). Não é preciso instalar Maven nem banco de dados.

1. Clone o repositório e entre na pasta:
   ```bash
   git clone https://github.com/Its-Anafla/Booknook.git
   cd Booknook
   ```
2. Rode com um único comando:
   - Linux / macOS: `./mvnw spring-boot:run`
   - Windows: `mvnw.cmd spring-boot:run`
3. Abra **http://localhost:8080**.

Na primeira execução o banco é criado em `./data/` (fora do Git) e o `seed.json` é carregado. Nas próximas execuções os dados ficam como o usuário deixou.
Para recomeçar do zero com IDs a partir de 1: pare a aplicação, apague a pasta `data/` e rode de novo.

**Console do H2 (opcional):** http://localhost:8080/h2-console — JDBC URL `jdbc:h2:file:./data/readingtracker`, usuário `sa`, senha vazia.

## Organização
```
pom.xml, mvnw, mvnw.cmd, .mvn/          projeto Maven + wrapper (só precisa de Java)
src/main/resources/
  application.properties                H2 em arquivo (./data/readingtracker), ddl-auto=update
  seed.json                             dados iniciais do professor
  static/                               front-end da Entrega 1 (servido pelo Spring em http://localhost:8080)
    js/store.js                         ÚNICO arquivo reescrito no front: agora chama a API com fetch
src/main/java/br/edu/unifal/booknook/
  web/          controllers (só HTTP: rotas, status, @Valid) — nenhuma regra de negócio
  service/      regras da Seção 4 (validação, 409 de duplicado/autor vinculado, cascata de leituras)
  repository/   interfaces JpaRepository (acesso a dados)
  domain/       entidades JPA: Country, Theme, Author, Book, Reading
  dto/          records de entrada/saída no formato do seed.json + Mapper (a API nunca expõe entidades)
  exception/    ApiErrorResponse + @RestControllerAdvice (formato único para 400, 404, 409)
  seed/         SeedService (lê seed.json com Jackson 3) e SeedRunner (CommandLineRunner)
```
Camadas: `controller → service → repository`. Os controllers só recebem a requisição e devolvem o DTO; toda regra está nos services.

### Persistência e seed
- H2 em arquivo (`jdbc:h2:file:./data/readingtracker`), então os dados sobrevivem a um restart. `data/` está no `.gitignore`.
- `SeedRunner` (um `CommandLineRunner`) chama `SeedService.loadSeed()` **só quando o banco está vazio**.
- O seed é lido com o `ObjectMapper` do Jackson 3 (`tools.jackson.databind`) para records Java. Os IDs do seed não são copiados: o banco gera os IDs, e um `Map<idDoSeed, entidadeSalva>` liga os registros. Ordem: países → temas → autores → livros → leituras.
- `POST /api/reset` usa o mesmo método: apaga tudo numa transação e carrega o seed de novo. **Depois de um reset os registros voltam com IDs novos e maiores** — isso é esperado; o front nunca usa IDs fixos.

## Checklist de requisitos
| ID | Requisito | Status |
|----|-----------|--------|
| FR-01 | Autores: CRUD; autor vinculado a livro não é excluído (409 com os títulos) | Implementado (front + API) |
| FR-02 | Livros: CRUD; autores e temas escolhidos dos existentes, novo tema na hora | Implementado (front + API) |
| FR-03 | Leituras: adicionar/editar/excluir; primeira leitura no formulário do livro; excluir livro apaga as leituras (confirmação com a quantidade) | Implementado (front + API) |
| FR-04 | Fluxo de status (ano obrigatório em Read, prioridade limpa ao sair de Want to read, limpar ano/nota com confirmação) | Implementado (front; servidor rejeita combinações inválidas) |
| FR-05 | Registro de leitura ordenável, "-" no fim, padrão ano desc + ID asc | Implementado |
| FR-06 | Validação no formulário com mensagem junto ao campo; dado inválido nunca é salvo | Implementado (front + servidor, 400 com erros por campo) |
| FR-07 | Seed no primeiro uso, mudanças persistem (agora no banco), Reset data com confirmação | Implementado (`POST /api/reset`) |
| FR-08 | Filtros combinados + busca parcial | Tentado — implementado (no front) |
| FR-09 | Wishlist por prioridade com "recomendado por" | Tentado — implementado |
| FR-12 | Estatísticas | Parcial: livros por ano, média geral, top 10 |
| FR-13 | Gráficos | Parcial: barras por ano e por mês (SVG próprio) |
| FR-18 | DTOs + tratamento global de erros (`@RestControllerAdvice`) | Tentado — implementado |
| FR-10, 11, 14, 15, 16, 17 | — | Não tentado |

## API REST
Base: `http://localhost:8080/api`. Corpo das requisições e respostas no mesmo formato do `seed.json` (livros referenciam autores e temas por `authorIds` / `themeIds`).

| Método | Caminho | Descrição | Sucesso |
|--------|---------|-----------|---------|
| GET | `/api/authors` | Lista autores | 200 |
| POST | `/api/authors` | Cria autor | 201 |
| GET | `/api/authors/{id}` | Um autor | 200 |
| PUT | `/api/authors/{id}` | Atualiza autor | 200 |
| DELETE | `/api/authors/{id}` | Exclui autor (409 se tiver livros) | 204 |
| GET | `/api/books` | Lista livros | 200 |
| POST | `/api/books` | Cria livro | 201 |
| GET | `/api/books/{id}` | Um livro | 200 |
| PUT | `/api/books/{id}` | Atualiza livro | 200 |
| DELETE | `/api/books/{id}` | Exclui livro **e suas leituras** | 204 |
| GET | `/api/books/{id}/readings` | Leituras de um livro | 200 |
| POST | `/api/books/{id}/readings` | Adiciona leitura ao livro | 201 |
| GET | `/api/readings` | Todas as leituras (registro de leitura) | 200 |
| GET | `/api/readings/{id}` | Uma leitura (extra) | 200 |
| PUT | `/api/readings/{id}` | Atualiza leitura | 200 |
| DELETE | `/api/readings/{id}` | Exclui leitura | 204 |
| GET | `/api/themes` | Lista temas | 200 |
| POST | `/api/themes` | Cria tema (409 se o nome já existe) | 201 |
| PUT | `/api/themes/{id}` | Renomeia tema (extra) | 200 |
| GET | `/api/countries` | Lista fixa de países | 200 |
| POST | `/api/reset` | Apaga tudo e recarrega o seed | 204 |

Códigos de erro: **400** (validação / JSON malformado), **404** (registro não existe), **409** (nome de autor ou tema duplicado; excluir autor vinculado a livros). Todos usam o mesmo corpo:
```json
{ "status": 400, "message": "Validation failed",
  "errors": [ { "field": "yearRead", "message": "Year read is required when status is Read" } ] }
```

### Exemplos

**Autores** — `POST /api/authors`
```json
{ "name": "Clarice Lispector", "countryId": 3, "birthDate": "1920-12-10", "deathDate": "1977-12-09" }
```
Resposta `201 Created`:
```json
{ "id": 102, "name": "Clarice Lispector", "countryId": 3, "birthDate": "1920-12-10", "deathDate": "1977-12-09" }
```
Se já existir um autor com esse nome (ignorando maiúsculas): `409` com `{"status":409,"message":"An author named \"Clarice Lispector\" already exists.","errors":[]}`.

`DELETE /api/authors/5` com livros vinculados → `409`:
```json
{ "status": 409, "message": "Author is linked to 1 book: Anna Karenina", "errors": [] }
```

**Livros** — `POST /api/books`
```json
{ "title": "Crime and Punishment", "authorIds": [4], "publicationYear": 1866,
  "form": "Novel", "mode": "Prose", "content": "Fiction", "themeIds": [23, 28] }
```
Resposta `201 Created`:
```json
{ "id": 144, "title": "Crime and Punishment", "authorIds": [4], "publicationYear": 1866,
  "form": "Novel", "mode": "Prose", "content": "Fiction", "themeIds": [23, 28] }
```
Com `"publicationYear": 0` → `400` com `{"field":"publicationYear","message":"There is no year 0. Use 1 for 1 AD or -1 for 1 BC."}`.

**Leituras** — `POST /api/books/144/readings`
```json
{ "status": "Read", "yearRead": 2026, "grade": 9.5, "recommendedBy": "Teco", "priority": null, "notes": null }
```
Resposta `201 Created`:
```json
{ "id": 144, "bookId": 144, "status": "Read", "yearRead": 2026, "monthRead": null, "grade": 9.5,
  "recommendedBy": "Teco", "priority": null, "notes": null }
```
`PUT /api/readings/144` com `{ "status": "Read", "grade": 9.3 }` → `400`:
```json
{ "status": 400, "message": "Validation failed", "errors": [
  { "field": "yearRead", "message": "Year read is required when status is Read" },
  { "field": "grade", "message": "Grade must be between 0.0 and 10.0 in steps of 0.5" } ] }
```

> Os IDs dos exemplos dependem do estado do banco; depois de um reset eles mudam.

## Decisões e pontos de atenção
- **Campo extra `monthRead`** (opcional, 1–12, só com status Read) em cada leitura, usado pelo gráfico por mês. O seed não tem mês; o servidor aceita e valida o campo, e as leituras do seed ficam com `null`.
- **Título único**: pedido da equipe (a Seção 4 não exige). Validado no front e no servidor, só quando o título é novo ou foi editado.
- **Ano de publicação x leituras**: ao editar um livro, o servidor também recusa um ano de publicação posterior ao ano de alguma leitura já registrada (regra "ano lido não antes da publicação").
- **Preferências visuais** (ordem da estante, decorações, capa, cor da lombada, coleção) continuam em `localStorage` (`rtui.prefs`, arquivo `js/prefs.js`). Não fazem parte do modelo de dados do enunciado (não estão no `seed.json`), são preferências de exibição do navegador. **Nenhum dado da aplicação (autores, livros, leituras, temas, países) fica mais no `localStorage`.**
- Todas as URLs do `store.js` são relativas (`/api/books`), então não há problema de CORS.

## Declaração de uso de IA
| Ferramenta | Utilizada para | Partes afetadas |
|------------|----------------|-----------------|
| **Gemini** | Depuração de erros de estilização (Entrega 1) | `src/main/resources/static/css/` |
| **Claude** | Revisão de código e auditoria de conformidade com o enunciado (Entrega 1) | Estrutura geral do front-end |
| **Claude** | Geração da primeira versão do back-end Spring Boot (entidades, repositórios, services, controllers, DTOs, tratamento de erros, carga do seed), reescrita do `store.js` para usar a API e rascunho deste README. O código foi revisado e testado pela equipe. | `pom.xml`, `src/main/java/**`, `application.properties`, `static/js/store.js`, `README.md` |
