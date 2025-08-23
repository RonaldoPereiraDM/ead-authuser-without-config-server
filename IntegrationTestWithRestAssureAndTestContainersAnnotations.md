To parameterize tests using RestAssure, I read this [article](https://www.baeldung.com/parameterized-tests-junit-5). 
This article in '4.6. Method' section shows a way to provide complex objets to **parameterize them** in the integration test 
I wanted to execute: invalid multiple request bodies with invalid fields.

Important note: when using String arguments for parameterized tests, any string fields that contain 
JSON data with invalid fields must be declared as **final static or static**"

[rest assure doc exemples](https://github.com/rest-assured/rest-assured/wiki/Usage)

## Ways to valid collections using Hamcrest methods tests
- ### [Difference Between hasItems(), contains(), and containsInAnyOrder() in Hamcrest](https://www.baeldung.com/hamcrest-hasitems-contains-containsinanyorder)
- ### [Using Hamcrest Number Matchers](https://www.baeldung.com/hamcrest-number-matchers)
- ### [Check Whether a Collection Contains an Element or Not Using Hamcrest](https://www.baeldung.com/java-hamcrest-collection-hasitem)

## Flyway 
 - ### [Spring Boot & Flyway - clear database between integration tests](https://maciejwalkowiak.com/blog/spring-boot-flyway-clear-database-integration-tests/)


- Alguns links que eu usei para me auxiliarem nos testes de integração:
    - [Rest Assure](https://github.com/rest-assured/rest-assured/wiki/Usage#json-schema-validation)
    - [Testing with Hamcrest](https://www.baeldung.com/java-junit-hamcrest-guide) 