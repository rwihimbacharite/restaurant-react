package com.thereserve.restaurant.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "demo_integration_events")
public class DemoIntegrationEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 30)
    private String channel;
    @Column(nullable = false, length = 120)
    private String actor;
    @Column(length = 160)
    private String recipient;
    @Column(name = "payment_method", length = 30)
    private String paymentMethod;
    @Column(precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(length = 1000)
    private String message;
    @Column(name = "external_reference", length = 120)
    private String externalReference;
    @Column(nullable = false, length = 30)
    private String status = "simulated";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected DemoIntegrationEvent() { }
    public DemoIntegrationEvent(String channel, String actor, String recipient, String paymentMethod,
                                BigDecimal amount, String message, String externalReference) {
        this.channel = channel;
        this.actor = actor;
        this.recipient = recipient;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.message = message;
        this.externalReference = externalReference;
    }
    public Long getId() { return id; }
    public String getChannel() { return channel; }
    public String getActor() { return actor; }
    public String getRecipient() { return recipient; }
    public String getPaymentMethod() { return paymentMethod; }
    public BigDecimal getAmount() { return amount; }
    public String getMessage() { return message; }
    public String getExternalReference() { return externalReference; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
