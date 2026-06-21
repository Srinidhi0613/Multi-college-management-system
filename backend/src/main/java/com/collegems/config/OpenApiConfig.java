package com.collegems.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI collegeManagementOpenAPI() {
        Server localServer = new Server();
        localServer.setUrl("http://localhost:8080/api");
        localServer.setDescription("Local Development Server");

        Contact contact = new Contact();
        contact.setName("College Management System Team");
        contact.setEmail("support@collegems.com");

        License license = new License()
                .name("MIT License")
                .url("https://opensource.org/licenses/MIT");

        Info info = new Info()
                .title("Multi-College Management System API")
                .version("1.0.0")
                .description("REST API documentation for the Multi-College Management System. " +
                        "Provides endpoints to manage Colleges, Departments, Students, Faculty, " +
                        "Courses, Attendance and Results across a centralized SaaS dashboard.")
                .contact(contact)
                .license(license);

        return new OpenAPI()
                .info(info)
                .servers(List.of(localServer));
    }
}
