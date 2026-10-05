package com.eventtix.user.auth;

import com.eventtix.user.entities.RefreshToken;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    @Modifying
    @Transactional
    @Query("UPDATE RefreshToken r set r.revoked = :revoked where r.user.id = :userId and r.userAgent = :userAgent")
    void updateRevokedByUserIdAndUserAgent(@Param("revoked") boolean revoked,@Param("userId") Integer userId, @Param("userAgent") String userAgent);

    void deleteByExpiryDateBefore(Instant expiryDateBefore);

    @Query("SELECT count(r)>0 FROM RefreshToken r WHERE r.token = :token " +
            "AND r.revoked = false " +
            "AND r.expiryDate > :now")
    boolean existsValidRefreshToken(@Param("token") String token, @Param("now") Instant now);
    @Query("SELECT r FROM RefreshToken r WHERE r.token = :token " +
            "AND r.revoked = false " +
            "AND r.expiryDate > :now")
    Optional<RefreshToken> getValidRefreshTokenByString(@Param("token") String token, @Param("now") Instant now);
}