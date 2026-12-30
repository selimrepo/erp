package com.erplancers.erp.sales.order.domain;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;

/** Tax snapshots belong to a sales-order line and cannot drift after order creation. */
public class OrderLineTaxComponentLifecycleListener {
    @PrePersist
    public void validateInsert(OrderLineTaxComponent component) {
        if (component.getOrderLine() == null || component.getOrderLine().getOrder() == null)
            throw new IllegalStateException("Order-line tax component requires an order line and parent order");
        validateValues(component);
    }

    @PreUpdate
    public void preventUpdate(OrderLineTaxComponent component) {
        throw new IllegalStateException("Sales order tax snapshots are immutable");
    }

    @PreRemove
    public void preventDelete(OrderLineTaxComponent component) {
        throw new IllegalStateException("Sales order tax snapshots cannot be deleted; cancel the order instead");
    }

    private void validateValues(OrderLineTaxComponent component) {
        if (component.getName() == null || component.getName().isBlank()
                || component.getComponentType() == null || component.getRate() == null
                || component.getRate().signum() < 0 || component.getAmount() == null || component.getAmount() < 0)
            throw new IllegalStateException("Order-line tax component requires a name, type and non-negative rate and amount");
    }
}
