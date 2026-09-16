package com.andreemeilioc.eunoia_e_comm.core.configs.security;

import com.andreemeilioc.eunoia_e_comm.accounts.models.enums.RoleNameEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.HttpBasicConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.ExceptionTranslationFilter;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.Objects;

@Configuration
@EnableWebSecurity(debug = true)
@EnableMethodSecurity
public class AppSecurityConfig {

    @Autowired
    private FilterRegistrationBean<JwtValidationFilter> jwtValidationFilterFilterRegistrationBean;

    @Bean
    public AppAuthenticationEntryPoint appAuthenticationEntryPoint(){
        return new AppAuthenticationEntryPoint();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http){
        http
                .authorizeHttpRequests(requests ->
                        requests
                                // AUTHENTICATION
                                .requestMatchers("/api/auth/**").permitAll()

                                // ACCOUNTS
                                .requestMatchers(
                                        "/api/accounts/*/blacklist",
                                        "/api/accounts/*/unblacklist",
                                        "/api/accounts/nonActive/logs",
                                        "/api/accounts/role**"
                                ).hasRole(RoleNameEnum.ROLE_ADMIN.simpleName())
                                .requestMatchers("/api/accounts/**").authenticated()

                                // PRODUCTS
                                .requestMatchers(HttpMethod.GET, "/api/products/account").hasRole(RoleNameEnum.ROLE_SELLER.simpleName())
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/products/**"
                                ).permitAll()
                                .requestMatchers("/api/products/**").hasRole(RoleNameEnum.ROLE_SELLER.simpleName())

                                // REVIEW PRODUCTS
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/review-products/**"
                                ).permitAll()
                                .requestMatchers("/api/review-products/**").hasRole(RoleNameEnum.ROLE_CUSTOMER.simpleName())

                                // CARTS
                                .requestMatchers("/api/carts/**").hasRole(RoleNameEnum.ROLE_CUSTOMER.simpleName())

                                // SHIPMENTS
                                .requestMatchers(HttpMethod.GET, "/api/shipments/**").permitAll()
                                .requestMatchers("/api/shipments/**").hasRole(RoleNameEnum.ROLE_ADMIN.simpleName())

                                // PAYMENTS
                                .requestMatchers(HttpMethod.GET, "/api/payments/**").permitAll()
                                .requestMatchers("/api/payments/**").hasRole(RoleNameEnum.ROLE_ADMIN.simpleName())

                                // DISCOUNTS
                                .requestMatchers(HttpMethod.GET, "/api/discounts/**").permitAll()
                                .requestMatchers("/api/discounts/**").hasRole(RoleNameEnum.ROLE_SELLER.simpleName())

                                // CATEGORIES
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/categories/**"
                                ).permitAll()
                                .requestMatchers("/api/categories/*/products/**").hasAnyRole(
                                        RoleNameEnum.ROLE_ADMIN.simpleName(),
                                        RoleNameEnum.ROLE_SELLER.simpleName()
                                )
                                .requestMatchers("/api/categories/**").hasRole(RoleNameEnum.ROLE_ADMIN.simpleName())

                                // ORDERS
                                .requestMatchers(
                                        "/api/orders/*/status/update",
                                        "/api/orders/status/*/document/**"
                                ).hasRole(RoleNameEnum.ROLE_SELLER.simpleName())
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/orders/**"
                                ).hasAnyRole(
                                        RoleNameEnum.ROLE_CUSTOMER.simpleName(),
                                        RoleNameEnum.ROLE_SELLER.simpleName()
                                )
                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/orders/**"
                                ).hasAnyRole(
                                        RoleNameEnum.ROLE_CUSTOMER.simpleName()
                                )
                                .requestMatchers("/api/orders/**").authenticated()

                                // WISHLISTS
                                .requestMatchers("/api/wishlists/**").hasRole(RoleNameEnum.ROLE_CUSTOMER.simpleName())

                                // INVENTORY AUDITS
                                .requestMatchers("/api/inventory-audits/**").hasRole(RoleNameEnum.ROLE_SELLER.simpleName())

                                // MERCHANTS ONBOARDING
                                .requestMatchers("/api/merchants/onboarding/register").permitAll()
                                .requestMatchers(
                                        "/api/merchants/onboarding/me",
                                        "/api/merchants/onboarding/request"
                                ).authenticated()
                                .requestMatchers("/api/merchants/onboarding/**").hasRole(RoleNameEnum.ROLE_ADMIN.simpleName())

                                .anyRequest().permitAll()
                )
                .httpBasic(HttpBasicConfigurer::disable)
                .csrf(CsrfConfigurer::disable)
                .cors(CorsConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(handler ->
                        handler
                                .authenticationEntryPoint(appAuthenticationEntryPoint())
                                .accessDeniedHandler(new AppAccessDeniedHandler()))
                .addFilterAfter(Objects.requireNonNull(jwtValidationFilterFilterRegistrationBean.getFilter()), ExceptionTranslationFilter.class);

        return http.build();
    }
}
