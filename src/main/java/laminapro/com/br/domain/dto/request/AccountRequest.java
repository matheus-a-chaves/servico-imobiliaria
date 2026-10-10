package laminapro.com.br.domain.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public class AccountRequest {

    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "Informe um e-mail válido.")
    private String email;

    @NotBlank(message = "A senha é obrigatória.")
    private String password;

    private String avatar;

    @NotNull(message = "A aceitação dos termos é obrigatória.")
    private Date termsAcceptedIn;


    public AccountRequest() {
    }

    public AccountRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public AccountRequest(String email, String password, String avatar, Date termsAcceptedIn) {
        this.email = email;
        this.password = password;
        this.avatar = avatar;
        this.termsAcceptedIn = termsAcceptedIn;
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
}
