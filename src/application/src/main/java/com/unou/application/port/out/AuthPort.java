package com.unou.application.port.out;

import com.unou.application.dto.result.AuthResult.Account;
import java.util.Optional;

public interface AuthPort {
    Optional<UserCredential> findByPhone(String phone);
    Optional<UserCredential> findById(long id);
    UserCredential create(String phone, String passwordHash, String fullName);
    String hashPassword(String rawPassword);
    boolean matchesPassword(String rawPassword, String encodedPassword);
    void recordLogin(long userId);
    record UserCredential(long id, String phone, String fullName, String accountType, String passwordHash, String status) {
        public Account publicAccount() { return new Account(id, phone, fullName, accountType); }
    }
}
