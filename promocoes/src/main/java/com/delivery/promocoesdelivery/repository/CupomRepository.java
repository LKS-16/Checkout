package com.delivery.promocoesdelivery.repository;

import com.delivery.promocoesdelivery.entity.Cupom;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CupomRepository extends JpaRepository<Cupom, Long> {
    Optional<Cupom> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    /** Incremento atômico: só incrementa se ainda houver usos disponíveis. */
    @Modifying
    @Query("update Cupom c set c.usosAtuais = c.usosAtuais + 1 "
            + "where c.id = :id and (c.usosMaximos is null or c.usosAtuais < c.usosMaximos)")
    int consumirUso(@Param("id") Long id);
}
