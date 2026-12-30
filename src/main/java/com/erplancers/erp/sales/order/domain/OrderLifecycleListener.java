package com.erplancers.erp.sales.order.domain;

import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;

public class OrderLifecycleListener {
    @PostLoad @PostPersist
    public void capture(Order order) {
        order.setPersistedRelationshipFingerprint(relationshipFingerprint(order));
    }

    @PrePersist
    public void validateInsert(Order order) {
        if (!order.isOrderCreationValidated() || order.getOrderStatus() != OrderStatus.PROCESSING
                || order.getIdempotencyKey() == null || order.getIdempotencyPayloadHash() == null
                || !order.getIdempotencyPayloadHash().matches("[0-9a-f]{64}"))
            throw new IllegalStateException("Orders must enter the workflow in PROCESSING state");
    }

    @jakarta.persistence.PostPersist
    public void clearCreationAuthorization(Order order) { order.setOrderCreationValidated(false); }

    @PreUpdate
    public void validateTransition(Order order) {
        String previous = order.getPersistedWorkflowState();
        String current = order.getOrderStatus() == null ? null : order.getOrderStatus().name();
        if (previous != null && !previous.equals(current) && !order.isFulfillmentValidated())
            throw new IllegalStateException("Order fulfillment state can only change through the shipment/cancellation workflow");
        if (order.getPersistedRelationshipFingerprint() != null
                && !java.util.Objects.equals(order.getPersistedRelationshipFingerprint(), relationshipFingerprint(order))
                && !order.isInvoiceLinkValidated())
            throw new IllegalStateException("Order customer, shipping contact, currency and idempotency identity are immutable after creation");
    }

    @PostUpdate
    public void clearAuthorization(Order order) {
        order.setPersistedRelationshipFingerprint(relationshipFingerprint(order));
        order.setFulfillmentValidated(false);
        order.setInvoiceLinkValidated(false);
    }

    private String relationshipFingerprint(Order order) {
        return String.join("|",
                String.valueOf(order.getCustomer() == null ? null : order.getCustomer().getId()),
                String.valueOf(order.getShippingContact() == null ? null : order.getShippingContact().getId()),
                String.valueOf(order.getCurrency() == null ? null : order.getCurrency().getId()),
                String.valueOf(order.getIdempotencyKey()),
                String.valueOf(order.getIdempotencyPayloadHash()));
    }

    @PreRemove
    public void preventDelete(Order order) {
        throw new IllegalStateException("Sales orders are immutable business records and cannot be deleted");
    }
}
