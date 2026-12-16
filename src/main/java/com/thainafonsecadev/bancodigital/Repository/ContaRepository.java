package com.thainafonsecadev.bancodigital.Repository;

import com.thainafonsecadev.bancodigital.Model.Conta;
import com.thainafonsecadev.bancodigital.Model.StatusConta;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ContaRepository extends JpaRepository<Conta, UUID> {

    boolean existsByCliente_IdAndStatus(UUID clienteId, StatusConta status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Conta c where c.idConta = :id")
    Optional<Conta> findByIdForUpdate(@Param("id") UUID id);
}
