package com.andreemeilioc.eunoia_e_comm.core.configs.security;

import com.andreemeilioc.eunoia_e_comm.accounts.models.enums.RoleNameEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.HttpBasicConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.ExceptionTranslationFilter;

import java.util.Objects;

@Configuration
@EnableWebSecurity(debug = true)
public class AppSecurityConfig {

    @Autowired
    private FilterRegistrationBean<JwtValidationFilter> jwtValidationFilterFilterRegistrationBean;

    @Bean
    @Order(1)
    public SecurityFilterChain authSecurityFilterChain(HttpSecurity http){
        http
                .securityMatcher(
                        "/api/auth/**",
                        "/api/merchants/onboarding/register"
                )
                .authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
                .httpBasic(HttpBasicConfigurer::disable)
                .csrf(CsrfConfigurer::disable)
                .cors(CorsConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http){
        http
                .securityMatcher(
                        "/api/accounts/**",
                        "/api/discounts/**",
                        "/api/categories/**",
                        "/api/products/**",
                        "/api/review-products/**",
                        "/api/carts/**",
                        "/api/shipments/**",
                        "/api/payments/**",
                        "/api/orders/**",
                        "/api/wishlists/**",
                        "/api/inventory-audits/**",
                        "/api/merchants/onboarding/**"
                )
                .authorizeHttpRequests(requests ->
                        requests
                                .requestMatchers("/api/accounts/profile/**").authenticated()
                                .requestMatchers("/api/accounts/role/add/**", "/api/accounts/role/remove/**").authenticated()
                                .requestMatchers("/api/accounts/role/**").hasAnyRole(RoleNameEnum.ROLE_ADMIN.name().substring(5))
                                .requestMatchers("/api/accounts/address/**").authenticated()

//                                .requestMatchers(HttpMethod.POST, "/api/discounts/**")
//                                .hasAnyRole(
//                                        RoleNameEnum.ROLE_ADMIN.name().substring(5),
//                                        RoleNameEnum.ROLE_SELLER.name().substring(5)
//                                )
//                                .requestMatchers(HttpMethod.PUT, "/api/discounts/**")
//                                .hasAnyRole(
//                                        RoleNameEnum.ROLE_ADMIN.name().substring(5),
//                                        RoleNameEnum.ROLE_SELLER.name().substring(5)
//                                )
//                                .requestMatchers(HttpMethod.DELETE, "/api/discounts/**")
//                                .hasAnyRole(
//                                        RoleNameEnum.ROLE_ADMIN.name().substring(5),
//                                        RoleNameEnum.ROLE_SELLER.name().substring(5)
//                                )

                                .requestMatchers(HttpMethod.GET, "/api/discounts/**").permitAll()
                                .anyRequest().permitAll()
                )
                .httpBasic(HttpBasicConfigurer::disable)
                .csrf(CsrfConfigurer::disable)
                .cors(CorsConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(handler ->
                        handler.authenticationEntryPoint(new AppAuthenticationEntryPoint())
                                .accessDeniedHandler(new AppAccessDeniedHandler()))
                .addFilterAfter(Objects.requireNonNull(jwtValidationFilterFilterRegistrationBean.getFilter()), ExceptionTranslationFilter.class);

        return http.build();
    }

}
