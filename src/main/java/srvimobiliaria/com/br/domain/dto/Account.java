package srvimobiliaria.com.br.domain.dto;

import java.util.Date;
import java.util.UUID;

public class Account {

    private UUID uuid;
    private String email;
    private String password;
    private boolean isActive;
    private Integer code;
    private String resetToken;
    private String resetTokenExpiry;
    private String avatar;
    private Date lastLogin;
    private Date termsAcceptedIn;
    private Date createdAt;
    private Date updatedAt;

    public Account() {
    }

    public Account(UUID uuid, String email, String password) {
        this.uuid = uuid;
        this.email = email;
        this.password = password;
    }

    public Account(UUID uuid, String email, String password, boolean isActive, Integer code,
                   String resetToken, String resetTokenExpiry, String avatar, Date lastLogin,
                   Date termsAcceptedIn, Date createdAt, Date updatedAt) {
        this.uuid = uuid;
        this.email = email;
        this.password = password;
        this.isActive = isActive;
        this.code = code;
        this.resetToken = resetToken;
        this.resetTokenExpiry = resetTokenExpiry;
        this.avatar = avatar;
        this.lastLogin = lastLogin;
        this.termsAcceptedIn = termsAcceptedIn;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getResetToken() {
        return resetToken;
    }

    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }

    public String getResetTokenExpiry() {
        return resetTokenExpiry;
    }

    public void setResetTokenExpiry(String resetTokenExpiry) {
        this.resetTokenExpiry = resetTokenExpiry;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Date getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(Date lastLogin) {
        this.lastLogin = lastLogin;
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
