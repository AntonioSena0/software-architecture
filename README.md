<div align="center">

# 🏛️ software-architecture

### Um laboratório prático de Arquitetura de Software com Java & Spring Boot

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-7-47A248?style=for-the-badge&logo=mongodb&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-cache-DC382D?style=for-the-badge&logo=redis&logoColor=white)
![Nginx](https://img.shields.io/badge/Nginx-load_balancer-009639?style=for-the-badge&logo=nginx&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)

*O mesmo problema (um catálogo de produtos), resolvido de várias formas, para que a única variável seja a **arquitetura**.*

</div>

---

## 📚 Sumário

- [A ideia do repositório](#-a-ideia-do-repositório)
- [Como rodar qualquer projeto](#-como-rodar-qualquer-projeto)
- [A trilha de aprendizado](#-a-trilha-de-aprendizado)
- [01 · Arquitetura em Camadas](#01--arquitetura-em-camadas-layered--n-tier)
- [02 · Clean Architecture](#02--clean-architecture)
- [03 · Arquitetura Hexagonal (Ports & Adapters)](#03--arquitetura-hexagonal-ports--adapters)
- [Clean vs Hexagonal: qual é a diferença, afinal?](#-clean-vs-hexagonal-qual-é-a-diferença-afinal)
- [04 · Server-Sent Events](#04--server-sent-events-sse)
- [05 + 06 · Monólito Modular + Transactional Outbox](#05--06--monólito-modular--transactional-outbox)
- [07 · Load Balancing (API Stateless + Nginx + Redis)](#07--load-balancing-api-stateless--nginx--redis)
- [08 · CQRS + Event Sourcing](#08--cqrs--event-sourcing-)
- [09 · Microsserviços + Broker + Saga](#09--microsserviços--broker-externo--saga-)
- [Qual arquitetura escolher?](#-qual-arquitetura-escolher)
- [Conceitos transversais (DDD, Value Objects, testes...)](#-conceitos-transversais)
- [Glossário rápido](#-glossário-rápido)

---

## 💡 A ideia do repositório

Todo projeto aqui resolve **o mesmo domínio**: um cadastro de **Produtos** (nome, descrição, preço, estoque e status `ACTIVE` / `INACTIVE` / `ARCHIVED`). No projeto 05+06, ele ganha também os **Pedidos**.

> **Analogia:** é como pedir para vários chefs prepararem **o mesmo prato** (ovo frito). O ovo é o mesmo, o fogão é o mesmo. O que muda é **a organização da cozinha**: um chef faz tudo sozinho, outro separa em estações, outro usa uma linha de montagem. Comparando as cozinhas, você enxerga o que cada organização ganha e perde.

Por isso o domínio é simples de propósito: **a complexidade que interessa é a estrutural**, não a regra de negócio.

> **Toda arquitetura é um trade-off.** Não existe a "melhor arquitetura", existe a que **custa menos para o seu problema**. Cada projeto resolve uma dor do anterior e, em troca, cobra um preço novo: mais classes, mais infraestrutura, mais coisas para monitorar. Por isso cada seção termina com os **gargalos e trade-offs** daquela abordagem.

### O que cada projeto adiciona

| # | Projeto | Ideia principal | Infra | Testes |
|:-:|---|---|---|:-:|
| 01 | [`layered-architecture`](./layered-architecture) | Separar por **responsabilidade técnica** | Postgres | — |
| 02 | [`clean-architecture`](./clean-architecture) | **Regra de dependência**: tudo aponta para o domínio | Postgres | alguns |
| 03 | [`hexagonal-architecture`](./hexagonal-architecture) | **Portas e adaptadores**: o núcleo não sabe quem o chama | Postgres | casos de uso |
| 04 | [`server-sent-events`](./server-sent-events) | Servidor **empurra** dados para o browser em tempo real | Postgres | — |
| 05+06 | [`modular-monolith`](./modular-monolith) | **Módulos** isolados conversando por **eventos** + **Outbox** | Postgres | services + listener + verificação de módulos |
| 07 | [`load-balanced-app`](./load-balanced-app) | **Escala horizontal**: N instâncias stateless atrás de um balanceador | Postgres + Redis + Nginx | casos de uso |
| 08 | [`cqrs-event-sourcing`](./cqrs-event-sourcing) | Separar **escrita** e **leitura**; estado = **sequência de eventos** | Postgres + MongoDB | em construção |
| 09 | *(planejado)* | **Microsserviços** com broker (Kafka/RabbitMQ) e **Saga** | Kafka/RabbitMQ | planejado |

> **Sobre os testes:** eles aparecem de forma **progressiva** de propósito. Os primeiros projetos focam na estrutura; a partir da Clean Architecture começam os testes unitários de casos de uso com Mockito — e você vai perceber que **quanto mais desacoplada a arquitetura, mais fácil é testar**. Esse é um dos argumentos centrais a favor dela.

---

## 🐳 Como rodar qualquer projeto

Todos os projetos seguem **o mesmo ritual**:

```bash
# 1. Entre na pasta do projeto
cd clean-architecture

# 2. Crie o seu .env a partir do exemplo (só na primeira vez)
cp .env.example .env

# 3. Suba tudo
docker compose up --build
```

É isso. O `Dockerfile` de cada projeto usa **multi-stage build**:

```mermaid
flowchart LR
    A["Estágio 1<br/>maven + JDK 21<br/>(compila e gera o .jar)"] -->|copia só o .jar| B["Estágio 2<br/>JRE 21 alpine<br/>(imagem final enxuta)"]
```

> **Analogia:** o estágio 1 é a **obra** (betoneira, andaime, ferramentas). O estágio 2 é a **casa entregue** — ninguém mora com a betoneira na sala. A imagem final só leva o necessário para rodar.

E o `docker-compose.yml` garante a ordem de subida com `healthcheck`: a aplicação **só sobe depois que o banco responde**, e o **Flyway** cria as tabelas na inicialização.

| Projeto | URL |
|---|---|
| Quase todos | `http://localhost:8080/api/v1/products` |
| `server-sent-events` | `http://localhost:8080` (abre uma página web ao vivo) |
| `load-balanced-app` | `http://localhost/api/v1/products` (porta **80**, via Nginx) |

> **Rode um projeto por vez.** Todos usam a porta `5432`, e quase todos a `8080` (o 07 usa a `80`). Antes de trocar de projeto: `docker compose down` (ou `docker compose down -v` para apagar também os dados do banco).

---

## 🗺️ A trilha de aprendizado

```mermaid
flowchart TD
    L["01 · Camadas<br/><i>organizar por função técnica</i>"] --> C["02 · Clean<br/><i>proteger o domínio</i>"]
    C --> H["03 · Hexagonal<br/><i>portas e adaptadores</i>"]
    L --> S["04 · SSE<br/><i>tempo real</i>"]
    H --> M["05+06 · Monólito Modular + Outbox<br/><i>módulos e eventos</i>"]
    C --> LB["07 · Load Balancing<br/><i>escala horizontal</i>"]
    M --> Q["08 · CQRS + Event Sourcing<br/><i>escrita ≠ leitura</i>"]
    M --> MS["09 · Microsserviços + Saga<br/><i>distribuído de verdade</i>"]
    Q --> MS

    style Q stroke-dasharray: 5 5
    style MS stroke-dasharray: 5 5
```

A linha de raciocínio é: **primeiro organizar o código** (01–03), **depois organizar a comunicação** (04–06), **depois escalar** (07), **depois repensar o dado** (08) e, por fim, **distribuir** (09).

---

## 01 · Arquitetura em Camadas (Layered / N-Tier)

[`layered-architecture`](./layered-architecture)

### A analogia: um restaurante tradicional

```
  Cliente
     │
 ┌───▼────────┐   Garçom: recebe o pedido, entrega o prato. Não cozinha.
 │ Controller │
 └───┬────────┘
 ┌───▼────────┐   Cozinheiro: aplica a receita (regras de negócio).
 │  Service   │
 └───┬────────┘
 ┌───▼────────┐   Despensa: guarda e busca ingredientes.
 │ Repository │
 └───┬────────┘
     ▼
  PostgreSQL
```

Cada camada **só conversa com a de baixo**. O garçom nunca vai na despensa; o cozinheiro nunca atende cliente.

### Estrutura

```
layered_architecture/
├── controller/   → recebe HTTP, valida entrada (@Valid), devolve ResponseEntity
├── service/      → regras de negócio (ex.: "não pode ter dois produtos com o mesmo nome")
├── repository/   → Spring Data JPA (ProductRepository extends JpaRepository)
├── entity/       → Product (@Entity) — o "modelo" É a tabela
├── dto/          → ProductRequest, ProductUpdateRequest, ProductResponse, ErrorResponse
├── mapper/       → converte Entity ⇄ DTO
├── exception/    → ProductNotFound, ProductAlreadyExists
└── config/       → ApplicationControllerAdvice (tratamento global de erros)
```

### Fluxo de uma requisição

```mermaid
sequenceDiagram
    participant Cliente
    participant Controller
    participant Service
    participant Repository
    participant DB as PostgreSQL

    Cliente->>Controller: POST /api/v1/products
    Controller->>Controller: @Valid ProductRequest
    Controller->>Service: create(request)
    Service->>Repository: existsByName(nome)
    Repository->>DB: SELECT
    Service->>Repository: save(Product)
    Repository->>DB: INSERT
    Service-->>Controller: ProductResponse (via Mapper)
    Controller-->>Cliente: 201 Created
```

### Endpoints

| Método | Rota | O que faz |
|---|---|---|
| `GET` | `/api/v1/products?page=0&size=20` | Lista paginada |
| `GET` | `/api/v1/products/{id}` | Busca por id |
| `POST` | `/api/v1/products` | Cria |
| `PATCH` | `/api/v1/products/{id}` | Atualiza parcialmente |
| `DELETE` | `/api/v1/products/{id}` | Remove |

### Gargalos e trade-offs

**Você ganha:** simplicidade. Todo dev Spring entende a estrutura no primeiro dia, e um CRUD fica pronto em poucas horas.

**Você paga:**

- **O banco manda no design.** `Product` é ao mesmo tempo entidade de negócio e tabela; uma mudança no schema atravessa todas as camadas.
- **Modelo anêmico.** A entidade só tem getters e setters, e a regra de negócio vira `if`s soltos no service. Com o tempo, o service vira uma "classe Deus" com centenas de linhas.
- **Acoplamento com a infraestrutura.** O service depende **diretamente** do JPA; trocar a persistência ou testar sem banco dói.
- **Organização por função técnica.** Uma feature nova mexe em `controller/`, `service/`, `repository/`, `dto/` e `mapper/` ao mesmo tempo. Em projetos grandes, cada pasta vira uma gaveta com dezenas de arquivos sem relação entre si.

> **Quando é a escolha certa:** CRUDs, protótipos, sistemas pequenos ou com pouca regra de negócio. Usar Clean ou Hexagonal aqui seria pagar o preço sem colher o benefício.

> **Pergunta:** *"Se amanhã o produto tiver que ser salvo num arquivo CSV em vez do Postgres, quantas classes eu preciso mexer?"* — Guarde essa pergunta, ela é respondida no projeto 02.

---

## 02 · Clean Architecture

[`clean-architecture`](./clean-architecture) · Proposta por **Robert C. Martin (Uncle Bob)**, 2012

### A analogia: uma cebola (ou um castelo medieval)

```mermaid
flowchart TB
    subgraph FW["Frameworks & Drivers — Spring, JPA, Postgres, HTTP"]
        subgraph IA["Interface Adapters — controllers, mappers, JPA adapters"]
            subgraph UC["Application — Use Cases"]
                subgraph EN["Domain — Entities, Value Objects, regras"]
                    X(("ProductModel"))
                end
            end
        end
    end
```

> **Castelo:** o **rei** (domínio) mora na torre central. Ele não sabe o nome dos guardas do portão nem que tipo de estrada leva ao castelo. Quem está fora conhece quem está dentro — **nunca o contrário**.

### A Regra de Ouro: *a Regra de Dependência*

> **As dependências de código-fonte só podem apontar para dentro.**

O domínio não importa nada de Spring, JPA ou HTTP. É Java puro. E aí vem a pergunta: *se o caso de uso precisa salvar no banco, mas não pode conhecer o banco... como?*

**Inversão de Dependência (o "D" do SOLID):** a camada de dentro **declara uma interface** do que precisa; a camada de fora **implementa**.

```mermaid
flowchart LR
    UC["CreateProductUseCaseImpl<br/>(application)"] -->|usa| P["«interface»<br/>ProductRepositoryPort<br/>(application)"]
    A["ProductRepositoryAdapter<br/>(infrastructure)"] -.->|implementa| P
    A -->|usa| J["SpringDataProductRepository<br/>(JPA)"]
```

Repare: a seta do adapter aponta **para dentro**. O caso de uso nunca sabe que existe JPA.

### Estrutura

```
clean_architecture/
├── domain/                      Java puro — zero framework
│   ├── entity/ProductModel      → entidade rica (createNew, updateDetails, archive...)
│   ├── valueobject/             → ProductId, Name, Price, Stock (se validam sozinhos)
│   ├── enums/ProductStatus
│   └── exception/               → BusinessRuleException, ProductNotFound...
│
├── application/                 Orquestra o domínio
│   ├── features/product/        → 1 interface + 1 impl por caso de uso
│   │                              (Create, Update, FindById, FindAll, Archive, Desarchive)
│   ├── interfaces/              → ProductRepositoryPort (o "contrato" com o mundo externo)
│   └── command/                 → UpdateProductCommand
│
├── infrastructure/persistence/  Detalhes de banco
│   ├── entity/ProductJpaEntity  → a TABELA (separada do modelo de domínio!)
│   ├── repository/              → SpringDataProductRepository
│   ├── adapter/                 → ProductRepositoryAdapter implements ProductRepositoryPort
│   └── mapper/                  → ProductJpaEntity ⇄ ProductModel
│
├── api/                         Detalhes de HTTP
│   ├── controller/  dto/  mapper/  exception/
│   └── version/ApiVersion + ApiEnvelope (resposta versionada)
│
└── config/BeanConfiguration     Monta os casos de uso "na mão" (@Bean)
```

> **Detalhe importante:** os casos de uso **não têm `@Service`**. Eles são instanciados no `BeanConfiguration`. Isso mantém a camada de aplicação **livre do Spring** — dá para testar com `new CreateProductUseCaseImpl(mock)` sem subir contexto nenhum.

### Value Objects: o domínio que se defende

```java
public record Name(String value) {
    public Name {
        if (value == null || value.isEmpty()) throw new IllegalArgumentException("Nome do produto inválido");
        value = value.trim().toLowerCase().replaceAll("\\s+", " ");
        if (value.length() < 2 || value.length() > 100) throw new IllegalArgumentException("...");
    }
}
```

> **Analogia:** um Value Object é como um **RG**. Você não "cria um RG inválido e valida depois" — o órgão emissor simplesmente **não emite**. Se existe um `Name`, ele **é** válido. Fim dos `if (nome != null && !nome.isBlank())` espalhados pelo código.

### Comparando com o projeto 01

| Pergunta | Camadas | Clean |
|---|---|---|
| Quem conhece o JPA? | Service, Entity | **Só** `infrastructure/` |
| Onde fica a regra "estoque 0 ⇒ INACTIVE"? | `if` no Service | Dentro do `ProductModel` |
| Trocar Postgres por CSV mexe em... | Service + Entity + Repository | **Só um novo Adapter** |
| Testar regra de negócio precisa de banco? | Normalmente sim | **Não** (mock da porta) |

> **Resposta à pergunta do projeto 01** (*"Se amanhã o produto tiver que ser salvo num arquivo CSV em vez do Postgres, quantas classes eu preciso mexer?"*): no projeto 01 você mexe em três classes (`Service`, `Entity` e `Repository`), porque o JPA está espalhado por elas. Aqui no projeto 02, só entra um novo adapter que implementa `ProductRepositoryPort` (e o registro no `BeanConfiguration`); domínio, casos de uso e controller não mudam.

### Endpoints (iguais em 02, 03 e 07)

| Método | Rota | O que faz |
|---|---|---|
| `GET` | `/api/v1/products` | Lista paginada (dentro de um `ApiEnvelope`) |
| `GET` | `/api/v1/products/{id}` | Busca por id |
| `POST` | `/api/v1/products` | Cria |
| `PATCH` | `/api/v1/products/{id}` | Atualiza (bloqueado se arquivado) |
| `PATCH` | `/api/v1/products/archive/{id}` | Arquiva (*soft delete*) |
| `PATCH` | `/api/v1/products/desarchive/{id}` | Desarquiva |

> **Experimente:** tente arquivar um produto e depois atualizá-lo. A resposta é `422`, e quem barrou foi o **domínio**, não o controller nem o banco. Agora abra um teste de caso de uso e repare que ele roda em milissegundos, sem Docker: o banco é só um `@Mock` da porta.

### Gargalos e trade-offs

**Você ganha:** um domínio que não depende de framework, regras testáveis sem banco e a liberdade de trocar a infraestrutura mexendo em um único lugar.

**Você paga:**

- **Mais classes para a mesma feature.** Um "criar produto" passa por DTO, mapper da API, comando, caso de uso, modelo de domínio, porta, adapter, mapper de persistência e entidade JPA. Para um CRUD simples, é muita cerimônia.
- **Mapeamento em todas as fronteiras.** O mesmo produto existe em três formatos (`ProductResponse`, `ProductModel`, `ProductJpaEntity`). Cada campo novo precisa ser adicionado em vários lugares, e cada tradução é um lugar a mais para errar.
- **Curva de aprendizado.** O time precisa concordar sobre o que é domínio, o que é aplicação e o que é infraestrutura. Sem esse acordo, a regra de dependência é quebrada aos poucos e sobra só a burocracia.
- **Concessões ao framework.** Na prática, é comum aceitar algo do Spring dentro do núcleo (como `Page`/`Pageable`) para não reinventar a roda. Cada concessão é um pequeno acoplamento escolhido de forma consciente.

> **Quando é a escolha certa:** domínios com regra de negócio de verdade, sistemas que vão viver muitos anos e times que valorizam testes rápidos.

---

## 03 · Arquitetura Hexagonal (Ports & Adapters)

[`hexagonal-architecture`](./hexagonal-architecture) · Proposta por **Alistair Cockburn**, 2005

### A analogia: o notebook e suas portas

Seu notebook tem **portas USB-C**. A porta é um **contrato** ("entrego 5V e dados nesse formato"). Nela você pode plugar um **carregador**, um **monitor**, um **pendrive**... cada um é um **adaptador**. O notebook **não muda** quando você troca o que está plugado.

```mermaid
flowchart LR
    subgraph Driving["Lado que DIRIGE (primário)"]
        REST["REST Controller"]
        TEST["Testes JUnit"]
        CLI["(poderia ser) CLI / gRPC / Fila"]
    end

    subgraph Core["NÚCLEO DA APLICAÇÃO"]
        IN["Portas de entrada<br/>CreateProductUseCase<br/>FindProductByIdUseCase..."]
        DOM["Domínio<br/>ProductModel + VOs"]
        OUT["Portas de saída<br/>ProductRepositoryPort"]
        IN --> DOM
        DOM --> OUT
    end

    subgraph Driven["Lado DIRIGIDO (secundário)"]
        JPA["JPA Adapter → Postgres"]
        MEM["(poderia ser) InMemory Adapter"]
    end

    REST --> IN
    TEST --> IN
    CLI -.-> IN
    OUT --> JPA
    OUT -.-> MEM
```

- **Portas de entrada (inbound / driving):** "o que a aplicação **sabe fazer**" → interfaces de caso de uso.
- **Portas de saída (outbound / driven):** "o que a aplicação **precisa** do mundo" → `ProductRepositoryPort`.
- **Adaptadores:** traduzem o mundo real (HTTP, SQL) para as portas.

> Repare que **os testes são só mais um adaptador de entrada**. Os testes de caso de uso deste projeto plugam um *mock* na porta de saída e exercitam o núcleo sem HTTP e sem banco.

### Estrutura

```
hexagonal_architecture/
└── product/                         ← organizado por FEATURE, não por camada
    ├── domain/                      model/ valueobject/ enums/ exception/
    ├── application/service/         → implementações dos casos de uso (o núcleo em ação)
    ├── ports/
    │   ├── inbound/                 → contratos de entrada (interfaces dos casos de uso) + command/
    │   └── outbound/                → ProductRepositoryPort
    ├── adapters/
    │   ├── inbound/                 → controller/ dto/ mapper/ version/
    │   ├── outbound/persistence/    → entity/ repository/ mapper/ (adapter JPA)
    │   └── exception/               → ControllerAdvice
    └── config/BeanConfiguration
```

> **Experimente:** imagine um novo adaptador de entrada, por exemplo um consumidor de fila que cria produtos. O que muda no núcleo? **Nada**: o adaptador chama a mesma porta `CreateProductUseCase` que o controller REST já chama.

### Gargalos e trade-offs

**Você ganha:** tudo o que a Clean entrega e, além disso, a organização **por feature** (`product/`), que escala melhor quando surgem outros contextos, como `order/` ou `customer/`.

**Você paga:**

- **Os mesmos custos da Clean:** muitas classes, mapeamento em cada fronteira e disciplina do time para não furar as portas.
- **Liberdade demais no núcleo.** A Hexagonal não diz como organizar o lado de dentro. Sem uma convenção do time, cada feature acaba organizada de um jeito diferente.
- **Portas de entrada que só repassam.** Quando o caso de uso é um simples "buscar por id", a interface e a implementação parecem burocracia. O ganho só aparece quando surge um segundo adaptador ou um teste que precisa dela.

---

## 🥊 Clean vs Hexagonal: qual é a diferença, afinal?

Essa é **a** pergunta de entrevista. A resposta honesta: **são primas muito próximas**. A Clean Architecture (2012) inclusive cita a Hexagonal (2005) como uma de suas inspirações. Ambas buscam **o mesmo objetivo**: *o domínio no centro, isolado de frameworks e infraestrutura*.

A diferença está **no modelo mental** que cada uma oferece:

```mermaid
flowchart LR
    subgraph Clean["Clean: pensa em CAMADAS CONCÊNTRICAS"]
        direction TB
        c1["Frameworks"] --> c2["Adapters"] --> c3["Use Cases"] --> c4["Entities"]
    end
    subgraph Hex["Hexagonal: pensa em DENTRO vs FORA"]
        direction LR
        h1["Adaptador<br/>de entrada"] --> h2["Porta"] --> h3(("Núcleo")) --> h4["Porta"] --> h5["Adaptador<br/>de saída"]
    end
```

| Critério | Clean Architecture | Hexagonal (Ports & Adapters) |
|---|---|---|
| **Autor / ano** | Robert C. Martin, 2012 | Alistair Cockburn, 2005 |
| **Metáfora** | Cebola: anéis concêntricos | Notebook: portas e plugues |
| **Pergunta central** | *"Em que camada isso mora?"* | *"Isso está dentro ou fora da aplicação?"* |
| **Quantas camadas?** | Prescreve ~4 (Entities, Use Cases, Interface Adapters, Frameworks) | Não prescreve camadas internas: só **núcleo** e **exterior** |
| **Interior do núcleo** | Separa explicitamente **Entities** (regras corporativas) de **Use Cases** (regras da aplicação) | O núcleo é uma "caixa"; como você organiza dentro é com você |
| **Ênfase** | Regra de Dependência + organização interna | **Simetria**: lado que *dirige* (UI, testes) vs lado *dirigido* (banco, e-mail) |
| **Vocabulário** | Entity, Use Case, Presenter, Gateway, Controller | Port, Adapter, Driving/Primary, Driven/Secondary |
| **Superpoder didático** | Mostrar **onde** cada regra deve morar | Mostrar que **qualquer coisa** pode dirigir a aplicação (HTTP, teste, fila) e que **qualquer infra** pode ser trocada |

> **Analogia final:**
> - A **Hexagonal** diz: *"o motor do carro não sabe se está num sedan ou numa picape — ele só expõe o eixo (porta) e alguém acopla a carroceria (adaptador)"*.
> - A **Clean** pega esse motor e ainda diz *como organizar as peças dentro dele*: pistões (entities) no centro, injeção (use cases) em volta, e assim por diante.
>
> Na prática: **uma Clean Architecture bem feita é uma Hexagonal com o interior mais detalhado.** Por isso, neste repositório, os projetos 02 e 03 têm o **mesmo comportamento** e estruturas parecidas — e é exatamente isso que torna a comparação didática: o que muda é **o vocabulário e o eixo de organização** (camadas técnicas no 02; feature `product/` com `ports/` e `adapters/` no 03).

---

## 04 · Server-Sent Events (SSE)

[`server-sent-events`](./server-sent-events) · Arquitetura em camadas + **comunicação em tempo real**

### A analogia: rádio vs telefone

| Técnica | Analogia | Como funciona |
|---|---|---|
| **Polling** | Criança no carro: *"já chegou? já chegou? já chegou?"* | Cliente pergunta a cada X segundos |
| **WebSocket** | **Telefone**: os dois falam e ouvem | Canal bidirecional |
| **SSE** | **Rádio**: a estação transmite, você só escuta | Servidor → cliente, sobre HTTP comum |

Para "avisar o browser que um produto foi criado/excluído", **não precisamos de telefone**, só de rádio. SSE é mais simples, usa HTTP puro, passa por proxies e tem **reconexão automática** embutida no `EventSource` do navegador.

### Como funciona

```mermaid
sequenceDiagram
    participant B1 as Browser A
    participant B2 as Browser B
    participant API as Spring (SseEmitter)
    participant DB as PostgreSQL

    B1->>API: GET /api/v1/products/stream (text/event-stream)
    B2->>API: GET /api/v1/products/stream
    Note over API: conexões ficam ABERTAS<br/>(máx. 100, controlado por Semaphore)

    B1->>API: POST /api/v1/products
    API->>DB: INSERT (transação)
    DB-->>API: COMMIT
    Note over API: @TransactionalEventListener(AFTER_COMMIT)<br/>+ @Async
    API-->>B1: event: product-created
    API-->>B2: event: product-created

    loop a cada 15s
        API-->>B1: : keep-alive
        API-->>B2: : keep-alive
    end
```

### Decisões de projeto

| Decisão | Por quê |
|---|---|
| `@TransactionalEventListener(phase = AFTER_COMMIT)` | Só avisa o browser **depois** que o dado foi gravado de verdade. Se der rollback, ninguém recebe um evento "fantasma". |
| `@Async` | O envio para N clientes não segura a thread da requisição HTTP. |
| `Semaphore(100)` | Cada conexão SSE é uma conexão aberta: limitar protege o servidor. |
| Heartbeat (`@Scheduled` 15s) | Proxies e load balancers derrubam conexões ociosas; o *keep-alive* mantém o canal vivo e detecta clientes mortos. |
| `id` em cada evento + `Last-Event-ID` | Permite **replay** do que o cliente perdeu enquanto estava desconectado. |
| Frontend com *exponential backoff* + *jitter* | Reconecta esperando 1s, 2s, 4s... até 30s, com um atraso aleatório para os clientes não voltarem todos no mesmo instante. |

> Abra **duas abas** em `http://localhost:8080`, crie um produto em uma e veja aparecer na outra.

### SSE vs WebSocket: unidirecional vs bidirecional

A diferença central é **quem pode falar pelo canal aberto**.

No **SSE** (rádio), o canal é **unidirecional**: só o servidor transmite. Quando o cliente quer agir, ele "liga para outro número", que no projeto é um `POST` ou `DELETE` HTTP comum.

```mermaid
sequenceDiagram
    participant C as Browser
    participant S as Servidor

    C->>S: GET /stream (abre o canal)
    S-->>C: event: product-created
    S-->>C: event: product-deleted
    Note over C,S: o canal só desce (servidor → cliente)
    C->>S: POST /products (requisição separada)
    S-->>C: event: product-created
```

No **WebSocket** (telefone), o canal é **bidirecional**: depois do *handshake*, cliente e servidor falam e ouvem pela **mesma conexão**, a qualquer momento.

```mermaid
sequenceDiagram
    participant C as Browser
    participant S as Servidor

    C->>S: GET /ws (Upgrade: websocket)
    S-->>C: 101 Switching Protocols
    C->>S: mensagem
    S-->>C: mensagem
    S-->>C: mensagem
    C->>S: mensagem
    Note over C,S: o mesmo canal sobe e desce
```

| | SSE | WebSocket |
|---|---|---|
| **Direção** | Unidirecional (servidor → cliente) | Bidirecional |
| **Protocolo** | HTTP comum (`text/event-stream`) | *Upgrade* para `ws://` / `wss://` |
| **Reconexão** | Nativa do `EventSource`, com `Last-Event-ID` | Manual: você implementa |
| **Formato** | Só texto (UTF-8) | Texto e binário |
| **Proxies e load balancers** | Funcionam como qualquer HTTP | Precisam aceitar o *upgrade* |
| **API no browser** | `EventSource` (poucas linhas) | `WebSocket` + protocolo de mensagens próprio |
| **Bom para** | Notificações, feeds, dashboards, progresso de tarefas | Chat, jogos, edição colaborativa, cursores ao vivo |

> **Regra prática:** se o cliente só precisa **ouvir**, use SSE. Se ele precisa **conversar** em tempo real com baixa latência nos dois sentidos, use WebSocket. Aqui o browser só escuta mudanças de produto, então o SSE resolve com menos peças.

### Gargalos e trade-offs

**Você ganha:** tempo real com HTTP puro, sem bibliotecas no browser, com reconexão e replay quase de graça.

**Você paga:**

- **Uma conexão aberta por cliente.** Cada aba ocupa memória e recursos do servidor o tempo todo, por isso existe o limite do `Semaphore`. Com milhares de clientes, isso vira o gargalo.
- **Histórico em memória.** O replay guarda só os últimos eventos e **se perde quando a aplicação reinicia**. Um cliente que ficou muito tempo fora precisa recarregar a lista inteira.
- **Estado preso a uma instância.** Os emitters vivem na memória de **uma** JVM. Com duas instâncias atrás de um load balancer (projeto 07), cada cliente só recebe os eventos da instância onde está conectado. Para escalar, é preciso um broker no meio (Redis Pub/Sub, Kafka).
- **Proxies e timeouts.** Intermediários derrubam conexões ociosas; o heartbeat mitiga, mas é mais uma peça para manter.
- **Tempestade de reconexões.** Quando o servidor volta de uma queda, todos os clientes tentam reconectar juntos. O *jitter* espalha essas tentativas, mas não elimina o pico.
- **Só um sentido.** Se amanhã o cliente precisar enviar dados contínuos (digitação ao vivo, posição do mouse), o SSE deixa de servir e a troca para WebSocket muda o contrato da aplicação.

---

## 05 + 06 · Monólito Modular + Transactional Outbox

[`modular-monolith`](./modular-monolith) · **Spring Modulith** · Os padrões 05 (Outbox) e 06 (Monólito Modular) vivem **no mesmo projeto**, porque o Spring Modulith entrega os dois juntos.

### A analogia: um prédio comercial

Um **monólito tradicional** é um *open space*: todo mundo ouve todo mundo, qualquer um pega o grampeador da mesa do outro.

Um **monólito modular** é um **prédio com salas**: cada empresa (módulo) tem sua sala trancada. Para falar com a vizinha você usa a **recepção** (API pública do módulo) ou deixa um **recado no quadro de avisos** (evento). Ninguém entra na sala do outro.

E **microsserviços** (projeto 09) seriam cada empresa **num prédio diferente**: mais isolamento, mas agora toda conversa precisa de telefone/correio (rede).

> O monólito modular é o **meio-termo saudável**: fronteiras claras como microsserviços, mas com um único deploy, um único banco e transações locais.

### Estrutura: o que é público e o que é `internal`

```
modular_monolith/
├── product/                          MÓDULO PRODUTO
│   ├── ProductManager.java           ← API pública (interface que outros módulos podem usar)
│   ├── ProductCreatedEvent.java      ← evento público
│   ├── ProductStatus.java            ← enum público
│   └── internal/                     ← ninguém de fora pode importar
│       ├── controller/ service/ repository/ entity/ dto/ mapper/ exception/ config/
│
└── order/                            MÓDULO PEDIDO
    ├── OrderCreatedEvent.java        ← evento público
    ├── OrderStatus.java              ← enum público
    └── internal/                     ← ninguém de fora pode importar
        ├── controller/ service/ repository/ entity/ dto/ mapper/ exception/ config/
        └── listener/ProductStockEventListener
```

O Spring Modulith **verifica essas fronteiras num teste**:

```java
ApplicationModules.of(ModularMonolithApplication.class).verify();
```

Se `order` importar algo de `product.internal`, **o build quebra**. A arquitetura deixa de ser um "combinado" e vira uma **regra executável**.

> Note também que a tabela `orders` tem `product_id` **sem foreign key** para `products`. É intencional: cada módulo é dono dos seus dados, como se já estivessem em bancos separados. Isso facilita uma futura extração para microsserviço.

### Fluxo de compra

```mermaid
sequenceDiagram
    participant C as Cliente
    participant O as order (OrderService)
    participant PM as product (ProductManager)
    participant DB as PostgreSQL
    participant R as event_publication (Outbox)
    participant L as ProductStockEventListener

    C->>O: POST /api/v1/orders/buy
    O->>PM: checkArchived(id), getStock(id), getProductPrice(id)
    Note over O,PM: chamada SÍNCRONA via API pública

    rect rgba(120, 170, 255, 0.15)
    Note over O,R: MESMA TRANSAÇÃO
    O->>DB: INSERT INTO orders
    O->>R: INSERT INTO event_publication (OrderCreatedEvent)
    end

    O-->>C: 200 OK (pedido criado)

    Note over L: após o COMMIT, assíncrono
    R->>L: OrderCreatedEvent
    L->>PM: decreaseStock(id, qtd)
    L->>R: marca evento como concluído
```

### O Transactional Outbox explicado

**O problema (dual write):** quero *salvar o pedido* **e** *avisar que o pedido foi criado*. São duas operações. E se o sistema cair **entre elas**?

```
Salvei o pedido → crash → nunca avisei → estoque nunca baixa
Avisei → crash → pedido não foi salvo → estoque baixou à toa
```

**A solução:** grave o **aviso** numa tabela (`outbox`) **na mesma transação** do dado. Ou os dois entram, ou nenhum entra. Um processo depois lê a tabela e entrega os avisos.

> **Analogia:** em vez de sair correndo para o correio logo após assinar o contrato (e talvez tropeçar no caminho), você coloca a carta na **caixa de saída da própria empresa** no mesmo momento em que arquiva o contrato. O carteiro passa depois e leva tudo que está lá. Se o carteiro faltar hoje, a carta **continua na caixa** e sai amanhã.

No Spring Modulith, isso é o **Event Publication Registry** (`spring-modulith-starter-jpa`):

| Peça | Papel no Outbox |
|---|---|
| Tabela `event_publication` | A "caixa de saída" |
| `@ApplicationModuleListener` | O "carteiro": roda **após o commit**, **assíncrono**, em **nova transação** |
| `completion_date` preenchida | "Carta entregue" |
| `republish-outstanding-events-on-restart` | Se a aplicação cair, ao reiniciar **reentrega** o que ficou pendente |

> **Experimente:** no `ProductStockEventListener` há um trecho comentado que lança uma exceção. Descomente, faça uma compra, veja o pedido criado mas o estoque **não** baixar, e o evento ficar **pendente** em `event_publication`. Comente de novo, reinicie, e veja o evento ser **reprocessado**. É o Outbox salvando o dia.

### Ponto de atenção didático: consistência eventual

O estoque é **verificado** no momento do pedido, mas só é **baixado depois**, de forma assíncrona. Entre uma coisa e outra, duas compras simultâneas podem passar pela verificação com o mesmo estoque. Esse é o preço da **consistência eventual**, e é exatamente o gancho para o **Saga Pattern** (projeto 09), onde aprendemos a **reservar** e a **compensar** (desfazer) passos.

### Endpoints

| Método | Rota | O que faz |
|---|---|---|
| `GET` | `/api/v1/products` | Lista paginada |
| `GET` | `/api/v1/products/{id}` | Busca por id |
| `POST` | `/api/v1/products` | Cria |
| `PATCH` | `/api/v1/products/{id}` | Atualiza |
| `PATCH` | `/api/v1/products/archive/{id}` | Arquiva |
| `PATCH` | `/api/v1/products/desarchive/{id}` | Desarquiva |
| `POST` | `/api/v1/orders/buy` | Cria um pedido e dispara o `OrderCreatedEvent` |

### Gargalos e trade-offs

**Você ganha:** fronteiras entre módulos verificadas por teste, comunicação por eventos sem perder mensagens e um caminho claro para extrair microsserviços, tudo isso ainda com **um único deploy**.

**Você paga:**

- **Consistência eventual.** O pedido é confirmado antes de o estoque baixar. Durante esse intervalo, o sistema mostra dados que ainda não "fecharam".
- **A tabela de outbox cresce.** Cada evento vira uma linha em `event_publication`. Sem uma rotina de limpeza dos eventos concluídos, a tabela incha e as consultas ficam lentas.
- **Entrega "pelo menos uma vez".** Se o listener falhar depois de baixar o estoque e antes de marcar o evento como concluído, o evento é reentregue. Por isso, os listeners precisam ser **idempotentes**: processar o mesmo evento duas vezes não pode baixar o estoque duas vezes.
- **Um banco e um deploy compartilhados.** Os módulos são isolados no código, mas não em tempo de execução. Um módulo lento ou uma query pesada afeta todos, e não dá para escalar só o módulo `order`.
- **Depuração mais difícil.** O fluxo deixa de ser uma pilha de chamadas e passa a ser "alguém publicou, alguém escutou depois". Logs com o id do pedido viram essenciais.

---

## 07 · Load Balancing (API Stateless + Nginx + Redis)

[`load-balanced-app`](./load-balanced-app) · Mesma base da **Clean Architecture**, agora **escalada horizontalmente**

### A analogia: os caixas do banco

Um único caixa atendendo uma fila enorme é um **gargalo**. Solução: **abrir mais caixas** (escala horizontal) e colocar um **organizador de fila** que manda cada cliente para o próximo caixa livre (load balancer).

Mas isso só funciona se **qualquer caixa puder atender qualquer cliente**. Se o caixa 1 guardar seu extrato *na gaveta dele*, você fica preso a ele. Por isso a API precisa ser **stateless**: nada de estado na memória da instância. O que precisa ser compartilhado vai para fora: dados no **Postgres**, cache no **Redis**.

```mermaid
flowchart LR
    U["Cliente<br/>localhost:80"] --> N["Nginx<br/>(round-robin)"]
    N --> A1["API Instance 1"]
    N --> A2["API Instance 2"]
    A1 --> R[("Redis<br/>cache compartilhado")]
    A2 --> R
    A1 --> P[("PostgreSQL")]
    A2 --> P
```

### Decisões de projeto

| Decisão | Por quê |
|---|---|
| `upstream` no Nginx com 2 servidores | Round-robin por padrão: requisição 1 → instância 1, requisição 2 → instância 2... |
| Cache no **Redis** e não em memória | Cache local (ex.: `ConcurrentHashMap`) ficaria **diferente em cada instância**. Redis é **um só** para todas. |
| `ProductRepositoryCacheDecorator` | **Padrão Decorator** + `@Primary`: embrulha o adapter JPA e adiciona cache **sem tocar no caso de uso nem no adapter**. Só foi possível porque existe uma **porta** (`ProductRepositoryPort`). A Clean Architecture pagando dividendos! |
| `@Cacheable` em `findById`, `@CacheEvict` em `save` | Leitura vai ao cache; escrita invalida para ninguém ver dado velho. |
| TTL de 60 min | Mesmo que algo escape da invalidação, o cache "se cura" sozinho. |
| `INSTANCE_NAME` por container | Identifica qual instância atendeu (útil para enxergar o balanceamento). |

> **Decorator, por analogia:** é a **capinha do celular**. O celular (adapter JPA) continua igual; a capinha (cache) adiciona proteção por fora. Pode tirar e pôr sem abrir o aparelho.

> **Experimente:** com tudo no ar, rode `docker compose stop api-instance-1` e continue fazendo requisições em `http://localhost/api/v1/products`. O Nginx passa a mandar tudo para a instância 2 e o cliente nem percebe. Depois, rode `docker compose exec redis redis-cli KEYS '*'` para ver as chaves que as duas instâncias compartilham.

### Gargalos e trade-offs

**Você ganha:** mais capacidade adicionando instâncias, tolerância à queda de uma delas e deploys sem tirar o sistema do ar (uma instância por vez).

**Você paga:**

- **O banco continua sendo um só.** Escalar a API não escala o Postgres. Se o gargalo for o banco, mais instâncias só aumentam a fila de conexões nele.
- **Mais infraestrutura para operar.** Nginx e Redis são peças novas que precisam de monitoramento, e o balanceador vira um **ponto único de falha** se rodar sozinho.
- **Cache traz dado velho e invalidação difícil.** Toda escrita precisa lembrar de atualizar ou invalidar o cache. Basta esquecer um caminho para o cliente ver um preço antigo até o TTL expirar.
- **Cache stampede.** Quando uma chave muito acessada expira, várias requisições caem no banco ao mesmo tempo para recalcular o mesmo valor.
- **Stateless é uma exigência, não um detalhe.** Sessão em memória, upload em disco local, `@Scheduled` e conexões SSE (projeto 04) passam a se comportar de forma diferente em cada instância. Um `@Scheduled` roda **duas vezes**, uma por instância.
- **Depuração distribuída.** Cada requisição pode cair numa instância diferente, então os logs precisam ser centralizados para reconstruir o que aconteceu.

---

## 08 · CQRS + Event Sourcing 🚧

[`cqrs-event-sourcing`](./cqrs-event-sourcing) · **Em construção** · PostgreSQL (escrita) + MongoDB (leitura)

### A analogia: o extrato bancário

Seu banco **não guarda** "saldo = R$ 350". Ele guarda **cada movimentação**:

```
+ 1000  depósito salário
-  500  aluguel
-  150  mercado
= 350   ← o saldo é CALCULADO somando a história
```

Isso é **Event Sourcing**: o estado não é salvo, ele é **derivado** de uma sequência **imutável** de fatos. Você ganha **auditoria total**, consegue responder *"qual era o estado no dia 10?"* e nunca perde informação.

E **CQRS** é perceber que **quem escreve** e **quem lê** têm necessidades diferentes:

> **Analogia:** a **redação** de um jornal (escrita) trabalha com rascunhos, revisões e regras editoriais. O **leitor** (leitura) quer a página pronta, diagramada. Ninguém imprime o rascunho para o leitor, e ninguém escreve direto na página impressa.

### Arquitetura planejada

```mermaid
flowchart LR
    U["Cliente"] -->|"POST / PATCH<br/>(Commands)"| CMD["Command Side<br/>valida regras no Aggregate"]
    U -->|"GET<br/>(Queries)"| QRY["Query Side"]

    CMD -->|"append-only<br/>ProductCreated, PriceChanged,<br/>StockDecreased, ProductArchived..."| ES[("PostgreSQL<br/>Event Store")]
    ES -->|eventos publicados| PROJ["Projector"]
    PROJ -->|"atualiza documento<br/>pronto para leitura"| RM[("MongoDB<br/>Read Model")]
    QRY --> RM
```

| Lado | Banco | Por quê |
|---|---|---|
| **Escrita (Event Store)** | PostgreSQL | Transações ACID e *unique constraint* `(aggregate_id, version)` garantem **concorrência otimista**: dois comandos simultâneos no mesmo produto não corrompem a sequência. |
| **Leitura (Read Model)** | MongoDB | Documentos já no formato da tela, sem JOIN, fáceis de reconstruir do zero (**replay** dos eventos). |

> Consequência: a leitura é **eventualmente consistente**. Logo após um `POST`, um `GET` pode ainda não ver a mudança por alguns milissegundos. Esse é o *trade-off* central do CQRS.

### Gargalos e trade-offs

**Você ganha:** histórico completo e auditável de tudo o que aconteceu, a resposta para "como estava no dia 10?", leituras rápidas no formato da tela e a possibilidade de criar novas visões a partir de eventos antigos.

**Você paga:**

- **Eventos são para sempre.** Um evento gravado não pode ser alterado. Se o formato de `PriceChanged` mudar, o código precisa continuar entendendo as versões antigas (**versionamento de eventos**).
- **Reconstruir o estado custa caro.** Um produto com milhares de eventos precisa reaplicar todos para chegar ao estado atual. A solução comum são **snapshots**, que são mais uma peça para manter.
- **Dois bancos para operar.** Postgres e MongoDB precisam de backup, monitoramento e conhecimento do time.
- **A projeção pode atrasar ou falhar.** Se o projector parar, o read model fica desatualizado e o usuário vê dados antigos. É preciso monitorar esse atraso e saber reconstruir as projeções do zero.
- **Perguntas novas são difíceis.** "Quais produtos custam mais de R$ 100?" exige uma projeção pronta para isso. No event store, não existe um `SELECT` simples sobre o estado atual.
- **Complexidade alta para um CRUD.** Na maioria dos sistemas, CQRS e Event Sourcing valem a pena só em partes específicas do domínio, como financeiro ou estoque, e não no sistema inteiro.

---

## 09 · Microsserviços + Broker Externo + Saga 🗺️

**Planejado.** A ideia é pegar os módulos `product` e `order` do projeto 05+06 e transformá-los em **serviços independentes**:

```mermaid
flowchart LR
    OS["order-service<br/>(DB próprio)"] -- "OrderCreated" --> K{{"Kafka / RabbitMQ"}}
    K -- "OrderCreated" --> PS["product-service<br/>(DB próprio)"]
    PS -- "StockReserved / StockRejected" --> K
    K -- "StockReserved / StockRejected" --> OS
```

- Os eventos internos do Spring Modulith viram mensagens num **broker real**.
- Cada serviço tem **o seu banco** (database per service).
- Como não existe mais transação única, entra o **Saga Pattern**: uma sequência de transações locais em que cada passo tem uma **ação de compensação** (ex.: `StockRejected` ⇒ cancelar pedido).

> **Saga por analogia:** montar uma viagem. Você compra a passagem, depois reserva o hotel. Se o hotel não tiver vaga, você **não** consegue dar "rollback" no mundo: você **cancela a passagem** (compensação). Saga é isso: *desfazer por ações, não por rollback*.

### Gargalos e trade-offs

**Você ganha:** deploy e escala independentes por serviço, falhas isoladas (o catálogo continua no ar se o serviço de pedidos cair) e times que trabalham sem pisar um no outro.

**Você paga:**

- **A rede entra em toda conversa.** O que antes era uma chamada de método agora pode demorar, falhar ou chegar duplicado. Timeouts, retries e idempotência passam a ser obrigatórios.
- **Não existe mais transação única.** Cada passo da Saga precisa de uma compensação, e cada compensação também pode falhar.
- **Consistência eventual em tudo.** Entre um passo e outro da Saga, o sistema fica num estado intermediário que o usuário pode ver (pedido "pendente").
- **Operação muito mais cara.** Vários deploys, vários bancos, um broker, observabilidade distribuída (tracing, logs centralizados, métricas) e alguém de plantão para tudo isso.
- **Fronteira errada custa caro.** Se o corte entre serviços estiver errado, toda mudança exige alterar e publicar vários serviços ao mesmo tempo: o pior dos dois mundos, um **monólito distribuído**.

> **Por isso o projeto 05+06 vem antes:** é bem mais barato descobrir as fronteiras certas num monólito modular e só depois extrair o que realmente precisa ser independente.

---

## ⚖️ Qual arquitetura escolher?

Cada passo da trilha resolve um problema e cobra um preço. A pergunta certa nunca é "qual é a melhor?", e sim **"qual dor eu tenho hoje, e quanto aceito pagar para resolvê-la?"**.

```mermaid
flowchart LR
    A["01 · Camadas"] --> B["02/03 · Clean / Hexagonal"]
    B --> C["05+06 · Monólito Modular"]
    C --> D["07 · Load Balancing"]
    D --> E["08 · CQRS + ES"]
    E --> F["09 · Microsserviços"]

    A -.- N1["menos peças<br/>mais acoplamento"]
    F -.- N2["mais isolamento<br/>mais custo de operação"]
```

| Se a sua dor é... | Considere | E aceite pagar com... |
|---|---|---|
| Entregar um CRUD rápido | **01 · Camadas** | Acoplamento ao banco e regras espalhadas |
| Regras de negócio complexas e testes lentos | **02 · Clean** ou **03 · Hexagonal** | Mais classes e mapeamentos |
| O browser precisa receber mudanças na hora | **04 · SSE** | Conexões abertas e estado em memória |
| Módulos que se misturam e um time que cresce | **05+06 · Monólito Modular** | Consistência eventual entre módulos |
| Não perder eventos entre "salvar" e "avisar" | **Outbox** | Uma tabela a mais e listeners idempotentes |
| Uma instância não aguenta a carga | **07 · Load Balancing** | Infraestrutura extra e invalidação de cache |
| Leitura e escrita com necessidades muito diferentes, ou auditoria total | **08 · CQRS + ES** | Dois bancos, projeções e versionamento de eventos |
| Times e partes do sistema que precisam de deploy e escala independentes | **09 · Microsserviços** | Rede, Sagas e um custo alto de operação |

> **Regra de bolso:** comece pelo mais simples que resolve o problema de hoje. Suba um degrau **quando a dor aparecer**, não por antecipação. Arquitetura demais é tão cara quanto arquitetura de menos.

---

## 🧩 Conceitos transversais

Ideias que aparecem em vários projetos e valem por si só:

### DDD (Domain-Driven Design), o que já aparece

| Conceito DDD | Onde ver | Ideia |
|---|---|---|
| **Entidade** | `ProductModel` (02, 03, 07) | Tem identidade (`ProductId`) e ciclo de vida |
| **Value Object** | `Name`, `Price`, `Stock`, `ProductId` | Definido pelo valor, imutável, se auto-valida |
| **Modelo rico** | `ProductModel.createNew`, `archive`, `updateDetails` | Regras vivem **no objeto**, não em `if`s de service |
| **Bounded Context** | módulos `product` e `order` (05+06) | Cada contexto com seu modelo e sua linguagem |
| **Domain Event** | `OrderCreatedEvent`, `ProductCreatedEvent` | Um fato que **aconteceu** no domínio (verbo no passado) |
| **Aggregate** | *(08)* | Fronteira de consistência que gera os eventos |

### Outros padrões presentes

| Padrão | Onde | Em uma frase |
|---|---|---|
| **DTO** | todos | O formato da API não é o formato do banco |
| **Mapper** | todos | Tradutor entre mundos (DTO ⇄ Domínio ⇄ JPA) |
| **Global Exception Handler** | todos (`@RestControllerAdvice`) | Um lugar só para transformar exceção em resposta HTTP |
| **Paginação** | todos | `max-page-size: 50` protege o banco de `?size=1000000` |
| **API Versioning + Envelope** | 02, 03, 07 | `/api/v1` + `ApiEnvelope` com metadados |
| **Soft delete** | 02, 03, 05+06, 07 | `archive` em vez de `DELETE` (preserva histórico) |
| **Migrations** | todos (Flyway) | O schema do banco é versionado como código |
| **Decorator** | 07 | Adiciona comportamento (cache) sem alterar a classe original |
| **Observer / Eventos** | 04, 05+06 | Quem publica não conhece quem escuta |

### A escada dos testes

```mermaid
flowchart LR
    T0["01 · 04<br/>só contextLoads"] --> T1["02<br/>alguns casos de uso<br/>(Mockito)"]
    T1 --> T2["03 · 07<br/>todos os casos de uso"]
    T2 --> T3["05+06<br/>services + listener<br/>+ verify() dos módulos"]
```

Padrão usado nos testes: **Arrange → Act → Assert**, `@ExtendWith(MockitoExtension.class)`, `@Mock` na **porta** e `@InjectMocks` no **caso de uso**, nomes descritivos com `@DisplayName` em português.

---

## 📖 Glossário rápido

| Termo | Definição curta |
|---|---|
| **Acoplamento** | Quanto uma parte do código depende de outra. Queremos **baixo**. |
| **Coesão** | Quanto as coisas dentro de um módulo "pertencem juntas". Queremos **alta**. |
| **Inversão de Dependência** | O módulo de alto nível define a interface; o de baixo nível a implementa. |
| **Porta** | Interface que define um contrato do núcleo com o exterior. |
| **Adaptador** | Implementação concreta que liga uma porta a uma tecnologia. |
| **Caso de uso** | Uma ação que o sistema oferece ("criar produto"). |
| **Stateless** | A instância não guarda estado entre requisições. |
| **Consistência eventual** | Os dados *ficarão* consistentes, mas não instantaneamente. |
| **Dual write** | Escrever em dois lugares sem transação comum, receita para inconsistência. |
| **Outbox** | Tabela de "mensagens a enviar", gravada na mesma transação do dado. |
| **Event Store** | Banco *append-only* que guarda eventos em vez de estado. |
| **Projeção** | Visão de leitura construída a partir dos eventos. |
| **Saga** | Transação distribuída feita de passos locais + compensações. |
| **Trade-off** | Ganhar algo em troca de pagar por outra coisa. Toda decisão de arquitetura é um. |
| **Gargalo** | O ponto que limita o sistema inteiro; melhorar qualquer outro lugar não adianta. |
| **Idempotência** | Executar a mesma operação duas vezes tem o mesmo efeito de executá-la uma vez. |
| **Unidirecional / Bidirecional** | Canal em que só um lado fala (SSE) / canal em que os dois falam (WebSocket). |
| **Cache stampede** | Muitas requisições recalculando ao mesmo tempo um valor que acabou de sair do cache. |
| **Jitter** | Atraso aleatório somado ao *backoff* para que os clientes não tentem todos no mesmo instante. |
| **Ponto único de falha** | Peça que, se cair, derruba o sistema inteiro. |
| **Monólito distribuído** | Microsserviços tão acoplados que precisam ser alterados e publicados juntos. |

---

<div align="center">

**Feito para aprender, ensinar e comparar.**

*Se algum desses projetos te ajudou a entender um conceito, a arquitetura cumpriu seu papel.*

</div>
