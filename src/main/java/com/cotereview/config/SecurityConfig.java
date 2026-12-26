package com.cotereview.config;

import com.cotereview.user.UserService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
public class SecurityConfig {

    private static final String CSP = "default-src 'self'; img-src 'self' data:; "
            + "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; font-src https://fonts.gstatic.com; "
            + "frame-ancestors 'none'; base-uri 'self'; form-action 'self'";

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, ObjectProvider<ClientRegistrationRepository> clients,
                                    UserService users, LoginSession loginSession) throws Exception {
        // 화면(JS)이 XSRF-TOKEN 쿠키를 읽어 X-XSRF-TOKEN 헤더로 돌려보낸다.
        CsrfTokenRequestAttributeHandler csrfHandler = new CsrfTokenRequestAttributeHandler();
        csrfHandler.setCsrfRequestAttributeName(null);

        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(csrfHandler))
                .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(CSP)))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)));

        // google, github 프로필을 켰을 때만 소셜 로그인을 붙인다.
        if (clients.getIfAvailable() != null) {
            http.oauth2Login(oauth -> oauth
                    .loginPage("/")
                    .successHandler(socialLogin(users, loginSession))
                    .failureUrl("/#login-failed"));
        }
        return http.build();
    }

    private AuthenticationSuccessHandler socialLogin(UserService users, LoginSession loginSession) {
        return (request, response, authentication) -> {
            OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
            OAuth2User profile = token.getPrincipal();
            Long userId = users.signIn(token.getAuthorizedClientRegistrationId(), profile.getName(),
                    verifiedEmail(profile), displayName(profile));
            loginSession.start(userId, request, response);
            response.sendRedirect("/");
        };
    }

    private static String verifiedEmail(OAuth2User profile) {
        Object email = profile.getAttributes().get("email");
        boolean unverified = Boolean.FALSE.equals(profile.getAttributes().get("email_verified"));
        return email == null || unverified ? null : email.toString();
    }

    private static String displayName(OAuth2User profile) {
        for (String key : new String[] {"name", "login"}) {
            Object value = profile.getAttributes().get(key);
            if (value != null && !value.toString().isBlank()) {
                String name = value.toString();
                return name.length() > 100 ? name.substring(0, 100) : name;
            }
        }
        return "사용자";
    }
}
