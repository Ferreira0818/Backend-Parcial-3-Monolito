package com.poe.monolito.repository;

import com.poe.monolito.entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {
    List<PaymentMethod> findByUserIdAndActiveTrueOrderByIsDefaultDescIdAsc(Long userId);
    Optional<PaymentMethod> findByIdAndUserIdAndActiveTrue(Long id, Long userId);
    Optional<PaymentMethod> findFirstByUserIdAndIsDefaultTrueAndActiveTrue(Long userId);
}
