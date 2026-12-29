package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.UserIdentityJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.IdentityProvider;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserIdentityJpaRepository extends JpaRepository<UserIdentityJpaEntity, Long> {
    Optional<UserIdentityJpaEntity> findByProviderAndProviderUid(IdentityProvider provider, String providerUid);
    List<UserIdentityJpaEntity> findByUserIdAndProviderInOrderByCreatedAtAsc(Long userId, Collection<IdentityProvider> providers);
    long deleteByUserIdAndProvider(Long userId, IdentityProvider provider);
}
