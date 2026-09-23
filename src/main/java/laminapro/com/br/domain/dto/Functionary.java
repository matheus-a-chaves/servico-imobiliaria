package laminapro.com.br.domain.dto;

import java.util.UUID;

public class Functionary {
    private UUID uuid;
    private String cpf;
    private String name;
    private String active;
    private Address address;
    private String accountId;
    private String phoneNumber;
    private FunctionaryProfile functionaryProfile;

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getActive() {
        return active;
    }

    public void setActive(String active) {
        this.active = active;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public FunctionaryProfile getFunctionaryProfile() {
        return functionaryProfile;
    }

    public void setFunctionaryProfile(FunctionaryProfile functionaryProfile) {
        this.functionaryProfile = functionaryProfile;
    }

}
