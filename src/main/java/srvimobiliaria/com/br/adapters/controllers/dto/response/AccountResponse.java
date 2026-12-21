package srvimobiliaria.com.br.adapters.controllers.dto.response;

import java.util.Date;
import java.util.UUID;

public class AccountResponse {

    private UUID uuid;
    private String email;
    private String password;
    private boolean isActive;
    private String avatar;
    private Date termsAcceptedIn;
    private Date createdAt;
    private Date updatedAt;

    public AccountResponse() {
    }

    public AccountResponse(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public AccountResponse(UUID uuid, String email, String password, boolean isActive, String avatar,
                           Date termsAcceptedIn, Date createdAt, Date updatedAt) {
        this.uuid = uuid;
        this.email = email;
        this.password = password;
        this.isActive = isActive;
        this.avatar = avatar;
        this.termsAcceptedIn = termsAcceptedIn;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Date getTermsAcceptedIn() {
        return termsAcceptedIn;
    }

    public void setTermsAcceptedIn(Date termsAcceptedIn) {
        this.termsAcceptedIn = termsAcceptedIn;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
