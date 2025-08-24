package com.ead.authuser.configs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cloud.function.context.FunctionCatalog;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class LogFunctions {

    private final Logger logger = LoggerFactory.getLogger(LogFunctions.class);

    @Bean("available-functions")
    ApplicationRunner logFunctions(FunctionCatalog catalog) {
        return args -> {
            var names = catalog.getNames(null); // todas as Function/Consumer/Supplier
            logger.info("[LOG FUNCTIONS] Available functions: {} ", names);
        };
    }

}
