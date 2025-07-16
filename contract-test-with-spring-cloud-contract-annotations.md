## Articles
 - ### [Contract Testing - Spring Cloud Contract](https://softwaremill.com/contract-testing-spring-cloud-contract/)
 - ### [Better Integration Testing With Spring Cloud Contract](https://developer.okta.com/blog/2022/02/01/spring-cloud-contract)
 - ### [https://www.geeksforgeeks.org/advance-java/spring-cloud-contract/](https://www.geeksforgeeks.org/advance-java/spring-cloud-contract/)
 - ### [Spring cloud contract – Trabalhando com microsserviços](https://imasters.com.br/apis-microsservicos/spring-cloud-contract-trabalhando-com-microsservicos)
 - ### [https://stackabuse.com/spring-cloud-contract/](https://stackabuse.com/spring-cloud-contract/)
 - ### [Spring Cloud: Contract](https://stackabuse.com/spring-cloud-contract/)
 - ### [2. Spring Cloud Contract Verifier Introduction](https://cloud.spring.io/spring-cloud-contract/2.1.x/multi/multi__spring_cloud_contract_verifier_introduction.html)
 - ### [Spring Cloud Contract: How to Implement Contract Tests](https://codingstrain.com/how-to-implement-contract-tests-with-spring-cloud-contract/)
 - ### [Spring Cloud Contract](https://medium.com/@kosta.stojanovski/spring-cloud-contract-5e83ab4ab7bf)
 - ### [How to Test Your Microservices with Spring Cloud Contracts](https://codecrust.com/blog/testing/spring-cloud-contracts)
 - ### [Playing with Spring Cloud Contract](https://blog.arima.eu/en/2020/10/29/playing-with-spring-cloud-contract.html)
 - ### [Spring Cloud Controct - maven project](https://docs.spring.io/spring-cloud-contract/reference/maven-project.html)
 - ### [Spring Cloud Contract - overview](https://spring.io/projects/spring-cloud-contract#overview)
 - ### [Exemplos de código](spring-cloud-contract-samples)

## Nota
 - apesar de ter adicionado a depedência do Spring Cloud Contract no projeto eu não consegui executar os testes de contrato da forma esperada
 - ao aplicar o filtro para retornar usuários apenas do tipo USER a consultar retorna todos os dados do banco de dados de forma paginada e os ids apesar de serem os mesmos usados no afterMigrate.sql não correspondendo ao que é retornado na api.
 - me parece que mesmo com o scrip sql(ja com os ids definidos) para executar depois das migrações os testes de contratos estão salvando os usuários com IDs diferentes 
 - ao executar testes integrados com RestAssure e TestContainers o id vem como esperado.
 - Na documentação já está bem explicito que uma das desvantagens ao usar este projeto é a dificuldade em debugar, pois ao executar os testes não é possível saber o que está indo de errado na requisição para os filtros não funcionarem conforme esperado.
   - OS BREAKPOINTS NÃO FUNCIONAM COM OS TESTES DE CONTRATOS
 - Vou deixar parado esta parte do projeto por enquanto para me concentrar em aplicar novos tipos de testes ainda não aprendidos: Testes de Mutação com [PIT](https://pitest.org/), Teste Orientados a comportamentos com [Cumcuber](https://cucumber.io/)