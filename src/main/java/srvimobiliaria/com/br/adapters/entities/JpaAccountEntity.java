package srvimobiliaria.com.br.adapters.entities;

import jakarta.persistence.*;
import srvimobiliaria.com.br.domain.dto.Account;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

@Table(name = "CONTA")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JpaAccountEntity {
    @Id
    @GeneratedValue
    @Column(name = "ID_CONTA", nullable = false, unique = true)
    private UUID uuid;

    @Column(name = "EMAIL", nullable = false, unique = true)
    private String email;

    @Column(name = "SENHA", nullable = false)
    private String password;

    @Column(name = "ATIVO", nullable = false)
    private boolean isActive = true;

    @Column(name = "CODIGO")
    private Integer code;

    @Column(name = "RESET_TOKEN")
    private String resetToken;

    @Column(name = "RESET_TOKEN_EXPIRY")
    private String resetTokenExpiry;

    @Column(name = "AVATAR")
    private String avatar;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_LOGIN")
    private Date lastLogin;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "TERMS_ACCEPTED_IN")
    private Date termsAcceptedIn;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "INSERT_AT", nullable = false)
    private Date createdAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_AT", nullable = false)
    private Date updatedAt;

    public JpaAccountEntity(Account account) {
        this.uuid = account.getUuid();
        this.email = account.getEmail();
        this.password = account.getPassword();
        this.isActive = account.isActive();
        this.code = account.getCode();
        this.resetToken = account.getResetToken();
        this.resetTokenExpiry = account.getResetTokenExpiry();
        this.avatar = account.getAvatar();
        this.lastLogin = account.getLastLogin();
        this.termsAcceptedIn = account.getTermsAcceptedIn();
        this.createdAt = account.getCreatedAt();
        this.updatedAt = account.getUpdatedAt();
    }

    @PrePersist
    protected void onCreate() {
        final Date now = new Date();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = new Date();
    }
}
