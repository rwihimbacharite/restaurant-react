package com.thereserve.restaurant.service;

import com.thereserve.restaurant.dto.DemoIntegrationRequest;
import com.thereserve.restaurant.dto.DemoIntegrationResponse;
import com.thereserve.restaurant.model.DemoIntegrationEvent;
import com.thereserve.restaurant.repository.DemoIntegrationEventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class DemoIntegrationService {
    private static final Set<String> CHANNELS = Set.of(
            "email", "sms", "push", "payment", "payment_refund", "calendar_sync",
            "pos_sync", "maps_lookup", "reminder", "staff_alert");
    private static final Set<String> PAYMENT_METHODS = Set.of("card_token", "mobile_money", "digital_wallet");
    private final DemoIntegrationEventRepository eventRepository;

    public DemoIntegrationService(DemoIntegrationEventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public DemoIntegrationResponse simulate(String channel, DemoIntegrationRequest request, String actor) {
        String normalized = channel.toLowerCase(Locale.ROOT);
        if (!CHANNELS.contains(normalized)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported local demo channel");
        }
        String method = request.paymentMethod() == null ? null : request.paymentMethod().toLowerCase(Locale.ROOT);
        if (Set.of("payment", "payment_refund").contains(normalized)) {
            if (request.amount() == null || request.amount().signum() <= 0
                    || method == null || !PAYMENT_METHODS.contains(method)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "A positive amount and supported tokenized payment method are required");
            }
        }
        DemoIntegrationEvent event = eventRepository.save(new DemoIntegrationEvent(normalized, actor,
                request.recipient(), method, request.amount(), request.message(), request.externalReference()));
        return toResponse(event);
    }

    @Transactional(readOnly = true)
    public List<DemoIntegrationResponse> getEvents() {
        return eventRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    private DemoIntegrationResponse toResponse(DemoIntegrationEvent event) {
        return new DemoIntegrationResponse(event.getId(), event.getChannel(), event.getActor(), event.getRecipient(),
                event.getPaymentMethod(), event.getAmount(), event.getMessage(), event.getExternalReference(),
                event.getStatus(), true, "Local demo adapter (no external provider)", event.getCreatedAt());
    }
}
