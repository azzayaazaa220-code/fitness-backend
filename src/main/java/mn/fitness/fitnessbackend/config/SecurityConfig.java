package mn.fitness.fitnessbackend.config;

import mn.fitness.fitnessbackend.auth.AppUserRepository;
import mn.fitness.fitnessbackend.security.JwtAuthenticationFilter;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.http.MediaType;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            AppUserRepository appUserRepository) {

        return email -> appUserRepository.findByEmail(email)
                .map(user -> User.withUsername(user.getEmail())
                        .password(user.getPassword())
                        .authorities("ROLE_" + normalizeRole(user.getRole()))
                        .build())
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter>
    jwtFilterRegistration(JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:*",
                "http://127.0.0.1:*",
                "http://192.168.*.*:*",
                "http://10.*.*.*:*"
        ));

        configuration.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter)
            throws Exception {

        http
                .cors(cors -> cors.configurationSource(
                        corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) -> {
                    String authorization = request.getHeader("Authorization");
                    String authenticationHint = authorization == null
                            || authorization.isBlank()
                            ? "Authorization header is missing"
                            : "Bearer credentials were not accepted";
                    LOGGER.warn("Unauthorized request: {} {} ({})",
                            request.getMethod(), request.getRequestURI(),
                            authenticationHint);
                            writeSecurityError(
                                    response,
                                    HttpServletResponse.SC_UNAUTHORIZED,
                                    "Unauthorized",
                                    "Authentication is required or the token is invalid"
                            );
                        })
                        .accessDeniedHandler((request, response, exception) -> {
                            LOGGER.warn("Forbidden request: {} {}",
                                    request.getMethod(), request.getRequestURI());
                            writeSecurityError(
                                    response,
                                    HttpServletResponse.SC_FORBIDDEN,
                                    "Forbidden",
                                    "An administrator role is required"
                            );
                        }))

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                        // Нэвтрэх, бүртгүүлэх
                        .requestMatchers("/api/auth/**").permitAll()

                        // Гишүүн бүртгэх
                        .requestMatchers(HttpMethod.POST, "/api/members").authenticated()

                        // Нэвтэрсэн хэрэглэгч зөвхөн өөрийн гишүүний профайл харна
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/members/me")
                        .hasAnyRole("USER", "ADMIN")
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/members/me")
                        .hasAnyRole("USER", "ADMIN")

                        // Идэвхтэй багцууд хэрэглэгчид, бүх багц админд
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/memberships",
                                "/api/memberships/**",
                                "/api/membership-plans",
                                "/api/membership-plans/**")
                        .hasAnyRole("USER", "ADMIN")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/memberships",
                                "/api/membership-plans")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/memberships/**",
                                "/api/membership-plans/**")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/memberships/**",
                                "/api/membership-plans/**")
                        .hasRole("ADMIN")

                        // Төлбөрийн түүх ба хүсэлт
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/payments/pending",
                                "/api/payment-requests/pending")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/payments/my",
                                "/api/payment-requests/my")
                        .hasRole("USER")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/payments/*/receipt",
                                "/api/payment-requests/*/receipt")
                        .hasAnyRole("USER", "ADMIN")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/payments/*/receipt",
                                "/api/payment-requests/*/receipt")
                        .hasRole("USER")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/payments",
                                "/api/payment-requests")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/payments/**",
                                "/api/payment-requests/**")
                        .hasAnyRole("USER", "ADMIN")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/payments",
                                "/api/payment-requests")
                        .hasRole("USER")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/payments/*/approve",
                                "/api/payments/*/reject",
                                "/api/payment-requests/*/approve",
                                "/api/payment-requests/*/reject"
                        )
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/payments/*/approve",
                                "/api/payments/*/reject",
                                "/api/payment-requests/*/approve",
                                "/api/payment-requests/*/reject")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/payments/**",
                                "/api/payment-requests/**")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/payments/**",
                                "/api/payment-requests/**")
                        .hasRole("ADMIN")

                        // Мэдээ унших бүх нэвтэрсэн хэрэглэгчид, удирдлага зөвхөн ADMIN
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/news",
                                "/api/news/**")
                        .hasAnyRole("USER", "ADMIN")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/news",
                                "/api/admin/news")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/news/**",
                                "/api/admin/news/**")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/news/**",
                                "/api/admin/news/**")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/news/**",
                                "/api/admin/news/**")
                        .hasRole("ADMIN")

                        // Тайлан зөвхөн ADMIN-д
                        .requestMatchers("/api/reports/**").hasRole("ADMIN")

                        // Нэвтэрсэн USER болон ADMIN хуваарь харна
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/workouts",
                                "/api/workouts/**"
                        )
                        .hasAnyRole("USER", "ADMIN")

                        // USER болон ADMIN дасгалжуулагчийн мэдээлэл харна
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/trainers",
                                "/api/trainers/**"
                        )
                        .hasAnyRole("USER", "ADMIN")

                        // Зөвхөн ADMIN дасгалжуулагч нэмнэ, засна, устгана
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/trainers",
                                "/api/trainers/**"
                        )
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/trainers/**"
                        )
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/trainers/**"
                        )
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/trainers/**"
                        )
                        .hasRole("ADMIN")

                        // Бусад API зөвхөн ADMIN
                        .requestMatchers("/api/**").hasRole("ADMIN")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    private void writeSecurityError(
            HttpServletResponse response,
            int status,
            String error,
            String message) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(
                "{\"status\":" + status
                        + ",\"error\":\"" + error
                        + "\",\"message\":\"" + message + "\"}"
        );
    }

    private static String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return "USER";
        }
        String normalized = role.trim().toUpperCase(java.util.Locale.ROOT);
        return normalized.startsWith("ROLE_")
                ? normalized.substring("ROLE_".length())
                : normalized;
    }
}
