package com.patchradar.persistence.entity;

import com.patchradar.common.enums.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Local identity used for optional API-key access and audit.
 *
 * <p>Only a SHA-256 hash of an API key is ever stored: plaintext secrets never
 * reach the database.</p>
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class UserEntity extends BaseEntity {

    @Column(name = "username", nullable = false, length = 100)
    private String username;

    @Column(name = "display_name", length = 200)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 32)
    private UserRole role = UserRole.API_CLIENT;

    @Column(name = "api_key_hash", length = 128)
    private String apiKeyHash;

    @Column(name = "last_seen_at")
    private Instant lastSeenAt;
}
