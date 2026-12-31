package com.erplancers.erp.common.workflow;

import com.erplancers.erp.finance.domain.Invoice;
import com.erplancers.erp.finance.domain.InvoiceTaxComponent;
import com.erplancers.erp.finance.domain.InvoiceTaxComponentLifecycleListener;
import com.erplancers.erp.sales.order.domain.Order;
import com.erplancers.erp.sales.order.domain.OrderLine;
import com.erplancers.erp.sales.order.domain.OrderLineTaxComponent;
import com.erplancers.erp.sales.order.domain.OrderLineTaxComponentLifecycleListener;
import com.erplancers.erp.procurement.domain.Purchase;
import com.erplancers.erp.procurement.domain.PurchaseDetail;
import com.erplancers.erp.procurement.domain.PurchaseDetailTaxComponent;
import com.erplancers.erp.procurement.domain.PurchaseDetailTaxComponentLifecycleListener;
import com.erplancers.erp.tax.domain.TaxComponentType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TaxComponentLifecycleListenerTest {
    @Test
    void invoiceTaxComponentsRequireParentAndCannotBeMutated() {
        InvoiceTaxComponent component = new InvoiceTaxComponent();
        component.setName("VAT");
        component.setComponentType(TaxComponentType.STANDARD);
        component.setRate(new BigDecimal("20"));
        component.setAmount(20L);
        InvoiceTaxComponentLifecycleListener listener = new InvoiceTaxComponentLifecycleListener();

        assertThrows(IllegalStateException.class, () -> listener.validateInsert(component));
        component.setInvoice(new Invoice());
        assertDoesNotThrow(() -> listener.validateInsert(component));
        assertThrows(IllegalStateException.class, () -> listener.preventUpdate(component));
        assertThrows(IllegalStateException.class, () -> listener.preventDelete(component));
    }

    @Test
    void orderLineTaxComponentsRequireAnOrderLineAndCannotBeMutated() {
        OrderLineTaxComponent component = new OrderLineTaxComponent();
        component.setName("VAT");
        component.setComponentType(TaxComponentType.STANDARD);
        component.setRate(new BigDecimal("20"));
        component.setAmount(20L);
        OrderLineTaxComponentLifecycleListener listener = new OrderLineTaxComponentLifecycleListener();

        assertThrows(IllegalStateException.class, () -> listener.validateInsert(component));
        Order order = new Order();
        OrderLine line = new OrderLine();
        line.setOrder(order);
        component.setOrderLine(line);
        assertDoesNotThrow(() -> listener.validateInsert(component));
        assertThrows(IllegalStateException.class, () -> listener.preventUpdate(component));
        assertThrows(IllegalStateException.class, () -> listener.preventDelete(component));
    }

    @Test
    void purchaseLineTaxComponentsRequireAParentAndCannotBeMutated() {
        PurchaseDetailTaxComponent component = new PurchaseDetailTaxComponent();
        component.setName("VAT");
        component.setComponentType(TaxComponentType.STANDARD);
        component.setRate(new BigDecimal("20"));
        component.setAmount(20L);
        PurchaseDetailTaxComponentLifecycleListener listener = new PurchaseDetailTaxComponentLifecycleListener();

        assertThrows(IllegalStateException.class, () -> listener.validateInsert(component));
        PurchaseDetail detail = new PurchaseDetail();
        detail.setPurchase(new Purchase());
        component.setPurchaseDetail(detail);
        assertDoesNotThrow(() -> listener.validateInsert(component));
        assertThrows(IllegalStateException.class, () -> listener.preventUpdate(component));
        assertThrows(IllegalStateException.class, () -> listener.preventDelete(component));
    }
}
