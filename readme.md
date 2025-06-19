## Authuser

## Visão Geral

O microserviço Authuser é responsável pelo gerenciamento completo do ciclo de vida dos usuários na plataforma de cursos online. Este serviço centraliza todas as operações relacionadas a cadastro, autenticação, autorização e perfil de usuários.

### Responsabilidades principais:
 
 - **Cadastro e validação de novos usuários**
   - cadastro de usuário
   - atualização de perfil de perfil de usuário
   - remoção de usuário
   - atualização de usuário
   - atualização de senha de usuário
   - atualização de imagem de perfil de usuário
 - **Autenticação via JWT e refresh tokens**
 - **Gerenciamento de perfis**
   - Tornar um perfil USUARIO em perfil INSTRUTOR
   - Tornar um perfil USUARIO em perfil ALUNO
   - Controle de permissão de Roles (RBAC)
 - **Integração com outros serviços:**
   - **Course Service**: faz consultas para saber em quais cursos um aluno está matriculado
   - **Notification Service**: para confirmar o cadastro de um usuário e confirmação de compra do curso por parte de um usuário
   - **Config Server Service**: de onde a aplicação obtém suas propriedades de configurações.
   - **Service Registry Service**: serviço responsável por receber dados dos outros serviços para fazer registro de instâncias dos serviços e disponibilizá-los para os demais microserviços.
   - **API Gateway Service**: Qualquer requisição para o AuthUser é encaminhada ao API Gateway e a partir dele é encaminhada a requisição para o AuthUser caso seja o serviço responsável por processá-la.
   - **Payment Service**: Comunicação assíncrona através do RabbitMQ para refletir o mesmo estado da aplicação nos demais serviços. Esta comunicação serve para fazer o gerenciamento do ciclo de vida dos usuários na plataforma de cursos online se propague para os demais serviços da aplicação para manter consistência entre as bases de dados:
     - Quando haver alguma ação no AuthUser Service para cada uma das ações haverá um evento assíncrono para comunicar isso aos demais serviços da API:
       - cadastro de usuário 
       - atualização de perfil de perfil de usuário 
       - remoção de usuário 
       - atualização de usuário 
       - atualização de senha de usuário 
       - atualização de imagem de perfil de usuário

## Arquitetura

### Tecnologias utilizadas:
 - Runtime: Java 21
 - Framework: Spring Boot
 - Banco de dados: PostgreSQL
 - Message Broker: RabbitMQ
 - 
### Dependências Externas
 - Outros serviços: Api Gateway Service, Server Registry Service, Config Server Registry, Payment Service, Course Service e Notification Service
 - Infraestrutura provida por contâiners Docker: Bancos de dados PostgreSQL, filas (RabbiMQ).

## Documentação da API

### Endpoints principais

#### Autenticação

#### Recursos pricipais

## Documentação Completa
 - **Swagger/OpenAPI:**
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

## Eventos e Mensageria

### Eventos publicados
 - **ead.userevent** - é uma exchange do tipo FANOUT, nessa exchange é publicada uma mensagem com dados do usuário. Para qualquer ação que envolva modificar o estado de algum dos dados do usuário isso será propagada igualmente para os demais serviços que estão estão como ouvintes desse canal de eventos.
   - Ações propagadas neste exchange:
     - cadastro de usuário
     - atualização de perfil de perfil de usuário
     - remoção de usuário
     - atualização de usuário
     - atualização de senha de usuário
     - atualização de imagem de perfil de usuário

### Eventos consumidos
 - **ead.paymentevent** - é uma exchange do tipo FANOUT. Quem publica neste canal de eventos é o Payment Service no momento em que um pagamento está com status de RECUSADO ou EFETIVADO. A mensagem publicada neste canal possui dados de pagamentos de um usuário.
   - **ead.paymentevent.ms.authuser** - é uma fila associada ao exchange **ead.paymentevent**. O serviço que faz as publicações nesta fila/exchange é o Payment. Os dados publicados neste canal de eventos são referentes aos dados de pagamentos do cliente (Cartão de crédito, dados do estado do pagamento, id do pagamento). Estes dados são públicados quando o cliente inicia o pagamento enviando uma requisição HTTP destinada ao Payment, está requisição contém dados do cliente e da sua forma de pagamento.
       - Na recepção dessa mensagem o perfil do cliente é atualizado e saldo e de acordo com status do pagamento o AuthUser pode (antes de salvar):
           - Mudar o perfil do usuário de USER para STUDENT. Esta mudança irá tornar o usuário STUDENT capaz de acessar os cursos adquiridos.
           - Mudar o perfil do usuário de STUDENT para USER em caso de falha no pagamento recorrente. Esta mudança irá tornar o usuário USER incapaz de acessar os cursos adquiridos.
       - Exemplo de payload de dados para a mensagem recebida neste canal de eventos:
         - ```json
           {
             "paymentId": "550e8400-e29b-41d4-a716-446655440000",
             "paymentControl": "EFFECTED",
             "paymentRequestDate": "2024-06-17T10:30:00",
             "paymentCompletionDate": "2024-06-17T10:35:00",
             "paymentExpirationDate": "2024-06-17T23:59:59",
             "lastDigitsCreditCard": "1234",
             "valuePaid": 199.99,
             "paymentMessage": "Payment processed successfully",
             "recurrence": false,
             "userId": "123e4567-e89b-12d3-a456-426614174000"
           }
            ```
## Segurança
### Autenticação e Autorização
 - JWT tokens para autenticação e autorização

## Contato e Suporte

### Responsável: Ronaldo Melo
### Slack: #microservice-name

### Email: ronaldo.pereira.dm@gmail.com
### Documentação: [Link para documentação detalhada]()


## Testes integrados

Para fazer os testes integrados:
- 1: precisei remover o Config Server e o Eureka pois não consigue em testes simular o contexto da Aplicação com esses dois serviços.
- 2: o docker compose além de ter o PostgreSQL agora possui declarado, o RAbbitMQ, SonarQube e PgAdmin


## SonarQube

Para executar o sonar é preciso:
1. executar o 'comando docker compose up -d' para levantar os contâiners
    ```bash
    docker compose up -d
2. Criar senha para o SonarQube ao acessar o link [local](http://localhost:9000 )
2. Gerar o token no sonarqube na url [local](http://localhost:9000/account/security)
3. Executar o comando. Na variável 'Dsonar.login' passar o token gerado no passo 2:
    ```bash
    mvn sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.login=TOKEN_GERADO_NO_PASSO_2

4. Acessar o resultado do processamento [localmente](http://localhost:9000/dashboard?id=com.ead%3Aauthuser)


