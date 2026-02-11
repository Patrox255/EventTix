package com.eventtix.repositories;

import com.eventtix.entities.user.RefreshToken;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.swing.text.html.Option;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    @Modifying
    @Transactional
    @Query("UPDATE RefreshToken r set r.revoked = :revoked where r.user.id = :userId and r.userAgent = :userAgent")
    void updateRevokedByUserIdAndUserAgent(@Param("revoked") boolean revoked,@Param("userId") Integer userId, @Param("userAgent") String userAgent);

    void deleteByExpiryDateBefore(Instant expiryDateBefore);

    @Query("SELECT count(r)>0 FROM RefreshToken r WHERE r.token = :token " +
            "AND r.revoked = false " +
            "AND r.expiryDate > CURRENT_TIMESTAMP")
    boolean existsValidRefreshToken(String token);
    @Query("SELECT r FROM RefreshToken r WHERE r.token = :token " +
            "AND r.revoked = false " +
            "AND r.expiryDate > CURRENT_TIMESTAMP")
    Optional<RefreshToken> getValidRefreshTokenByString(String token);
}