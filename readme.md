# Authuser Microservice

Microserviço responsável pelo gerenciamento completo do ciclo de vida dos usuários na plataforma de cursos online.


## 📋 Índice

- [Visão Geral](#-visão-geral)
- [Arquitetura](#-arquitetura)
- [Tecnologias](#-tecnologias)
- [Pré-requisitos](#-pré-requisitos)
- [Instalação e Execução](#-instalação-e-execução)
- [Documentação da API](#-documentação-da-api)
- [Eventos e Mensageria](#-eventos-e-mensageria)
- [Segurança](#-segurança)
- [Testes](#-testes)
- [Qualidade de Código](#-qualidade-de-código)
- [Monitoramento](#-monitoramento)
- [Contribuição](#-contribuição)
- [Contato](#-contato)

## Visão Geral

O microserviço Authuser é responsável pelo gerenciamento completo do ciclo de vida dos usuários na plataforma de cursos online. Este serviço centraliza todas as operações relacionadas a cadastro, autenticação, autorização e perfil de usuários.

### Funcionalidades Principais

**Gerenciamento de Usuários**
- Cadastro e validação de novos usuários
- Atualização de perfil de usuário
- Remoção de usuário
- Atualização de senha
- Atualização de imagem de perfil

**Autenticação e Autorização**
- Autenticação via JWT e refresh tokens
- Controle de permissões baseado em roles (RBAC)
- Transformação de perfis: USER → STUDENT/INSTRUCTOR

**Integrações**
- **Course Service**: Consulta cursos matriculados
- **Notification Service**: Confirmações de cadastro e compras
- **Payment Service**: Comunicação assíncrona via RabbitMQ
- **Config Server**: Configurações centralizadas (desabilitado em ambiente local)
- **Service Registry**: Descoberta de serviços
- **API Gateway**: Roteamento de requisições

## 🏗️ Arquitetura

### Padrões Arquiteturais
- **Microservices Architecture**
- **Clean Architecture (previsto)**
- **Event-Driven Architecture** (via RabbitMQ com docker)
- **CQRS** para separação de comandos e consultas
- **Domain-Driven Design (DDD) ** (previsto)

### Diagrama de Arquitetura
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   API Gateway   │────│   Authuser MS   │────│   PostgreSQL    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                               │
                       ┌───────┴───────┐
                       │   RabbitMQ    │
                       └───────────────┘
```

## 🚀 Tecnologias

### Core
- **Java 21** - Runtime principal
- **Spring Boot 3.2.x** - Framework base
- **Spring Security** - Autenticação e autorização
- **Spring Data JPA** - Persistência de dados
- **PostgreSQL** - Banco de dados principal

### Mensageria
- **RabbitMQ** - Message broker para comunicação assíncrona
- **Spring AMQP** - Integração com RabbitMQ

### Documentação e Testes
- **SpringDoc OpenAPI** - Documentação da API
- **JUnit 5** - Testes unitários
- **TestContainers** - Testes de integração
- **WireMock** - Simulação de APIs externas

### Monitoramento e Qualidade
- **Spring Boot Actuator** - Monitoramento
- **SonarQube** - Análise de qualidade de código
- **Micrometer** - Métricas

### DevOps
- **Docker** - Containerização
- **Docker Compose** - Orquestração local
- **Maven** - Build e gerenciamento de dependências

## 📋 Pré-requisitos

- **Java 21+**
- **Maven 3.9+**
- **Docker** e **Docker Compose**
- **PostgreSQL 15+** (via Docker)
- **RabbitMQ** (via Docker)

## 🛠️ Instalação e Execução (AINDA ESTA PENDENTE DE TESTAR)

### 1. Clone o Repositório
```bash
git clone 
cd authuser-microservice
```

### 2. Configuração do Ambiente
```bash
# Copie e configure as variáveis de ambiente
cp .env.example .env

# Edite as configurações necessárias
nano .env
```

### 3. Execução com Docker Compose
```bash
# Subir toda a infraestrutura
docker-compose up -d

# Verificar logs
docker-compose logs -f authuser
```

### 4. Execução para Desenvolvimento
```bash
# Subir apenas dependências
docker-compose up -d postgres rabbitmq

# Executar aplicação
mvn spring-boot:run -Dspring.profiles.active=dev
```

### 5. Variáveis de Ambiente
```env
# Banco de dados
DB_HOST=localhost
DB_PORT=5432
DB_NAME=authuser_db
DB_USERNAME=authuser
DB_PASSWORD=password123

# RabbitMQ
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest

# JWT
JWT_SECRET=your-secret-key
JWT_EXPIRATION=86400000

# Profiles
SPRING_PROFILES_ACTIVE=dev
SERVER_PORT=8087
```

## 📚 Documentação da API

### **Swagger/OpenAPI:**
 - [local](http://localhost:8087/ead-authuser/swagger-ui/index.html)
 - [dev]()
 - **Postman Collection**
 - Na classe WebSecurityConfig precisei incluir os endpoins do Swagger para o Spring Security não barrar as requisições.
    - **"/swagger-ui/*\*"**
    -  **"/swagger-ui.html"**
    -  **"/api-docs"**
    -  **"/api-docs/swagger-config"**
    -  **"/swagger-resources/*\*"**
    -  **"/webjars/*\*"**

### Endpoints Principais

#### **AuthenticationController**

| Método | Endpoint | Descrição | Autenticação |
|--------|----------|-----------|--------------|
| `POST` | `/auth/signup` | Cadastro de usuário | ❌ |
| `POST` | `/auth/signup/admin/user` | Cadastro de admin | 🔒 Admin |
| `POST` | `/auth/login` | Login/Autenticação | ❌ |

#### **InstructorController**

| Método | Endpoint | Descrição | Autenticação |
|--------|----------|-----------|--------------|
| `POST` | `/instructors/subscription` | Tornar-se instrutor | 🔒 User |

#### **UserController**

| Método | Endpoint | Descrição | Autenticação |
|--------|----------|-----------|--------------|
| `GET` | `/users` | Listar usuários | 🔒 Admin |
| `GET` | `/users/{userId}` | Buscar usuário | 🔒 User/Admin |
| `PUT` | `/users/{userId}` | Atualizar usuário | 🔒 User/Admin |
| `PUT` | `/users/{userId}/password` | Alterar senha | 🔒 User |
| `PUT` | `/users/{userId}/image` | Atualizar imagem | 🔒 User |
| `DELETE` | `/users/{userId}` | Remover usuário | 🔒 Admin |

#### **UserCourseController**

| Método | Endpoint | Descrição | Autenticação |
|--------|----------|-----------|--------------|
| `GET` | `/users/{userId}/courses` | Cursos do usuário | 🔒 User/Admin |

### Códigos de Status
- `200` - Sucesso
- `201` - Criado com sucesso
- `400` - Erro de validação
- `401` - Não autenticado
- `403` - Não autorizado
- `404` - Recurso não encontrado
- `500` - Erro interno do servidor

## 📡 Eventos e Mensageria

### Arquitetura de Eventos - CONSULTAR OS DEMAIS SERVIÇOS
```
┌─────────────┐    publish    ┌─────────────────┐    fanout    ┌─────────────┐
│  AuthUser   │──────────────▶│ ead.userevent   │─────────────▶│   Payment   │
│  Service    │               │   (Exchange)    │              │   Service   │
└─────────────┘               └─────────────────┘              └─────────────┘
       ▲                                                              │
       │                      ┌─────────────────┐                     │
       └──────────────────────│ead.paymentevent │◀────────────────────┘
                 consume      │   (Exchange)    │    publish
                              └─────────────────┘
```

### Eventos Publicados

#### Exchange: `ead.userevent` (FANOUT)
Publicado sempre que há mudanças no estado do usuário:

**Eventos:**
- Cadastro de usuário
- Atualização de perfil
- Remoção de usuário
- Atualização de dados
- Alteração de senha
- Troca de imagem de perfil

**Payload Exemplo:**
```json
{
  "userId": "123e4567-e89b-12d3-a456-426614174000",
  "eventType": "USER_CREATED",
  "timestamp": "2024-06-17T10:30:00Z",
  "data": {
    "username": "john.doe",
    "email": "john@example.com",
    "fullName": "John Doe",
    "userType": "STUDENT",
    "userStatus": "ACTIVE"
  }
}
```

### Eventos Consumidos

#### Fila: `ead.paymentevent.ms.authuser`
Consome eventos do Payment Service para atualizar perfis baseado no status do pagamento.

**Ações baseadas no status:**
- `EFFECTED` → USER para STUDENT (libera acesso aos cursos)
- `REFUSED` → STUDENT para USER (remove acesso aos cursos)

**Payload Exemplo:**
```json
{
  "paymentId": "550e8400-e29b-41d4-a716-446655440000",
  "paymentControl": "EFFECTED",
  "paymentRequestDate": "2024-06-17T10:30:00Z",
  "paymentCompletionDate": "2024-06-17T10:35:00Z",
  "paymentExpirationDate": "2024-06-17T23:59:59Z",
  "lastDigitsCreditCard": "1234",
  "valuePaid": 199.99,
  "paymentMessage": "Payment processed successfully",
  "recurrence": false,
  "userId": "123e4567-e89b-12d3-a456-426614174000"
}
```

## 🔒 Segurança

### Autenticação
- **JWT (JSON Web Tokens)** para autenticação stateless
- **Refresh Tokens** para renovação automática (IMPLEMENTAR)
- **Bcrypt** para hash de senhas

### Autorização
- **Role-Based Access Control (RBAC)**
- **Roles disponíveis**: ADMIN, INSTRUCTOR, STUDENT, USER
- **Proteção de endpoints** via Spring Security

### Configuração de Segurança
Endpoints públicos configurados para Swagger:
- `/swagger-ui/**`
- `/swagger-ui.html`
- `/api-docs/**`
- `/webjars/**`

## 🧪 Testes

### Executar Testes
```bash
# Testes unitários
mvn test

# Testes de integração
mvn integration-test (PENDENTE)

# Todos os testes com relatório de cobertura
mvn clean verify
```

### Configuração para Testes
- **TestContainers** para PostgreSQL e RabbitMQ em testes
- **Perfil de teste** desabilita Config Server e Eureka
- **H2** como banco em memória para testes unitários

### Cobertura de Testes
- **Meta**: 80% de cobertura mínima
- **Relatórios**: Disponíveis em `target/site/jacoco/`

## 📊 Qualidade de Código

### SonarQube

#### Configuração

```bash
# 1. Subir infraestrutura
docker-compose up -d

# 2. Acessar SonarQube (senha padrão: username=admin, password=admin)
  2.1 Criar senha para o SonarQube ao acessar o link [local](http://localhost:9000 )

# 3. Gerar token em Account > Security
  3.1 Gerar o token no sonarqube na url [local](http://localhost:9000/account/security)
  
# 4. Executar análise
mvn sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.login=TOKEN_GERADO_NO_PASSO_3_1
```

#### Métricas Monitoradas
- **Bugs e Vulnerabilidades**
- **Code Smells**
- **Cobertura de Testes**
- **Duplicação de Código**
- **Complexidade Ciclomática**

**Dashboard do SonarQube**: http://localhost:9000/dashboard?id=com.ead%3Aauthuser

## 📈 Monitoramento

### Health Checks (TESTAR)
- **Health**: http://localhost:8087/actuator/health
- **Info**: http://localhost:8087/actuator/info
- **Metrics**: http://localhost:8087/actuator/metrics

### Logs
- **Formato**: JSON estruturado
- **Levels**: ERROR, WARN, INFO, DEBUG
- **Centralização**: Via Docker logging drivers

### Métricas Personalizadas (analisar implementação disso mais a frente)
- Número de usuários cadastrados
- Taxa de conversão USER → STUDENT
- Tempo de resposta dos endpoints
- Eventos publicados/consumidos

## 🤝 Contribuição

### Fluxo de Desenvolvimento
1. Fork do repositório
2. Criar branch feature (`git checkout -b feature/nova-funcionalidade`)
3. Commit das mudanças (`git commit -m 'feat: adiciona nova funcionalidade'`)
4. Push para branch (`git push origin feature/nova-funcionalidade`)
5. Abrir Pull Request

### Padrões de Commit
Seguir [Conventional Commits](https://conventionalcommits.org/):
- `feat:` nova funcionalidade
- `fix:` correção de bug
- `docs:` alteração em documentação
- `test:` adição ou correção de testes
- `refactor:` refatoração de código

### Code Review
- Cobertura de testes > 80%
- SonarQube Quality Gate aprovado
- Documentação atualizada
- Testes de integração passando

## 📞 Contato

### Equipe Responsável
- **Desenvovedor**: Ronaldo Melo
- **Email**: ronaldo.pereira.dm@gmail.com
- **Slack**: #authuser-team

### Links Úteis (no futuro estará disponível)
- **Documentação Técnica**: [Link para docs]
- **Jira/Board**: [Link para board]
- **Monitoramento**: [Link para dashboards]

---

sugestao para documentar melhor a parte de arquitetura limpa: https://github.com/educostadev/Designing-Hexagonal-Architecture-with-Java-SpringBoot