package com.ead.authuser.configs;

import com.ead.authuser.configs.version.VersionProject;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.servers.ServerVariable;
import io.swagger.v3.oas.models.servers.ServerVariables;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${openapi.api.info.title}")
    private String apiInfoTitle;

    @Value("${openapi.api.info.description}")
    private String apiInfoDescription;

    @Value("${openapi.api.info.contact.name}")
    private String apiInfoContactName;

    @Value("${openapi.api.info.contact.url}")
    private String apiInfoContactUrl;

    @Value("${openapi.api.info.contact.email}")
    private String apiInfoContactEmail;

    @Value("${openapi.api.url.base}")
    private String apiURLBase;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    @Bean
    public OpenAPI api() {
        ServerVariable serverVariable = new ServerVariable()._enum(Arrays.asList("https", "http"))._default("https");
        ServerVariables protocolo = new ServerVariables().addServerVariable("Protocolo", serverVariable);
        Server variables = new Server().url("{Protocolo}://" + apiURLBase + "/" + contextPath).variables(protocolo);
        List<Server> servers = Collections.singletonList(variables);

        return new OpenAPI().servers(servers).info(apiData());
    }


    private Info apiData() {

        License mitLicense = new License().name("MIT License").url("https://choosealicense.com/licenses/mit/");

        var contact = new Contact();
        contact.setName(apiInfoContactName);
        contact.setUrl(apiInfoContactUrl);
        contact.setEmail(apiInfoContactEmail);
        return new Info()
                .title(apiInfoTitle)
                .description(apiInfoDescription)
                .contact(contact)
                .license(mitLicense)
                .version(VersionProject.VERSION);
    }

}
