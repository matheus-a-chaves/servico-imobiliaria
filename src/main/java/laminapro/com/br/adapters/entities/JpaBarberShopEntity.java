package laminapro.com.br.adapters.entities;

import jakarta.persistence.*;
import laminapro.com.br.domain.dto.BarberShop;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Date;
import java.util.UUID;

@Table(name = "BARBEARIA")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JpaBarberShopEntity {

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

    @Column(name = "OBSERVACAO", nullable = false)
    private String observation;

    @Column(name = "INSERT_AT", nullable = false)
    private Date insertAt;

    @Column(name = "UPDATE_AT", nullable = false)
    private Date updateAt;

    @Column(name = "ENDERECO", nullable = false)
    private String endereco;


    public JpaBarberShopEntity(
            BarberShop barberShop
    ) {
        this.uuid = barberShop.getUuid();
        this.cnpj = barberShop.getCnpj();
        this.email = barberShop.getEmail();
        this.name = barberShop.getName();
        this.phone = barberShop.getPhone();
        this.observation = barberShop.getObservation();
        this.insertAt = barberShop.getInsertAt();
        this.updateAt = barberShop.getUpdateAt();
        this.endereco = barberShop.getEndereco();
    }
}
