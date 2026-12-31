package com.erplancers.erp.finance.domain;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;

/** Tax snapshots are immutable children of an invoice once written. */
public class InvoiceTaxComponentLifecycleListener {
    @PrePersist
    public void validateInsert(InvoiceTaxComponent component) {
        if (component.getInvoice() == null)
            throw new IllegalStateException("Invoice tax component requires an invoice");
        validateValues(component);
    }

    @PreUpdate
    public void preventUpdate(InvoiceTaxComponent component) {
        throw new IllegalStateException("Invoice tax snapshots are immutable; issue a credit note or replacement invoice");
    }

    @PreRemove
    public void preventDelete(InvoiceTaxComponent component) {
        throw new IllegalStateException("Invoice tax snapshots cannot be deleted");
    }

    private void validateValues(InvoiceTaxComponent component) {
        if (component.getName() == null || component.getName().isBlank()
                || component.getComponentType() == null || component.getRate() == null
                || component.getRate().signum() < 0 || component.getAmount() == null || component.getAmount() < 0)
            throw new IllegalStateException("Invoice tax component requires a name, type and non-negative rate and amount");
    }
}
