package br.com.agroalert.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AgroAlert API")
                        .description("""
                                # AgroAlert - Plataforma de Monitoramento Agroclimático
                                
                                API REST para monitoramento climático de propriedades rurais, geração de alertas
                                inteligentes e suporte à tomada de decisão do agricultor.
                                
                                ## Autenticação
                                Use o endpoint `POST /auth/login` para obter um token JWT.
                                Inclua o token no header: `Authorization: Bearer <token>`
                                
                                ## Funcionalidades
                                - Gestão de agricultores e propriedades
                                - Coleta e consulta de dados climáticos
                                - Geração automática de alertas baseados em regras
                                - IA para análise e recomendações
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipe AgroAlert")
                                .email("suporte@agroalert.com.br"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Desenvolvimento"),
                        new Server().url("https://api.agroalert.com.br").description("Produção")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT obtido via POST /auth/login")));
    }
}
