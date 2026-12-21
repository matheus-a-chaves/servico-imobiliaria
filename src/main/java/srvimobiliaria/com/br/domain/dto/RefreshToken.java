package srvimobiliaria.com.br.domain.dto;

import java.util.Date;
import java.util.UUID;

public class RefreshToken {

    private UUID uuid;
    private UUID accountUuid;
    private String tokenHash;
    private Date expiresAt;
    private Date revokedAt;
    private Date createdAt;

    public RefreshToken() {
    }

    public RefreshToken(UUID accountUuid, String tokenHash, Date expiresAt) {
        this.accountUuid = accountUuid;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    public RefreshToken(UUID uuid, UUID accountUuid, String tokenHash, Date expiresAt,
                        Date revokedAt, Date createdAt) {
        this.uuid = uuid;
        this.accountUuid = accountUuid;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.revokedAt = revokedAt;
        this.createdAt = createdAt;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public UUID getAccountUuid() {
        return accountUuid;
    }

    public void setAccountUuid(UUID accountUuid) {
        this.accountUuid = accountUuid;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public Date getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Date expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Date getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(Date revokedAt) {
        this.revokedAt = revokedAt;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

}
