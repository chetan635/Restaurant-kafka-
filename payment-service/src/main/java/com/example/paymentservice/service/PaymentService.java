package com.example.paymentservice.service;

import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.entity.PaymentStatus;
import com.example.paymentservice.events.OrderAcceptedEvent;
import com.example.paymentservice.events.PaymentFailedEvent;
import com.example.paymentservice.events.PaymentSucceededEvent;
import com.example.paymentservice.exception.DuplicatePaymentException;
import com.example.paymentservice.exception.InvalidPaymentException;
import com.example.paymentservice.exception.PaymentNotFoundException;
import com.example.paymentservice.kafka.PaymentEventProducer;
import com.example.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer eventProducer;

    @Transactional
    public void processPayment(OrderAcceptedEvent event) {
        log.info("Processing payment for order {} and customer {}", event.getOrderId(), event.getCustomerId());

        // 1. Idempotency Check
        if (paymentRepository.existsByOrderId(event.getOrderId())) {
            log.warn("Duplicate payment event received for order {}. Skipping.", event.getOrderId());
            return;
        }

        // 2. Process Payment (Simulating logic: if amount is 999.00 or customerId is 99, fail. Else succeed)
        boolean isSuccess = true;
        String failureReason = null;
        BigDecimal amount = event.getTotalAmount() != null ? event.getTotalAmount() : BigDecimal.ZERO;

        if (amount.compareTo(new BigDecimal("999.00")) == 0 || (event.getCustomerId() != null && event.getCustomerId() == 99)) {
            isSuccess = false;
            failureReason = "Card declined - Insufficient funds";
        }

        Payment payment;
        if (isSuccess) {
            payment = Payment.builder()
                    .orderId(event.getOrderId())
                    .customerId(event.getCustomerId())
                    .amount(amount)
                    .paymentMethod("CREDIT_CARD")
                    .transactionId(UUID.randomUUID().toString())
                    .status(PaymentStatus.SUCCESS)
                    .build();

            Payment saved = paymentRepository.save(payment);
            log.info("Payment succeeded for order: {}, transaction: {}", saved.getOrderId(), saved.getTransactionId());

            // Publish success event
            eventProducer.publishPaymentSucceeded(PaymentSucceededEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .orderId(saved.getOrderId())
                    .customerId(saved.getCustomerId())
                    .restaurantId(event.getRestaurantId())
                    .amount(saved.getAmount())
                    .transactionId(saved.getTransactionId())
                    .paidAt(saved.getCreatedAt())
                    .build());
        } else {
            payment = Payment.builder()
                    .orderId(event.getOrderId())
                    .customerId(event.getCustomerId())
                    .amount(amount)
                    .paymentMethod("CREDIT_CARD")
                    .status(PaymentStatus.FAILED)
                    .failureReason(failureReason)
                    .build();

            Payment saved = paymentRepository.save(payment);
            log.warn("Payment failed for order: {}, reason: {}", saved.getOrderId(), saved.getFailureReason());

            // Publish failure event
            eventProducer.publishPaymentFailed(PaymentFailedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .orderId(saved.getOrderId())
                    .customerId(saved.getCustomerId())
                    .amount(saved.getAmount())
                    .reason(saved.getFailureReason())
                    .failedAt(saved.getCreatedAt() != null ? saved.getCreatedAt() : Instant.now())
                    .build());
        }
    }

    // Admin APIs Support
    @Transactional(readOnly = true)
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment record not found for order id: " + orderId));
    }

    @Transactional
    public Payment refundPayment(Long orderId) {
        Payment payment = getPaymentByOrderId(orderId);

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new InvalidPaymentException("Only successful payments can be refunded. Current status is: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        Payment refunded = paymentRepository.save(payment);
        log.info("Refunded transaction {} for order {}", refunded.getTransactionId(), refunded.getOrderId());
        return refunded;
    }
}
