package com.unou.infrastructure.external.social;

import com.unou.application.dto.command.SocialProvider;
import com.unou.application.port.out.SocialTokenVerifierPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SocialTokenVerifierAdapter implements SocialTokenVerifierPort {
    private final GoogleIdTokenVerifier google;
    private final FacebookAccessTokenVerifier facebook;

    @Override
    public SocialProfile verify(SocialProvider provider, String token) {
        return switch (provider) {
            case GOOGLE -> google.verify(token);
            case FACEBOOK -> facebook.verify(token);
        };
    }
}
