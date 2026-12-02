# 🎓 MatrículaUni – Sistema de Matrículas Universitárias 👨‍💻

> Sistema web que informatiza o processo de matrículas de uma universidade: a **secretaria** gerencia currículos, disciplinas, professores e alunos; os **alunos** se matriculam (4 obrigatórias + 2 optativas) durante os períodos de matrícula; os **professores** consultam os alunos de cada disciplina; e o **sistema de cobranças** é notificado a cada inscrição.

<!-- TODO: adicionar logo do projeto -->
<!-- ![Logo do Projeto](docs/img/logo.png) -->

---

## 🚧 Status do Projeto

![Versão](https://img.shields.io/badge/Vers%C3%A3o-v1.0.0-blue)
![Java](https://img.shields.io/badge/Java-25-007ec6?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.x-007ec6?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9.x-007ec6?logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-19-007ec6?logo=react&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-7-007ec6?logo=vite&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-007ec6?logo=mongodb&logoColor=white)

| Etapa | Entrega | Status |
| ----- | ------- | ------ |
| 1 | Modelo de Análise (Casos de Uso + Histórias de Usuário) | ✅ |
| 2 | Projeto Estrutural (Diagrama de Classes + projeto Spring Boot) | 🟡 |
| 3 | Autenticação (login para aluno, professor e secretaria) | 🟡 |
| 4 | Protótipo (React + Vite + MongoDB Atlas) | 🟡 |
| 5 | Correção dos diagramas conforme feedback em aula | ⬜ |

> 🟡 = código implementado, em validação/testes.

---

## 📚 Índice

- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Modelo de Análise](#-modelo-de-análise)
  - [Atores](#atores)
  - [Diagrama de Casos de Uso](#diagrama-de-casos-de-uso)
  - [Regras de Negócio](#regras-de-negócio)
  - [Histórias de Usuário](#histórias-de-usuário)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Diagrama de Classes](#diagrama-de-classes)
  - [Modelo de Dados (MongoDB)](#modelo-de-dados-mongodb)
  - [Endpoints da API](#endpoints-da-api)
- [Instalação e Execução](#-instalação-e-execução)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Histórico de Versões dos Modelos](#-histórico-de-versões-dos-modelos)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis

- 🌐 **Demo Online:** _<!-- TODO: link do deploy -->_
- 📖 **Endpoints da API:** veja a seção [Endpoints da API](#endpoints-da-api)
- 📐 **Diagramas UML:** [`/docs/uml`](docs/uml)

---

## 📝 Sobre o Projeto

Uma universidade pretende **informatizar seu processo de matrículas**. Hoje, o controle de quem cursa o quê em cada semestre é um problema operacional para a secretaria: é preciso respeitar limites de vagas, cancelar turmas sem demanda mínima e repassar as informações para a cobrança.

O **MatrículaUni** resolve isso centralizando o fluxo em um único sistema:

- **Contexto:** projeto acadêmico (Laboratório 03 – DIAW, Engenharia de Software, PUC Minas).
- **Problema:** matrículas controladas manualmente, sem validação automática de regras (limite de vagas, mínimo de alunos, limite de disciplinas por aluno) e sem integração com a cobrança.
- **Valor entregue:** o aluno se matricula e cancela sozinho durante o período aberto; a secretaria tem visão e controle do currículo; o professor consulta suas turmas; e a cobrança é notificada automaticamente.

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação obrigatória** (usuário e senha) para alunos, professores e secretaria, com controle de acesso por perfil.
- 🗂️ **Gestão acadêmica (secretaria):** CRUD de cursos, disciplinas, professores e alunos; geração do currículo de cada semestre.
- 📅 **Períodos de matrícula:** abertura e encerramento controlados pela secretaria.
- ✅ **Matrícula do aluno:** até **4 disciplinas obrigatórias** (1ª opção) e **2 optativas** (alternativas); cancelamento durante o período.
- 🚦 **Regras automáticas:** máximo de **60 alunos** por disciplina (inscrições encerradas ao atingir o limite) e mínimo de **3 alunos** para a disciplina ser ativada ao fim do período.
- 💳 **Notificação ao sistema de cobranças** após a inscrição do aluno no semestre.
- 👨‍🏫 **Consulta do professor:** lista de alunos matriculados em cada uma das suas disciplinas.

---

## 🧭 Modelo de Análise

### Atores

| Ator | Descrição |
| ---- | --------- |
| **Secretaria** | Gera o currículo de cada semestre e mantém disciplinas, professores, alunos, cursos e períodos de matrícula. |
| **Aluno** | Matricula-se e cancela matrículas durante o período de matrículas. |
| **Professor** | Consulta os alunos matriculados nas disciplinas que leciona. |
| **Sistema de Cobranças** _(ator externo/secundário)_ | Recebe a notificação de matrícula para cobrar o aluno pelas disciplinas do semestre. |

> Todos os atores humanos herdam do caso de uso **Autenticar (login)**.

### Diagrama de Casos de Uso

> Diagrama em Mermaid (renderizado pelo GitHub). A versão em UML formal (StarUML/draw.io) deve ser exportada para `docs/uml/casos-de-uso.png`.

```mermaid
flowchart LR
    SEC(["👤 Secretaria"])
    ALU(["👤 Aluno"])
    PROF(["👤 Professor"])
    COB(["💳 Sistema de Cobranças"])

    subgraph Sistema["Sistema de Matrículas"]
        UC00(("Autenticar<br/>(login)"))

        UC01(("Gerenciar cursos"))
        UC02(("Gerenciar disciplinas"))
        UC03(("Gerenciar professores"))
        UC04(("Gerenciar alunos"))
        UC05(("Gerar currículo<br/>do semestre"))
        UC06(("Gerenciar período<br/>de matrículas"))
        UC07(("Encerrar período e<br/>ativar/cancelar disciplinas"))

        UC08(("Consultar disciplinas<br/>disponíveis"))
        UC09(("Matricular-se em<br/>disciplina"))
        UC10(("Cancelar matrícula"))
        UC11(("Consultar minhas<br/>matrículas"))
        UC12(("Notificar sistema<br/>de cobranças"))

        UC13(("Consultar alunos<br/>por disciplina"))
    end

    SEC --- UC01 & UC02 & UC03 & UC04 & UC05 & UC06 & UC07
    ALU --- UC08 & UC09 & UC10 & UC11
    PROF --- UC13

    UC09 -. "«include»" .-> UC12
    UC12 --- COB

    SEC & ALU & PROF -. "«include»" .-> UC00
```

### Regras de Negócio

| ID | Regra |
| -- | ----- |
| **RN01** | Todo acesso ao sistema exige login (usuário e senha válidos). |
| **RN02** | Um curso possui nome, número de créditos e é composto por diversas disciplinas. |
| **RN03** | A secretaria gera o currículo (conjunto de disciplinas ofertadas) para cada semestre. |
| **RN04** | O aluno pode se matricular em **até 4 disciplinas obrigatórias** (1ª opção) e **até 2 optativas** (alternativas) por semestre. |
| **RN05** | Matrículas e cancelamentos só podem ser feitos **dentro de um período de matrículas aberto**. |
| **RN06** | O número máximo de alunos por disciplina é **60**; ao atingir esse número, as inscrições na disciplina são encerradas. |
| **RN07** | Ao fim do período de matrículas, a disciplina com **pelo menos 3 alunos** é **ATIVA** (ocorrerá no semestre seguinte); caso contrário, é **CANCELADA**. |
| **RN08** | Após o aluno se inscrever em um semestre, o **sistema de cobranças é notificado** para cobrar as disciplinas daquele semestre. |
| **RN09** | O professor só visualiza os alunos das **disciplinas que leciona**. |
| **RN10** | O aluno não pode se matricular duas vezes na mesma disciplina no mesmo semestre. |

> 📌 **Premissas adotadas** (pontos que a descrição não detalha): (a) a classificação obrigatória/optativa é registrada **na matrícula**, conforme a escolha do aluno; (b) o encerramento do período é feito pela secretaria (e, opcionalmente, por job agendado); (c) o sistema de cobranças é externo e será **simulado** por um _gateway_ que registra a notificação no banco.

### Histórias de Usuário

#### 🔐 Autenticação

**US01 – Realizar login**
> Como **usuário (aluno, professor ou secretaria)**, quero me autenticar com usuário e senha, para acessar as funcionalidades do meu perfil.

- [ ] Dado credenciais válidas, o sistema retorna um token e redireciona para a tela inicial do perfil.
- [ ] Dado credenciais inválidas, o sistema exibe mensagem de erro sem informar qual campo está incorreto.
- [ ] Senhas são armazenadas com hash (BCrypt).
- [ ] Rotas protegidas respondem `401` sem token e `403` para perfil sem permissão.

#### 🗂️ Secretaria

**US02 – Gerenciar cursos**
> Como **secretaria**, quero cadastrar, editar, listar e remover cursos (nome e número de créditos), para manter a estrutura acadêmica atualizada.

- [ ] O curso exige nome e número de créditos (> 0).
- [ ] Um curso pode ser associado a várias disciplinas.

**US03 – Gerenciar disciplinas**
> Como **secretaria**, quero cadastrar, editar, listar e remover disciplinas (código, nome, créditos, professor), para compor o currículo.

- [ ] A disciplina pode ser vinculada a um professor e a um ou mais cursos.
- [ ] Não é permitido remover disciplina com matrículas ativas.

**US04 – Gerenciar professores**
> Como **secretaria**, quero cadastrar, editar, listar e remover professores, para que possam acessar o sistema e ser vinculados às disciplinas.

- [ ] O cadastro cria também as credenciais de acesso (login e senha inicial).

**US05 – Gerenciar alunos**
> Como **secretaria**, quero cadastrar, editar, listar e remover alunos, para que possam acessar o sistema e se matricular.

- [ ] O aluno é vinculado a um curso e recebe número de matrícula único.
- [ ] O cadastro cria também as credenciais de acesso.

**US06 – Gerar currículo do semestre**
> Como **secretaria**, quero definir quais disciplinas serão ofertadas em cada semestre, para que os alunos saibam em quais podem se matricular.

- [ ] O currículo é identificado por semestre (ex.: `2026/1`) e curso.
- [ ] Somente disciplinas do currículo aparecem para matrícula.

**US07 – Gerenciar período de matrículas**
> Como **secretaria**, quero abrir e encerrar períodos de matrícula (data de início e fim), para controlar quando os alunos podem se matricular e cancelar.

- [ ] Não podem existir dois períodos abertos para o mesmo semestre.
- [ ] Fora do período aberto, matrículas e cancelamentos são rejeitados.

**US08 – Encerrar período e consolidar disciplinas**
> Como **secretaria**, quero encerrar o período de matrículas e consolidar o resultado, para que o sistema ative as disciplinas com demanda suficiente e cancele as demais.

- [ ] Disciplinas com ≥ 3 alunos passam a **ATIVA**.
- [ ] Disciplinas com < 3 alunos passam a **CANCELADA**, e suas matrículas são marcadas como afetadas.
- [ ] O resultado do fechamento fica visível para a secretaria.

#### 🎒 Aluno

**US09 – Consultar disciplinas disponíveis**
> Como **aluno**, quero ver as disciplinas ofertadas no semestre com suas vagas restantes, para decidir em quais me matricular.

- [ ] Exibe código, nome, professor, créditos e vagas (ocupadas/60).
- [ ] Disciplinas lotadas aparecem indicadas como encerradas.

**US10 – Matricular-se em disciplina**
> Como **aluno**, quero me matricular em até 4 disciplinas obrigatórias e 2 optativas durante o período de matrículas, para montar minha grade do semestre.

- [ ] Só é possível com período aberto (RN05).
- [ ] Rejeita a 5ª obrigatória e a 3ª optativa (RN04).
- [ ] Rejeita matrícula em disciplina com 60 alunos (RN06) ou já matriculada (RN10).
- [ ] Após o sucesso, o sistema de cobranças é notificado (RN08).

**US11 – Cancelar matrícula**
> Como **aluno**, quero cancelar uma matrícula feita anteriormente durante o período de matrículas, para ajustar minha grade.

- [ ] Só é possível com período aberto.
- [ ] A vaga é liberada e a cobrança do semestre é atualizada.

**US12 – Consultar minhas matrículas**
> Como **aluno**, quero visualizar minhas matrículas do semestre e seus status, para acompanhar minha situação.

- [ ] Lista disciplinas, tipo (obrigatória/optativa) e status (ativa, cancelada pelo aluno, disciplina cancelada).

#### 👨‍🏫 Professor

**US13 – Consultar alunos matriculados por disciplina**
> Como **professor**, quero ver a lista de alunos matriculados em cada uma das minhas disciplinas, para me preparar para o semestre.

- [ ] Exibe apenas disciplinas que leciono (RN09).
- [ ] Mostra nome e número de matrícula dos alunos.

#### 💳 Integração

**US14 – Notificar sistema de cobranças**
> Como **sistema de cobranças**, quero ser notificado quando um aluno se inscreve em um semestre, para cobrá-lo pelas disciplinas daquele semestre.

- [ ] A notificação contém aluno, semestre e disciplinas matriculadas.
- [ ] Alterações posteriores (cancelamentos) geram nova notificação com o estado atualizado.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end
- **Biblioteca:** React
- **Build Tool:** Vite
- **Linguagem:** JavaScript (ES6+)
- **Roteamento:** React Router
- **Requisições HTTP:** Axios / Fetch API
- **Estado de autenticação:** Context API

### 🖥️ Back-end
- **Linguagem:** Java – JDK 25
- **Framework:** Spring Boot 4.0.x (Spring Web, Validation, Security, Data MongoDB)
- **Build e dependências:** Apache Maven
- **Banco de Dados:** MongoDB Atlas
- **Persistência:** Spring Data MongoDB
- **Autenticação:** Spring Security + JWT, senhas com BCrypt

---

## 🏗 Arquitetura

O back-end segue uma **arquitetura em camadas** (MVC / API REST) e o front-end é uma SPA que consome a API.

```mermaid
flowchart LR
    FE["Front-end<br/>React + Vite"] -- "HTTP/JSON + JWT" --> CT["Controller<br/>(REST)"]
    subgraph BE["Back-end – Spring Boot"]
        CT --> SV["Service<br/>(regras de negócio)"]
        SV --> RP["Repository<br/>(Spring Data MongoDB)"]
        SV --> GW["CobrancaGateway<br/>(notificação)"]
        SEC["Security<br/>(filtro JWT)"] -.-> CT
    end
    RP --> DB[("MongoDB Atlas")]
    GW -.-> EXT["Sistema de Cobranças<br/>(simulado)"]
```

- **Controller:** expõe endpoints REST e valida entrada (DTOs).
- **Service:** concentra as regras RN04–RN10 (limites, período, vagas, fechamento).
- **Repository:** acesso ao MongoDB.
- **CobrancaGateway:** _port_ para o sistema de cobranças; a implementação inicial persiste a notificação em uma coleção.
- **Security:** autenticação JWT e autorização por perfil (`ALUNO`, `PROFESSOR`, `SECRETARIA`).

### Diagrama de Classes

> Versão em Mermaid. Exportar a versão UML formal para `docs/uml/classes.png` e **manter versionado** a cada correção.

```mermaid
classDiagram
    direction TB

    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String login
        -String senhaHash
        -Perfil perfil
        +autenticar(String senha, PasswordEncoder encoder) boolean
    }
    class Aluno {
        -String numeroMatricula
        -String cursoId
    }
    class Professor {
        -String departamento
    }
    class Secretaria {
        -String setor
    }

    class Curso {
        -String id
        -String nome
        -int creditos
        -List~String~ disciplinaIds
        +adicionarDisciplina(String disciplinaId) void
    }

    class Disciplina {
        -String id
        -String codigo
        -String nome
        -int creditos
        -String professorId
        -StatusDisciplina status
        -int inscritos
        +MAX_ALUNOS : int = 60
        +MIN_ALUNOS : int = 3
        +temVaga(int inscritos) boolean
        +atingiuMinimo(int inscritos) boolean
    }

    class Curriculo {
        -String id
        -String semestre
        -String cursoId
        -List~String~ disciplinaIds
        +ofertar(String disciplinaId) void
    }

    class PeriodoMatricula {
        -String id
        -String semestre
        -LocalDate dataInicio
        -LocalDate dataFim
        -StatusPeriodo status
        +estaAberto() boolean
        +abrir() void
        +encerrar() void
    }

    class Matricula {
        -String id
        -String alunoId
        -String disciplinaId
        -String semestre
        -TipoMatricula tipo
        -StatusMatricula status
        -LocalDateTime dataMatricula
        -LocalDateTime dataCancelamento
        +cancelar() void
    }

    class Cobranca {
        -String id
        -String alunoId
        -String semestre
        -List~String~ disciplinaIds
        -LocalDateTime notificadoEm
    }

    class MatriculaService {
        +matricular(alunoId, disciplinaId, tipo) Matricula
        +cancelar(matriculaId) void
        +listarPorAluno(alunoId, semestre) List~Matricula~
        +listarAlunosPorDisciplina(professorId, disciplinaId) List~AlunoNaDisciplina~
    }
    class FechamentoPeriodoService {
        +encerrarPeriodo(periodoId) void
    }
    class CobrancaGateway {
        <<interface>>
        +notificar(alunoId, semestre, disciplinaIds) void
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria

    Curso "1" o-- "*" Disciplina : constituído por
    Curriculo "*" --> "1" Curso
    Curriculo "*" --> "*" Disciplina : oferta
    Professor "1" --> "*" Disciplina : leciona
    Aluno "*" --> "1" Curso : cursa
    Aluno "1" --> "*" Matricula
    Disciplina "1" --> "*" Matricula
    PeriodoMatricula "1" --> "*" Matricula : rege

    MatriculaService ..> Matricula
    MatriculaService ..> PeriodoMatricula
    MatriculaService ..> CobrancaGateway
    FechamentoPeriodoService ..> Disciplina
    FechamentoPeriodoService ..> PeriodoMatricula
    CobrancaGateway ..> Cobranca
```

**Enums:** `Perfil {ALUNO, PROFESSOR, SECRETARIA}` · `TipoMatricula {OBRIGATORIA, OPTATIVA}` · `StatusMatricula {ATIVA, CANCELADA_PELO_ALUNO, DISCIPLINA_CANCELADA}` · `StatusDisciplina {ABERTA, ATIVA, CANCELADA}` · `StatusPeriodo {AGENDADO, ABERTO, ENCERRADO}`

### Modelo de Dados (MongoDB)

| Coleção | Documento (campos principais) | Índices |
| ------- | ----------------------------- | ------- |
| `usuarios` | `_id`, `nome`, `login`, `senhaHash`, `perfil`, `numeroMatricula?`, `cursoId?`, `departamento?` | `login` (único) |
| `cursos` | `_id`, `nome`, `creditos`, `disciplinaIds[]` | `nome` |
| `disciplinas` | `_id`, `codigo`, `nome`, `creditos`, `professorId`, `status`, `inscritos` | `codigo` (único) |
| `curriculos` | `_id`, `semestre`, `cursoId`, `disciplinaIds[]` | (`semestre`,`cursoId`) único |
| `periodos_matricula` | `_id`, `semestre`, `dataInicio`, `dataFim`, `status` | `semestre` |
| `matriculas` | `_id`, `alunoId`, `disciplinaId`, `semestre`, `tipo`, `status`, `dataMatricula` | (`alunoId`,`disciplinaId`,`semestre`) único |
| `cobrancas` | `_id`, `alunoId`, `semestre`, `disciplinaIds[]`, `notificadoEm` | (`alunoId`,`semestre`) |

> 💡 **Concorrência (RN06):** o contador `inscritos` da disciplina deve ser incrementado de forma **atômica** (`findAndModify` com condição `inscritos < 60`), evitando ultrapassar o limite com matrículas simultâneas.

### Endpoints da API

| Método | Rota | Perfil | Descrição |
| ------ | ---- | ------ | --------- |
| POST | `/api/auth/login` | público | Autentica e retorna JWT |
| GET | `/api/me` | todos | Dados do usuário logado |
| CRUD | `/api/cursos` | SECRETARIA | Gerenciar cursos |
| CRUD | `/api/disciplinas` | SECRETARIA | Gerenciar disciplinas |
| CRUD | `/api/professores` | SECRETARIA | Gerenciar professores |
| CRUD | `/api/alunos` | SECRETARIA | Gerenciar alunos |
| CRUD | `/api/curriculos` | SECRETARIA | Gerar/editar currículo do semestre |
| CRUD | `/api/periodos-matricula` | SECRETARIA | Gerenciar períodos |
| POST | `/api/periodos-matricula/{id}/abrir` | SECRETARIA | Abre o período e reinicia as vagas do semestre |
| POST | `/api/periodos-matricula/{id}/encerrar` | SECRETARIA | Encerra e consolida disciplinas |
| GET | `/api/periodo-atual` | autenticado | Período de matrículas aberto (204 se não houver) |
| GET | `/api/aluno/disciplinas-disponiveis` | ALUNO | Disciplinas ofertadas e vagas |
| POST | `/api/matriculas` | ALUNO | Matricular em disciplina |
| DELETE | `/api/matriculas/{id}` | ALUNO | Cancelar matrícula |
| GET | `/api/aluno/matriculas` | ALUNO | Minhas matrículas |
| GET | `/api/professor/disciplinas` | PROFESSOR | Minhas disciplinas |
| GET | `/api/professor/disciplinas/{id}/alunos` | PROFESSOR | Alunos matriculados |

---

## 🔧 Instalação e Execução

### Pré-requisitos

- **Java JDK 25**
- **Apache Maven** (ou use o Maven Wrapper `./mvnw`)
- **Node.js** LTS (v20 ou superior) e **npm**
- Conta e cluster no **MongoDB Atlas**

### 🔑 Variáveis de Ambiente

#### Back-end (Spring Boot)

Configure como variáveis de ambiente ou em `application.yml`.

| Variável | Descrição | Exemplo |
| -------- | --------- | ------- |
| `SERVER_PORT` | Porta do back-end | `8080` |
| `MONGODB_URI` | String de conexão do MongoDB Atlas | `mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/matriculas` |
| `JWT_SECRET` | Chave para assinatura dos tokens | `chave_super_segura_base64` |
| `JWT_EXPIRATION_MINUTES` | Validade do token | `60` |
| `CORS_ALLOWED_ORIGINS` | Origens permitidas (separadas por vírgula) | `http://localhost:5173` |
| `SEED_ENABLED` | Cria dados de demonstração se o banco estiver vazio | `true` |

Exemplo de `application.yml`:

```yaml
server:
  port: ${SERVER_PORT:8080}
spring:
  mongodb:
    uri: ${MONGODB_URI}   # Spring Boot 4: spring.mongodb.uri
  data:
    mongodb:
      auto-index-creation: true
```

#### Front-end (React + Vite)

Crie `frontend/.env.local`:

```
VITE_API_URL=http://localhost:8080/api
```

> ⚠️ **Nunca** versione credenciais. Mantenha `.env.local` no `.gitignore` e disponibilize apenas um `.env.example`.

### ☁️ Configuração do MongoDB Atlas

1. Crie um cluster gratuito (M0) no [MongoDB Atlas](https://www.mongodb.com/atlas).
2. Em **Database Access**, crie um usuário e senha de banco.
3. Em **Network Access**, libere o seu IP (ou `0.0.0.0/0` apenas para testes).
4. Em **Connect → Drivers**, copie a connection string e use em `MONGODB_URI`.

### 📦 Instalação de Dependências

```bash
# Front-end
cd frontend
npm install

# Back-end
cd ../backend
./mvnw clean install
```

### ⚡ Como Executar a Aplicação

**Terminal 1 – Back-end**

```bash
cd backend
./mvnw spring-boot:run
```

🚀 Disponível em **http://localhost:8080**

**Terminal 2 – Front-end**

```bash
cd frontend
npm run dev
```

🎨 Disponível em **http://localhost:5173**

### 👤 Usuários iniciais (seed)

Para facilitar a demonstração, o back-end cria dados de exemplo na primeira execução (banco vazio): 1 curso, 8 disciplinas, currículo do semestre atual e um **período de matrículas já aberto**. Troque as senhas antes de qualquer deploy.

| Perfil | Login | Senha |
| ------ | ----- | ----- |
| Secretaria | `secretaria` | `secretaria123` |
| Professor | `professor1` / `professor2` | `prof123` |
| Aluno | `aluno1`, `aluno2`, `aluno3` | `aluno123` |

---

## 🚀 Deploy

```bash
# Front-end – gera /dist
cd frontend && npm run build

# Back-end – gera o .jar em /target
cd ../backend && ./mvnw clean package
java -jar target/matriculauni-0.0.1-SNAPSHOT.jar
```

Defina `MONGODB_URI`, `JWT_SECRET` e `VITE_API_URL` no provedor escolhido (Render, Railway, Vercel etc.).

---

## 📂 Estrutura de Pastas

```
.
├── README.md
├── .gitignore
├── /docs
│   └── /uml                       # 📐 Diagramas (todas as versões)
│       ├── casos-de-uso_v1.png
│       └── classes_v1.png
│
├── /frontend                      # 📁 React + Vite
│   ├── .env.example
│   ├── package.json
│   └── /src
│       ├── /components            # Componentes reutilizáveis
│       ├── /pages                 # Login, Secretaria, Aluno, Professor
│       ├── /services              # Chamadas à API (axios)
│       ├── /context               # AuthContext (JWT/perfil)
│       └── /utils
│
└── /backend                       # 📁 Spring Boot
    ├── pom.xml
    └── /src
        ├── /main/java/br/pucminas/matriculauni
        │   ├── /controller        # Endpoints REST
        │   ├── /service           # Regras de negócio
        │   ├── /repository        # Spring Data MongoDB
        │   ├── /model             # Usuario, Aluno, Professor, Secretaria,
        │   │                      # Curso, Disciplina, Curriculo,
        │   │                      # PeriodoMatricula, Matricula, Cobranca
        │   ├── /dto               # Requests/Responses
        │   ├── /gateway           # CobrancaGateway + implementação simulada
        │   ├── /security          # JWT, filtros, UserDetailsService
        │   ├── /config            # CORS, OpenAPI, seed
        │   └── /exception         # Exceptions e handler global
        ├── /main/resources        # application.yml
        └── /test/java             # Testes
```

---

## 🎥 Demonstração

> <!-- TODO: adicionar prints/GIFs hospedados (GitHub Pages/CDN) -->

| Tela | Captura |
| ---- | ------- |
| Login | _Sua imagem aqui_ |
| Secretaria – Períodos e currículo | _Sua imagem aqui_ |
| Aluno – Disciplinas disponíveis e matrícula | _Sua imagem aqui_ |
| Professor – Alunos por disciplina | _Sua imagem aqui_ |

---

## 🧪 Testes

```bash
# Back-end
cd backend && ./mvnw test

# Front-end
cd frontend && npm run test
```

Casos prioritários (regras de negócio): limite de 4 obrigatórias/2 optativas, bloqueio com 60 alunos, matrícula fora do período, cancelamento de disciplina com menos de 3 alunos e notificação à cobrança.

---

## 🗓 Histórico de Versões dos Modelos

| Versão | Data | Modelo | Alteração |
| ------ | ---- | ------ | --------- |
| v1 | _<!-- data -->_ | Casos de Uso / Classes | Versão inicial |
| v2 | _<!-- data -->_ | _<!-- -->_ | _<!-- Correções após feedback em aula -->_ |

---

## 🔗 Documentações utilizadas

- 📖 [React](https://react.dev/reference/react)
- 📖 [Vite](https://vitejs.dev/config/)
- 📖 [Spring Boot](https://docs.spring.io/spring-boot/index.html)
- 📖 [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
- 📖 [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
- 📖 [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)

---

## 👥 Autores

| 👤 Nome | GitHub | LinkedIn | E-mail |
| ------- | ------ | -------- | ------ |
| Nome 1 | [@user1](https://github.com/user1) | [perfil](https://www.linkedin.com/in/user1) | user1@gmail.com |
| Nome 2 | [@user2](https://github.com/user2) | [perfil](https://www.linkedin.com/in/user2) | user2@gmail.com |

---

## 🤝 Contribuição

1. Faça um `fork` do projeto.
2. Crie uma branch (`git checkout -b feature/minha-feature`).
3. Commit suas mudanças (`git commit -m 'feat: adiciona nova funcionalidade'`) — use [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).
4. Faça o `push` (`git push origin feature/minha-feature`).
5. Abra um **Pull Request**.

---

## 🙏 Agradecimentos

- [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) – Pelo apoio institucional e estrutura acadêmica.
- [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) – Pelos ensinamentos em Arquitetura de Software e Desenvolvimento Web.

---

## 📄 Licença

Este projeto é distribuído sob a **Licença MIT**.
