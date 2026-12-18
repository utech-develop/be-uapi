package com.unou.application.usecase;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.exception.InvalidCredentialsException;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.AccountAlreadyExistsException;
import com.unou.application.port.in.AuthUseCase;
import com.unou.application.port.out.AuthPort;
import com.unou.application.port.out.AccessTokenPort;
import java.util.regex.Pattern;
import java.nio.charset.StandardCharsets;

public class AuthService implements AuthUseCase {
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{9,15}$");
    private static final long TOKEN_TTL_SECONDS = 3600;
    private final AuthPort auth;
    private final AccessTokenPort tokens;

    public AuthService(AuthPort auth, AccessTokenPort tokens) { this.auth = auth; this.tokens = tokens; }

    @Override
    public AuthResult registerCustomer(String phone, String password, String fullName) {
        String normalizedPhone = phone.strip();
        if (!PHONE.matcher(normalizedPhone).matches()) throw new ApplicationException("Số điện thoại không hợp lệ");
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) throw new ApplicationException("Mật khẩu phải có ít nhất 8 ký tự và tối đa 72 byte UTF-8");
        if (fullName.isBlank()) throw new ApplicationException("Họ tên không được để trống");
        if (auth.findByPhone(normalizedPhone).isPresent()) throw new AccountAlreadyExistsException();
        var account = auth.create(normalizedPhone, auth.hashPassword(password), fullName.strip());
        return session(account.publicAccount());
    }

    @Override
    public AuthResult loginCustomer(String phone, String password) {
        var user = authenticate(phone, password);
        if ("ADMIN".equals(user.accountType())) throw new InvalidCredentialsException();
        auth.recordLogin(user.id());
        return session(user.publicAccount());
    }

    @Override
    public AuthResult loginAdmin(String phone, String password) {
        var user = authenticate(phone, password);
        if (!"ADMIN".equals(user.accountType())) throw new InvalidCredentialsException();
        auth.recordLogin(user.id());
        return session(user.publicAccount());
    }

    private AuthPort.UserCredential authenticate(String phone, String password) {
        var user = auth.findByPhone(phone.strip()).orElseThrow(InvalidCredentialsException::new);
        if (!"ACTIVE".equals(user.status()) || !auth.matchesPassword(password, user.passwordHash())) throw new InvalidCredentialsException();
        return user;
    }

    @Override
    public AuthResult.Account me(long userId) {
        var user = auth.findById(userId).orElseThrow(InvalidCredentialsException::new);
        return user.publicAccount();
    }

    private AuthResult session(AuthResult.Account account, String token) {
        return new AuthResult(token, "Bearer", TOKEN_TTL_SECONDS, account);
    }

    private AuthResult session(com.unou.application.dto.result.AuthResult.Account account) {
        return session(account, tokens.issue(account.id(), account.accountType(), TOKEN_TTL_SECONDS));
    }
}
