# ErrorCause — Detecção e Depuração de Erros com Cornelius AI

Aplicação completa (**Site Web React.js + Aplicativo Desktop JavaFX + Backend Spring Boot + PostgreSQL + Ollama Local**) onde o usuário cola uma mensagem de erro ou stack trace, visualiza os detalhes estruturados (`Tipo`, `Mensagem`, `Arquivo`, `Linha`, `Código` e `Possíveis motivos`) e recebe a explicação de causa e passo a passo de depuração conduzida pelo **Cornelius AI** (operando localmente via **Ollama**, pronto para futura integração ao site principal do Cornelius).

---

## Arquitetura do Projeto

```text
ErrorCause/
├── backend/              # API REST Java 22 + Spring Boot 3.3 + Spring Security (JWT + JTI) + PostgreSQL + Ollama
├── frontend/             # Site Web React.js + Vite (Node.js)
├── desktop/              # Aplicativo Desktop JavaFX 22 conectado à mesma API Spring Boot
├── docker-compose.yml    # Banco de dados PostgreSQL 16 (porta 5434)
└── .env.example          # Modelo de variáveis de ambiente
```

### Principais Recursos

- **Motor Cornelius AI (via Ollama Local)**: usa o prompt técnico estruturado de depuração com cruzamento prioritário contra a **Base de Erros Local** armazenada no PostgreSQL e retorno organizado em:
  - **Resumo do erro**
  - **Causa provável** (indicando se veio da base de erros local ou análise geral)
  - **Como debugar e resolver**
  - **O que verificar se persistir**
- **Autenticação Segura (Spring Security + JWT + JTI)**:
  - Cada token JWT recebe um `jti` único (UUID) persistido na tabela `jwt_tokens` do PostgreSQL.
  - Todas as requisições autenticadas validam assinatura, expiração e status de revogação do `jti`.
  - Logout individual (`/api/auth/logout`) e revogação global (`/api/auth/logout-all`) invalidam imediatamente os `jti`s ativos.
- **Parser Automático de Erros**: extrai `Tipo`, `Mensagem`, `Arquivo`, `Linha`, `Código` e `Possíveis motivos` de stack traces Java, Spring Boot, JavaFX, React/Node.js, PostgreSQL e Python.
- **Base de Erros Local pré-populada**: 14 padrões comuns já cadastrados na inicialização, com CRUD completo tanto no Site React quanto no App JavaFX.
- **Mesma conta Web e Desktop**: histórico de análises, base de erros e configurações do Ollama sincronizados pelo mesmo backend PostgreSQL.

---

## Pré-requisitos

- **Java 22+** e **Apache Maven 3.9+**
- **Node.js 20+**
- **Docker** (ou PostgreSQL 16 local)
- **Ollama** rodando localmente (`http://localhost:11434`) com ao menos um modelo instalado (ex.: `ollama pull llama3.2:latest`)

---

## Como Executar

### Atalhos `.bat` no Windows (início rápido separado)

- **Site Web (React.js):** dê duplo clique em `iniciar-site.bat` (sobe o PostgreSQL e o Backend Spring Boot automaticamente se ainda não estiverem ativos, inicia o React e abre `http://localhost:5173`).
- **Aplicativo Desktop (JavaFX):** dê duplo clique em `iniciar-app.bat` (sobe o PostgreSQL e o Backend Spring Boot automaticamente se ainda não estiverem ativos e abre a janela JavaFX).

### Execução manual

### 1. Subir o PostgreSQL

```bash
docker compose up -d
```

*(O `docker-compose.yml` expõe o PostgreSQL na porta `5434` para evitar conflito com instâncias locais na `5432`.)*

### 2. Iniciar o Backend (Spring Boot)

```bash
cd backend
mvn spring-boot:run
```

A API sobe em `http://localhost:8085/api`.

### 3. Iniciar o Site Web (React.js + Node.js)

```bash
cd frontend
npm install
npm run dev
```

Acesse `http://localhost:5173`.

### 4. Iniciar a Aplicação Desktop (JavaFX)

```bash
cd desktop
mvn javafx:run
```

---

## Variáveis de Ambiente

Copie `.env.example` para `.env` caso queira customizar portas, credenciais do PostgreSQL, `JWT_SECRET`, URL do Ollama (`OLLAMA_BASE_URL`) ou modelo padrão (`OLLAMA_MODEL`).
