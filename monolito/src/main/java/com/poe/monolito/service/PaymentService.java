package com.poe.monolito.service;

import com.poe.monolito.dto.InitiatePaymentRequest;
import com.poe.monolito.dto.PaymentResponse;
import com.poe.monolito.entity.Order;
import com.poe.monolito.entity.Payment;
import com.poe.monolito.entity.PaymentMethod;
import com.poe.monolito.entity.User;
import com.poe.monolito.entity.enums.OrderStatus;
import com.poe.monolito.entity.enums.PaymentProvider;
import com.poe.monolito.entity.enums.PaymentStatus;
import com.poe.monolito.repository.OrderRepository;
import com.poe.monolito.repository.PaymentMethodRepository;
import com.poe.monolito.repository.PaymentRepository;
import com.poe.monolito.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Transactional
    public PaymentResponse initiatePayment(InitiatePaymentRequest request) {
        User user = userRepository.findByIdAndActiveTrue(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada"));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("La orden no pertenece al usuario indicado");
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalArgumentException("La orden no está en estado PENDING para ser pagada");
        }

        PaymentMethod paymentMethod = resolvePaymentMethod(user.getId(), request.paymentMethodId());
        PaymentProvider provider = paymentMethod != null ? paymentMethod.getProvider() : PaymentProvider.PAYPAL;

        Payment payment = Payment.builder()
                .order(order)
                .user(user)
                .paymentMethod(paymentMethod)
                .provider(provider)
                .amount(order.getTotalAmount())
                .status(PaymentStatus.PENDING)
                .redirectUrl(provider.getRedirectUrl())
                .build();

        return mapToResponse(paymentRepository.save(payment));
    }

    @Transactional
    public PaymentResponse completePayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado"));

        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            return mapToResponse(payment);
        }

        if (payment.getStatus() == PaymentStatus.FAILED) {
            throw new IllegalArgumentException("No se puede completar un pago fallido");
        }

        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setCompletedAt(LocalDateTime.now());

        Order order = payment.getOrder();
        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);
        }

        return mapToResponse(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findTopByOrderIdOrderByCreatedAtDesc(orderId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró un pago para la orden indicada"));
        return mapToResponse(payment);
    }

    private PaymentMethod resolvePaymentMethod(Long userId, Long paymentMethodId) {
        if (paymentMethodId != null) {
            return paymentMethodRepository.findByIdAndUserIdAndActiveTrue(paymentMethodId, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Método de pago no encontrado o inactivo"));
        }
        return paymentMethodRepository.findFirstByUserIdAndIsDefaultTrueAndActiveTrue(userId)
                .orElse(null);
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getOrder().getOrderNumber(),
                payment.getUser().getId(),
                payment.getPaymentMethod() != null ? payment.getPaymentMethod().getId() : null,
                payment.getProvider(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getRedirectUrl(),
                payment.getCreatedAt(),
                payment.getCompletedAt()
        );
    }
}
