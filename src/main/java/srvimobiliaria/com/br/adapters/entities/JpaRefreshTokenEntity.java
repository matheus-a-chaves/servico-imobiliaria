package srvimobiliaria.com.br.adapters.entities;

import jakarta.persistence.*;
import srvimobiliaria.com.br.domain.dto.RefreshToken;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

@Table(name = "REFRESH_TOKEN", indexes = @Index(name = "IDX_REFRESH_TOKEN_CONTA", columnList = "ID_CONTA"))
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JpaRefreshTokenEntity {
    @Id
    @GeneratedValue
    @Column(name = "ID_REFRESH_TOKEN", nullable = false, unique = true)
    private UUID uuid;

    @Column(name = "ID_CONTA", nullable = false)
    private UUID accountUuid;

    @Column(name = "TOKEN_HASH", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "EXPIRES_AT", nullable = false)
    private Date expiresAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REVOKED_AT")
    private Date revokedAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "INSERT_AT", nullable = false)
    private Date createdAt;

    public JpaRefreshTokenEntity(RefreshToken refreshToken) {
        this.uuid = refreshToken.getUuid();
        this.accountUuid = refreshToken.getAccountUuid();
        this.tokenHash = refreshToken.getTokenHash();
        this.expiresAt = refreshToken.getExpiresAt();
        this.revokedAt = refreshToken.getRevokedAt();
        this.createdAt = refreshToken.getCreatedAt();
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = new Date();
        }
    }
}
