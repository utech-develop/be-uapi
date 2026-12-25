package com.unou.infrastructure.persistence.adapter.system;

import com.unou.application.dto.command.BusinessSignupCommand;
import com.unou.application.dto.result.SignupCompletionResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.out.BusinessSignupPort;
import com.unou.infrastructure.persistence.entity.organization.CompanyJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.EmployeeJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.SaleAgentJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.SaleInviteJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyRole;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyType;
import com.unou.infrastructure.persistence.entity.organization.enums.EmployeeStatus;
import com.unou.infrastructure.persistence.entity.organization.enums.SaleInviteStatus;
import com.unou.infrastructure.persistence.entity.organization.enums.SaleAgentStatus;
import com.unou.infrastructure.persistence.entity.system.OtpJpaEntity;
import com.unou.infrastructure.persistence.entity.system.SignupJpaEntity;
import com.unou.infrastructure.persistence.entity.system.UserIdentityJpaEntity;
import com.unou.infrastructure.persistence.entity.system.UserRoleJpaEntity;
import com.unou.infrastructure.persistence.entity.system.UserJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.AccountType;
import com.unou.infrastructure.persistence.entity.system.enums.IdentityProvider;
import com.unou.infrastructure.persistence.entity.system.enums.OtpPurpose;
import com.unou.infrastructure.persistence.entity.system.enums.SignupAccountType;
import com.unou.infrastructure.persistence.entity.system.enums.SignupStatus;
import com.unou.infrastructure.persistence.repository.organization.CompanyJpaRepository;
import com.unou.infrastructure.persistence.repository.organization.EmployeeJpaRepository;
import com.unou.infrastructure.persistence.repository.organization.SaleInviteJpaRepository;
import com.unou.infrastructure.persistence.repository.organization.SaleAgentJpaRepository;
import com.unou.infrastructure.persistence.repository.system.OtpJpaRepository;
import com.unou.infrastructure.persistence.repository.system.SignupJpaRepository;
import com.unou.infrastructure.persistence.repository.system.UserIdentityJpaRepository;
import com.unou.infrastructure.persistence.repository.system.UserJpaRepository;
import com.unou.infrastructure.persistence.repository.system.SystemRoleJpaRepository;
import com.unou.infrastructure.persistence.repository.system.UserRoleJpaRepository;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class BusinessSignupPersistenceAdapter implements BusinessSignupPort {
    private final SignupJpaRepository signups;
    private final OtpJpaRepository otps;
    private final UserJpaRepository users;
    private final UserIdentityJpaRepository identities;
    private final CompanyJpaRepository companies;
    private final EmployeeJpaRepository employees;
    private final SaleInviteJpaRepository saleInvites;
    private final SaleAgentJpaRepository saleAgents;
    private final SystemRoleJpaRepository roles;
    private final UserRoleJpaRepository userRoles;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override @Transactional
    public long createPending(BusinessSignupCommand c, String phone, String otpHash, Instant now, Instant otpExpiresAt) {
        if (users.findByPhone(phone).isPresent()) throw new ApplicationException("Số này đã có tài khoản. Chọn Đăng nhập ở trên.");
        if ("INDIVIDUAL".equalsIgnoreCase(c.accountType()) && c.inviteCode() != null && !c.inviteCode().isBlank())
            validateInvite(c.inviteCode().strip().toUpperCase(Locale.ROOT), now);
        var current = signups.findFirstByPhoneAndStatusOrderByCreatedAtDesc(phone, SignupStatus.PENDING);
        // saveAndFlush: Hibernate chạy INSERT trước UPDATE khi flush, nếu chỉ save() thì đơn mới
        // đụng unique index uq_sys_signup_pending_phone trong lúc đơn cũ vẫn là PENDING.
        current.ifPresent(s -> { s.setStatus(SignupStatus.CANCELLED); signups.saveAndFlush(s); });
        var otp = new OtpJpaEntity(); otp.setPhone(phone); otp.setPurpose(OtpPurpose.REGISTER);
        otp.setCodeHash(otpHash); otp.setExpiresAt(otpExpiresAt); otp.setMaxAttempts((short) 5);
        var savedOtp = otps.save(otp);
        var signup = new SignupJpaEntity();
        signup.setAccountType(SignupAccountType.valueOf(c.accountType().toUpperCase(Locale.ROOT)));
        signup.setPhone(phone); signup.setFullName(c.fullName().strip()); signup.setEmail(c.email().strip());
        signup.setCompanyName(c.companyName() == null ? null : c.companyName().strip());
        signup.setCompanyType(c.companyType() == null || c.companyType().isBlank() ? null : CompanyType.valueOf(c.companyType()));
        signup.setInviteCode(c.inviteCode()); signup.setOtpId(savedOtp.getId()); signup.setTermsAcceptedAt(now);
        signup.setIp(parseIp(c.ip())); signup.setUserAgent(c.userAgent()); signup.setExpiresAt(now.plusSeconds(1800));
        return signups.save(signup).getId();
    }

    @Override @Transactional
    public SignupCompletionResult confirm(long signupId, String code, Instant now) {
        var signup = signups.findById(signupId).orElseThrow(() -> new ApplicationException("Đơn đăng ký không tồn tại hoặc đã hết hạn."));
        if (signup.getStatus() != SignupStatus.PENDING || !signup.getExpiresAt().isAfter(now)) {
            signup.setStatus(SignupStatus.EXPIRED); signups.save(signup);
            throw new ApplicationException("Đơn đăng ký đã hết hạn. Vui lòng đăng ký lại.");
        }
        var otp = otps.findById(signup.getOtpId()).orElseThrow(() -> new ApplicationException("Mã xác thực không hợp lệ."));
        if (otp.getConsumedAt() != null || !otp.getExpiresAt().isAfter(now) || otp.getAttempts() >= otp.getMaxAttempts())
            throw new ApplicationException("Mã chưa đúng. Kiểm tra lại tin nhắn hoặc bấm Gửi lại mã.");
        if (!encoder.matches(code, otp.getCodeHash())) {
            otps.incrementAttempts(otp.getId());
            throw new ApplicationException("Mã chưa đúng. Kiểm tra lại tin nhắn hoặc bấm Gửi lại mã.");
        }
        if (users.findByPhone(signup.getPhone()).isPresent()) throw new ApplicationException("Số này đã có tài khoản. Chọn Đăng nhập ở trên.");
        var user = new UserJpaEntity(); user.setPhone(signup.getPhone()); user.setEmail(signup.getEmail());
        user.setFullName(signup.getFullName()); user.setAccountType(AccountType.valueOf(signup.getAccountType().name())); user.setPhoneVerifiedAt(now);
        var savedUser = users.saveAndFlush(user);
        var identity = new UserIdentityJpaEntity(); identity.setUserId(savedUser.getId()); identity.setProvider(IdentityProvider.PHONE);
        identity.setProviderUid(signup.getPhone()); identity.setEmail(signup.getEmail()); identity.setDisplayName(signup.getFullName());
        identities.save(identity);
        var role = roles.findByCode(signup.getAccountType().name())
                .orElseThrow(() -> new ApplicationException("Chưa cấu hình role cho loại tài khoản."));
        var userRole = new UserRoleJpaEntity(); userRole.setUserId(savedUser.getId()); userRole.setRoleId(role.getId()); userRoles.save(userRole);
        Long companyId = null;
        if (signup.getAccountType() == SignupAccountType.BUSINESS_OWNER) {
            var company = new CompanyJpaEntity(); company.setSlug(slug(signup.getCompanyName())); company.setName(signup.getCompanyName());
            company.setCompanyType(signup.getCompanyType()); company.setOwnerUserId(savedUser.getId()); company.setEmail(signup.getEmail());
            company.setCreatedBy(savedUser.getId()); company.setVerificationStatus(com.unou.infrastructure.persistence.entity.organization.enums.VerificationStatus.UNVERIFIED);
            var savedCompany = companies.saveAndFlush(company); companyId = savedCompany.getId();
            var owner = new EmployeeJpaEntity(); owner.setCompany(savedCompany); owner.setUserId(savedUser.getId());
            owner.setCode("OWNER"); owner.setFullName(signup.getFullName()); owner.setPhone(signup.getPhone());
            owner.setEmail(signup.getEmail()); owner.setAccessRole(CompanyRole.OWNER); owner.setStatus(EmployeeStatus.ACTIVE);
            employees.save(owner);
            signup.setCompanyId(companyId);
        } else if (signup.getInviteCode() != null && !signup.getInviteCode().isBlank()) {
            var invite = validateInvite(signup.getInviteCode().strip().toUpperCase(Locale.ROOT), now);
            invite.setUsedCount(invite.getUsedCount() + 1);
            saleInvites.save(invite);
            var agent = new SaleAgentJpaEntity(); agent.setCompany(invite.getCompany()); agent.setUserId(savedUser.getId());
            agent.setInviteId(invite.getId()); agent.setCommissionPercent(invite.getCommissionPercent());
            agent.setStatus(SaleAgentStatus.ACTIVE); agent.setJoinedAt(now); saleAgents.save(agent);
            companyId = invite.getCompany().getId();
            signup.setCompanyId(companyId);
        }
        otp.setConsumedAt(now); otps.save(otp); signup.setUserId(savedUser.getId()); signup.setStatus(SignupStatus.COMPLETED);
        signup.setCompletedAt(now); signups.save(signup);
        return new SignupCompletionResult(savedUser.getId(), companyId, signup.getAccountType().name());
    }

    private String slug(String name) {
        String base = java.text.Normalizer.normalize(name, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        return (base.isBlank() ? "company" : base).substring(0, Math.min(base.isBlank() ? 7 : base.length(), 60)) + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
    private java.net.InetAddress parseIp(String value) {
        if (value == null || value.isBlank()) return null;
        try { return java.net.InetAddress.getByName(value); } catch (java.net.UnknownHostException e) { return null; }
    }
    private SaleInviteJpaEntity validateInvite(String code, Instant now) {
        var invite = saleInvites.lockByCode(code).orElseThrow(() -> new ApplicationException("Không tìm thấy doanh nghiệp có mã này. Để trống nếu chưa có mã."));
        if (invite.getStatus() != SaleInviteStatus.ACTIVE || (invite.getExpiresAt() != null && !invite.getExpiresAt().isAfter(now))
                || (invite.getMaxUses() != null && invite.getUsedCount() >= invite.getMaxUses()))
            throw new ApplicationException("Mã mời đã hết hạn hoặc không còn lượt sử dụng.");
        return invite;
    }
}
