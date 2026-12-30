package com.erplancers.erp.procurement.domain;

import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;

public class PurchaseLifecycleListener {
    @PostLoad @PostPersist
    public void capture(Purchase purchase) {
        purchase.setPersistedRelationshipFingerprint(relationshipFingerprint(purchase));
        purchase.setPersistedWorkflowState(purchase.getStatus());
    }

    @PrePersist
    public void validateInsert(Purchase purchase) {
        if (!purchase.isPurchaseCreationValidated() || (!"ORDERED".equals(purchase.getStatus()) && !"DRAFT".equals(purchase.getStatus()))
                || purchase.getIdempotencyKey() == null || purchase.getIdempotencyPayloadHash() == null
                || !purchase.getIdempotencyPayloadHash().matches("[0-9a-f]{64}"))
            throw new IllegalStateException("Purchases must start as DRAFT or ORDERED");
    }

    @jakarta.persistence.PostPersist
    public void clearCreationAuthorization(Purchase purchase) { purchase.setPurchaseCreationValidated(false); }

    @PreUpdate
    public void validateTransition(Purchase purchase) {
        String previous = purchase.getPersistedWorkflowState();
        String current = purchase.getStatus();
        if (previous != null && !previous.equals(current) && !purchase.isReceiptValidated())
            throw new IllegalStateException("Purchase receipt state can only change through the goods-receipt workflow");
        if (purchase.getPersistedRelationshipFingerprint() != null
                && !java.util.Objects.equals(purchase.getPersistedRelationshipFingerprint(), relationshipFingerprint(purchase)))
            throw new IllegalStateException("Purchase supplier, store, currency and idempotency identity are immutable after creation");
    }

    @PostUpdate
    public void clearAuthorization(Purchase purchase) {
        purchase.setPersistedRelationshipFingerprint(relationshipFingerprint(purchase));
        purchase.setPersistedWorkflowState(purchase.getStatus());
        purchase.setReceiptValidated(false);
    }

    private String relationshipFingerprint(Purchase purchase) {
        return String.join("|",
                String.valueOf(purchase.getSupplier() == null ? null : purchase.getSupplier().getId()),
                String.valueOf(purchase.getStore() == null ? null : purchase.getStore().getId()),
                String.valueOf(purchase.getCurrency() == null ? null : purchase.getCurrency().getId()),
                String.valueOf(purchase.getIdempotencyKey()),
                String.valueOf(purchase.getIdempotencyPayloadHash()));
    }

    @PreRemove
    public void preventDelete(Purchase purchase) {
        if (!"DRAFT".equals(purchase.getStatus()))
            throw new IllegalStateException("Received purchases cannot be deleted");
    }
}
