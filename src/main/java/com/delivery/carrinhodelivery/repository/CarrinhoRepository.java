package com.delivery.carrinhodelivery.repository;

import com.delivery.carrinhodelivery.entity.Carrinho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CarrinhoRepository extends JpaRepository<Carrinho, UUID> {

    Optional<Carrinho> findByIdUsuario(UUID idUsuario);

    boolean existsByIdUsuario(UUID idUsuario);

    void deleteByIdUsuario(UUID idUsuario);
}
