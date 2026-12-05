package srvimobiliaria.com.br.adapters.entities;

import jakarta.persistence.*;
import srvimobiliaria.com.br.domain.dto.Imobiliaria;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Date;
import java.util.UUID;

@Table(name = "IMOBILIARIA")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JpaImobiliariaEntity {

    @Id
    @GeneratedValue
    @Column(name = "ID_BARBEARIA", nullable = false, unique = true)
    private UUID uuid;

    @Column(name = "CNPJ", nullable = false, unique = true)
    private String cnpj;

    @Column(name = "EMAIL", nullable = false, unique = true)
    private String email;

    @Column(name = "NOME", nullable = false)
    private String name;

    @Column(name = "TELEFONE", nullable = false)
    private String phone;

    @Column(name = "INSERT_AT", nullable = false)
    private Date insertAt;

    @Column(name = "UPDATE_AT", nullable = false)
    private Date updateAt;

    @Column(name = "ENDERECO", nullable = false)
    private String endereco;


    public JpaImobiliariaEntity(
            Imobiliaria imobiliaria
    ) {
        this.uuid = imobiliaria.getUuid();
        this.cnpj = imobiliaria.getCnpj();
        this.email = imobiliaria.getEmail();
        this.name = imobiliaria.getName();
        this.phone = imobiliaria.getPhone();
        this.insertAt = imobiliaria.getInsertAt();
        this.updateAt = imobiliaria.getUpdateAt();
        this.endereco = imobiliaria.getEndereco();
    }
}
