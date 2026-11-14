package com.perfumaria.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI perfumariaOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .schemaRequirement("recoveryToken", new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.HEADER).name("X-Recuperacao-Token")
                        .description("Capability opaca limitada à fase de recuperação; nunca JWT/SecurityContext"))
                .info(new Info()
                        .title("Perfumaria API")
                        .description("Documentacao da API REST da Perfumaria")
                        .version("v1")
                        .contact(new Contact()
                                .name("Grupo 07 - SIS"))
                        .license(new License()
                                .name("Uso academico")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .schemaRequirement(securitySchemeName,
                        new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT"))
                .tags(List.of(
                        new Tag().name("Autenticação").description("Endpoints de login e logout com JWT"),
                        new Tag().name("Clientes").description("CRUD de clientes da perfumaria"),
                        new Tag().name("Funcionários").description("CRUD de funcionarios (vendedores, gerentes)"),
                        new Tag().name("Fornecedores").description("CRUD de fornecedores de produtos"),
                        new Tag().name("Produtos").description("CRUD de perfumes e cosmeticos"),
                        new Tag().name("Categorias").description("CRUD de categorias de produtos (Masculino, Feminino, Unissex)"),
                        new Tag().name("Endereços").description("CRUD de enderecos vinculados a clientes, funcionarios e fornecedores"),
                        new Tag().name("Vendas").description("Registro, consulta e gerenciamento de vendas"),
                        new Tag().name("Decants Preço").description("Tabela de precos de decants (2ml, 3ml, 5ml, 10ml) por produto"),
                        new Tag().name("Organizações").description("CRUD de organizacoes (lojas/filiais)"),
                        new Tag().name("Dashboard").description("Indicadores, graficos e metricas de desempenho em tempo real")
                ));
    }
}
