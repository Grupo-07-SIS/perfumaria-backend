package com.perfumaria.config;

import com.perfumaria.service.AuthLoaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuração central do Spring Security para autenticação JWT stateless.
 *
 * <p>Esta classe define toda a política de segurança da aplicação:</p>
 * <ul>
 *   <li>Quais endpoints são públicos e quais exigem autenticação</li>
 *   <li>Como o JWT é processado em cada requisição (via filtro customizado)</li>
 *   <li>Política de sessão, CORS e CSRF</li>
 *   <li>Algoritmo de hash de senha</li>
 * </ul>
 *
 * <p><b>Anotações utilizadas:</b></p>
 * <ul>
 *   <li>{@code @Configuration}: indica que esta classe contém definições de beans Spring</li>
 *   <li>{@code @EnableWebSecurity}: ativa a configuração do Spring Security via código Java</li>
 *   <li>{@code @EnableMethodSecurity}: habilita anotações de segurança nos métodos
 *       (ex: {@code @PreAuthorize("hasRole('ADMIN')")})</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguracao {

    @Autowired
    private AuthLoaderService authLoaderService;

    // AutenticacaoEntryPoint é registrado como @Component, o Spring injeta automaticamente
    @Autowired
    private AutenticacaoEntryPoint autenticacaoJwtEntryPoint;

        @Autowired
        private SegurancaErrorResponse errors;

        @org.springframework.beans.factory.annotation.Value("${cookie.secure:true}")
        private boolean cookieSecure;

    @Value("${spring.h2.console.enabled:false}")
    private boolean h2ConsoleEnabled;

    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    /**
     * URLs que não exigem autenticação (acesso público).
     *
     * <p>Inclui documentação da API (Swagger/OpenAPI), console do H2, endpoints
     * de login e rotas de erro — tudo que deve funcionar sem token JWT.</p>
     *
     * <p><b>Spring Security 7 (Spring Boot 4):</b> {@code AntPathRequestMatcher} foi removido.
     * Utilize {@code requestMatchers(String...)} diretamente com padrões Ant.</p>
     */
    private static final String[] URLS_PERMITIDAS = {
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/swagger-resources",
            "/swagger-resources/**",
            "/configuration/ui",
            "/configuration/security",
            "/api/public/**",
            "/api/public/authenticate",
            "/webjars/**",
            "/v3/api-docs/**",
            "/actuator/*",
            "/usuarios/login/**",
            "/usuarios/logout/**",
            "/error/**",
    };

    /**
     * Define a cadeia de filtros de segurança (Security Filter Chain).
     *
     * <p>Este é o bean mais importante da configuração. Ele define como cada
     * requisição HTTP é processada pelo Spring Security.</p>
     *
     * @param http objeto para construir as configurações de segurança HTTP
     * @return cadeia de filtros configurada
     * @throws Exception em caso de erro na configuração
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Desabilita restrição de X-Frame-Options para permitir o console H2 no browser.
                // Em produção, remova isso — o H2 console não deve ser exposto.
                .headers(headers -> {
                    if (h2ConsoleEnabled) {
                        headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable);
                    }
                })

                // Habilita CORS com a configuração definida em corsConfigurationSource()
                .cors(Customizer.withDefaults())

                // Proteção seletiva da nova operação; demais escritas por cookie são dívida legada.
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfRepository())
                        .csrfTokenRequestHandler(new org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler())
                        .requireCsrfProtectionMatcher(request -> "PUT".equals(request.getMethod())
                                && request.getRequestURI().equals(request.getContextPath() + "/usuarios/me/perguntas-seguranca")))

                // Define quais URLs são públicas e quais exigem autenticação
                .authorizeHttpRequests(authorize -> {
                    authorize.requestMatchers(HttpMethod.GET, "/auth/csrf").permitAll();
                    authorize.requestMatchers(HttpMethod.POST, "/auth/login", "/auth/logout",
                            "/auth/recuperacao-senha/iniciar", "/auth/recuperacao-senha/verificar", "/auth/recuperacao-senha/redefinir").permitAll();
                    if (h2ConsoleEnabled) {
                        authorize.requestMatchers("/h2-console/**", "/h2-console/*/**").permitAll();
                    }
                    authorize.requestMatchers(URLS_PERMITIDAS).permitAll();
                    authorize.anyRequest().authenticated();
                })

                // Configura o handler para erros de autenticação (token ausente/inválido → 401/403)
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(autenticacaoJwtEntryPoint)
                        .accessDeniedHandler((request, response, exception) -> errors.write(request, response, 403, "Operação não autorizada ou CSRF inválido.")))

                // Define política de sessão: STATELESS
                // O servidor NÃO cria nem armazena sessões HTTP.
                // Cada requisição é autenticada de forma independente pelo token JWT.
                // Isso torna a API escalável horizontalmente (sem estado compartilhado entre servidores).
                .sessionManagement(management -> management
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // Adiciona o filtro JWT ANTES do filtro padrão de autenticação por usuário/senha.
        // Isso garante que o token seja processado antes que o Spring Security tente
        // qualquer outro mecanismo de autenticação.
        http.addFilterBefore(jwtAuthenticationFilterBean(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configura o AuthenticationManager com o provider customizado.
     *
     * <p>O {@link AuthenticationManager} é o responsável por orquestrar a autenticação.
     * Aqui registramos nosso {@link AutenticacaoProvider}, que sabe validar credenciais
     * contra o banco de dados usando BCrypt.</p>
     */
    @Bean
    public AuthenticationManager authManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder =
                http.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.authenticationProvider(
                new AutenticacaoProvider(authLoaderService, passwordEncoder()));
        return authenticationManagerBuilder.build();
    }

    /**
     * Cria o filtro de autenticação JWT.
     *
     * <p>Este filtro intercepta todas as requisições e extrai/valida o token JWT
     * do header {@code Authorization: Bearer <token>}.</p>
     */
    @Bean
    public AutenticacaoFilter jwtAuthenticationFilterBean() {
        return new AutenticacaoFilter(authLoaderService, jwtAuthenticationUtilBean());
    }

    /**
     * Cria o gerenciador de tokens JWT.
     *
     * <p>Responsável por gerar, parsear e validar tokens JWT usando a biblioteca JJWT.</p>
     */
    @Bean
    public GerenciadorTokenJwt jwtAuthenticationUtilBean() {
        return new GerenciadorTokenJwt();
    }

    /**
     * Define o algoritmo de hash para senhas: BCrypt.
     *
     * <p>BCrypt é um algoritmo de hash adaptativo que inclui um "salt" aleatório
     * automaticamente, tornando cada hash único mesmo para senhas idênticas.
     * O fator de custo padrão é 10, o que torna ataques de força bruta computacionalmente caros.</p>
     *
     * <p><b>Nunca armazene senhas em texto puro.</b> Sempre use um hash seguro como BCrypt.</p>
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

        @Bean
        public org.springframework.security.web.csrf.CookieCsrfTokenRepository csrfRepository() {
                var repository = new org.springframework.security.web.csrf.CookieCsrfTokenRepository();
                repository.setHeaderName("X-CSRF-TOKEN");
                repository.setCookieCustomizer(cookie -> cookie.sameSite("Lax").httpOnly(true)
                        .secure(cookieSecure));
                return repository;
        }

        @Bean
        public org.springframework.web.filter.CorsFilter corsFilter() {
                var filter = new org.springframework.web.filter.CorsFilter(corsConfigurationSource());
                filter.setCorsProcessor(new org.springframework.web.cors.DefaultCorsProcessor() {
                        @Override
                        protected void rejectRequest(org.springframework.http.server.ServerHttpResponse response) {
                                response.setStatusCode(org.springframework.http.HttpStatus.FORBIDDEN);
                        }
                        @Override
                        public boolean processRequest(CorsConfiguration config, jakarta.servlet.http.HttpServletRequest request,
                                        jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
                                boolean permitido = super.processRequest(config, request, response);
                                if (!permitido) errors.write(request, response, 403, "Origem ou operação não autorizada.");
                                return permitido;
                        }
                });
                return filter;
        }

        @Bean
        public org.springframework.boot.web.servlet.FilterRegistrationBean<org.springframework.web.filter.CorsFilter> corsRegistration() {
                var registration = new org.springframework.boot.web.servlet.FilterRegistrationBean<>(corsFilter());
                registration.setEnabled(false); // CORS somente dentro da cadeia de segurança.
                return registration;
        }

    /**
     * Configura a política de CORS (Cross-Origin Resource Sharing).
     *
     * <p><b>Por que não usar {@code *} com cookies?</b><br>
     * Quando o frontend usa {@code withCredentials: true} (necessário para enviar cookies),
     * o navegador exige que o servidor informe uma origem específica em
     * {@code Access-Control-Allow-Origin}. O valor {@code *} é rejeitado pelo browser
     * nesse contexto — isso é uma regra do padrão CORS, não do Spring.</p>
     *
     * <p>As origens sao definidas por perfil em {@code app.cors.allowed-origins}
     * e podem ser sobrescritas pela variavel {@code CORS_ALLOWED_ORIGINS}.</p>
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuracao = new CorsConfiguration();

        if (allowedOrigins.isEmpty() || allowedOrigins.stream().anyMatch(s -> s.isBlank() || s.contains("*"))) {
            throw new IllegalArgumentException("CORS exige origens explícitas");
        }
        configuracao.setAllowedOrigins(allowedOrigins);

        // Necessário para que o browser envie/receba cookies nas requisições cross-origin
        configuracao.setAllowCredentials(true);

        configuracao.setAllowedMethods(Arrays.asList(
                HttpMethod.GET.name(),
                HttpMethod.POST.name(),
                HttpMethod.PUT.name(),
                HttpMethod.PATCH.name(),
                HttpMethod.DELETE.name(),
                HttpMethod.OPTIONS.name(),
                HttpMethod.HEAD.name(),
                HttpMethod.TRACE.name()
        ));

        // Permite todos os headers de requisição (Content-Type, Authorization etc.)
        configuracao.setAllowedHeaders(List.of("*"));

        // Expõe o header Content-Disposition para download de arquivos
        configuracao.setExposedHeaders(List.of(HttpHeaders.CONTENT_DISPOSITION, "Retry-After"));

        UrlBasedCorsConfigurationSource origem = new UrlBasedCorsConfigurationSource();
        origem.registerCorsConfiguration("/**", configuracao);

        return origem;
    }
}
