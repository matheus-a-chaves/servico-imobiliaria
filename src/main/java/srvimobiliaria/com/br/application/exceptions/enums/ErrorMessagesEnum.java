package srvimobiliaria.com.br.application.exceptions.enums;


public enum ErrorMessagesEnum {

    MSE001("MSE001", "Erro, email já está cadastrado."),
    MSE002("MSE002", "Erro ao cadastrar conta."),
    MSE003("MSE003", "Conta não encontrada."),
    MSE004("MSE004", "Email ou senha inválidos."),
    MSE005("MSE005", "Erro interno do servidor."),
    MSE006("MSE006", "Sessão expirada ou inválida. Faça login novamente."),
    MSE007("MSE007", "Erro ao gerar a sessão."),
    MSE008("MSE008", "Muitas tentativas de login. Tente novamente em alguns minutos.");

    private final String code;
    private final String message;

    ErrorMessagesEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

}
