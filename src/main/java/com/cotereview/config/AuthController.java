package com.cotereview.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 로그인 화면에 어떤 버튼을 보여줄지 알려준다. */
@RestController
public class AuthController {

    public record AuthOptions(List<String> providers, boolean localLogin) {}

    private final AuthOptions options;

    public AuthController(ObjectProvider<ClientRegistrationRepository> clients, Environment environment) {
        List<String> providers = new ArrayList<>();
        if (clients.getIfAvailable() instanceof Iterable<?> registrations) {
            for (Object registration : registrations) {
                if (registration instanceof ClientRegistration client) providers.add(client.getRegistrationId());
            }
        }
        boolean local = Arrays.asList(environment.getActiveProfiles()).contains("local");
        this.options = new AuthOptions(providers, local);
    }

    @GetMapping("/api/auth/options")
    public AuthOptions options() {
        return options;
    }
}
