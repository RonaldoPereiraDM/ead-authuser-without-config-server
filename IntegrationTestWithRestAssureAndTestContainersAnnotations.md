To parameterize tests using RestAssure, I read this [article](https://www.baeldung.com/parameterized-tests-junit-5). 
This article in '4.6. Method' section shows a way to provide complex objets to **parameterize them** in the integration test 
I wanted to execute: invalid multiple request bodies with invalid fields.

Important note: when using String arguments for parameterized tests, any string fields that contain 
JSON data with invalid fields must be declared as **final static or static**"

[rest assure doc exemples](https://github.com/rest-assured/rest-assured/wiki/Usage)