package com.trycore.evm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI evmManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EVM Management API")
                        .description("REST API for managing projects, activities and Earned Value Management "
                                + "(EVM) dashboards. Provides CRUD operations and consolidated project metrics "
                                + "(PV, EV, CV, SV, CPI, SPI, EAC, VAC) computed with BigDecimal precision.")
                        .version("v1")
                        .contact(new Contact().name("EVM Management Team"))
                        .license(new License().name("Proprietary")));
    }
}
