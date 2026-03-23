comando para rodar o sonar depois de fazer o login e gerar um token:

configurando sonar: https://www.youtube.com/watch?v=dnvHgocLupM

1. Accesar pagina do sonar http://localhost:9000/projects?sort=analysis_date&view=leak
2. gerar token

token gerado: squ_827894b47d7117a56e800cfc6e1b90293dd483fc
http://localhost:9000/maintenance?return_to=%2F

mvn clean verify sonar:sonar -Dsonar.projectKey=ead-authuser-service -Dsonar.host.url=http://localhost:9000 -Dsonar.login=squ_827894b47d7117a56e800cfc6e1b90293dd483fc