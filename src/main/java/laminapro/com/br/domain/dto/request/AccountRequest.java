package laminapro.com.br.domain.dto.request;


public class AccountRequest {

    private String email;
    private String password;


    public AccountRequest() {
    }

    public AccountRequest(String email, String password) {
        this.email = email;
        this.password = password;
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
}
