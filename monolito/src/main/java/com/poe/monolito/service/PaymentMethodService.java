package com.poe.monolito.service;

import com.poe.monolito.dto.PaymentMethodRequest;
import com.poe.monolito.dto.PaymentMethodResponse;
import com.poe.monolito.entity.PaymentMethod;
import com.poe.monolito.entity.User;
import com.poe.monolito.entity.enums.PaymentProvider;
import com.poe.monolito.repository.PaymentMethodRepository;
import com.poe.monolito.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<PaymentMethodResponse> getUserPaymentMethods(Long userId) {
        return paymentMethodRepository.findByUserIdAndActiveTrueOrderByIsDefaultDescIdAsc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public PaymentMethodResponse createPaymentMethod(Long userId, PaymentMethodRequest request) {
        User user = userRepository.findByIdAndActiveTrue(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        List<PaymentMethod> existing = paymentMethodRepository.findByUserIdAndActiveTrueOrderByIsDefaultDescIdAsc(userId);
        boolean shouldBeDefault = Boolean.TRUE.equals(request.isDefault()) || existing.isEmpty();

        if (shouldBeDefault) {
            clearDefaultForUser(existing);
        }

        PaymentMethod method = PaymentMethod.builder()
                .user(user)
                .provider(PaymentProvider.PAYPAL)
                .alias(request.alias())
                .accountLabel(request.accountLabel())
                .isDefault(shouldBeDefault)
                .active(true)
                .build();

        return mapToResponse(paymentMethodRepository.save(method));
    }

    @Transactional
    public PaymentMethodResponse setDefaultPaymentMethod(Long userId, Long methodId) {
        PaymentMethod target = paymentMethodRepository.findByIdAndUserIdAndActiveTrue(methodId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Método de pago no encontrado"));

        List<PaymentMethod> existing = paymentMethodRepository.findByUserIdAndActiveTrueOrderByIsDefaultDescIdAsc(userId);
        clearDefaultForUser(existing);

        target.setIsDefault(true);
        return mapToResponse(paymentMethodRepository.save(target));
    }

    @Transactional
    public void deletePaymentMethod(Long userId, Long methodId) {
        PaymentMethod target = paymentMethodRepository.findByIdAndUserIdAndActiveTrue(methodId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Método de pago no encontrado"));

        target.setActive(false);
        target.setIsDefault(false);
        paymentMethodRepository.save(target);
    }

    private void clearDefaultForUser(List<PaymentMethod> methods) {
        for (PaymentMethod method : methods) {
            if (Boolean.TRUE.equals(method.getIsDefault())) {
                method.setIsDefault(false);
                paymentMethodRepository.save(method);
            }
        }
    }

    private PaymentMethodResponse mapToResponse(PaymentMethod method) {
        return new PaymentMethodResponse(
                method.getId(),
                method.getUser().getId(),
                method.getProvider(),
                method.getAlias(),
                method.getAccountLabel(),
                method.getIsDefault(),
                method.getCreatedAt()
        );
    }
}
