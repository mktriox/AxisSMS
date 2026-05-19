package com.mktriox.axissms.transfer.repository;

import com.mktriox.axissms.sales.entity.PaymentMethodEntity;
import com.mktriox.axissms.sales.enums.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface  PaymentMethodRepository extends JpaRepository<PaymentMethodEntity, Long> {

    Optional<PaymentMethodEntity> findByCode(String code);

    List<PaymentMethodEntity> findByActiveTrueOrderByDisplayOrderAsc();

    boolean existsByCode(String code);

    List<PaymentMethodEntity> findByRequiresAuthorizationTrue();

}
