package laminapro.com.br.adapters.repositories;

import laminapro.com.br.adapters.entities.JpaAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaAccountRepository extends JpaRepository<JpaAccountEntity, UUID> {
    JpaAccountEntity findByEmail(String email);
}
