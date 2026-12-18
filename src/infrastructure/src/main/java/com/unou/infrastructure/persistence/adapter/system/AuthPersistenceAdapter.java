package com.unou.infrastructure.persistence.adapter.system;

import com.unou.application.port.out.AuthPort;
import com.unou.infrastructure.persistence.entity.system.UserJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.AccountType;
import com.unou.infrastructure.persistence.repository.system.UserJpaRepository;
import java.util.Optional;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthPersistenceAdapter implements AuthPort {
    private final UserJpaRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override public Optional<UserCredential> findByPhone(String phone) { return users.findByPhone(phone).map(this::credential); }
    @Override public Optional<UserCredential> findById(long id) { return users.findById(id).map(this::credential); }

    @Override
    public UserCredential create(String phone, String passwordHash, String fullName) {
        var user = new UserJpaEntity();
        user.setPhone(phone);
        user.setPasswordHash(passwordHash);
        user.setFullName(fullName);
        user.setAccountType(AccountType.PERSONAL);
        return credential(users.save(user));
    }

    @Override public String hashPassword(String rawPassword) { return encoder.encode(rawPassword); }
    @Override public boolean matchesPassword(String rawPassword, String encodedPassword) { return encodedPassword != null && encoder.matches(rawPassword, encodedPassword); }
    @Override public void recordLogin(long userId) {
        var user = users.findById(userId).orElseThrow();
        user.setLastLoginAt(Instant.now());
        users.save(user);
    }
    private UserCredential credential(UserJpaEntity user) {
        return new UserCredential(user.getId(), user.getPhone(), user.getFullName(), user.getAccountType().name(), user.getPasswordHash(), user.getStatus().name());
    }
}
