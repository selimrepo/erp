package com.erplancers.erp.procurement.domain;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;

/** Tax snapshots belong to a purchase line and cannot drift after purchase creation. */
public class PurchaseDetailTaxComponentLifecycleListener {
    @PrePersist
    public void validateInsert(PurchaseDetailTaxComponent component) {
        if (component.getPurchaseDetail() == null || component.getPurchaseDetail().getPurchase() == null)
            throw new IllegalStateException("Purchase tax component requires a purchase detail and parent purchase");
        validateValues(component);
    }

    @PreUpdate
    public void preventUpdate(PurchaseDetailTaxComponent component) {
        throw new IllegalStateException("Purchase tax snapshots are immutable");
    }

    @PreRemove
    public void preventDelete(PurchaseDetailTaxComponent component) {
        throw new IllegalStateException("Purchase tax snapshots cannot be deleted; use a purchase correction workflow");
    }

    private void validateValues(PurchaseDetailTaxComponent component) {
        if (component.getName() == null || component.getName().isBlank()
                || component.getComponentType() == null || component.getRate() == null
                || component.getRate().signum() < 0 || component.getAmount() == null || component.getAmount() < 0)
            throw new IllegalStateException("Purchase tax component requires a name, type and non-negative rate and amount");
    }
}
