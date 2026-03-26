package BancoDigital.Repository;

import BancoDigital.Model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

    public interface ClienteRepository extends JpaRepository<Client, UUID> {

    Optional<Client> findByCpfCnpj(String cpfCnpj);

}
