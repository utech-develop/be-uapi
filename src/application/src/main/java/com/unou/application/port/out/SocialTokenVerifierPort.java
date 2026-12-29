package com.unou.application.port.out;

import com.unou.application.dto.command.SocialProvider;

/** Xác minh token do client lấy từ Google/Facebook và trả thông tin người dùng đã được nhà cung cấp xác nhận. */
public interface SocialTokenVerifierPort {

    /**
     * @throws com.unou.application.exception.SocialAuthenticationException token sai, hết hạn hoặc không cấp cho app này
     * @throws com.unou.application.exception.ApplicationException nhà cung cấp chưa được cấu hình hoặc không kết nối được
     */
    SocialProfile verify(SocialProvider provider, String token);

    /**
     * @param providerUid   id cố định của người dùng phía nhà cung cấp (Google {@code sub}, Facebook {@code id})
     * @param email         có thể null (Facebook không bắt buộc email)
     * @param emailVerified nhà cung cấp xác nhận email thuộc về người dùng
     */
    record SocialProfile(SocialProvider provider, String providerUid, String email, boolean emailVerified,
                         String displayName, String avatarUrl) {}
}
