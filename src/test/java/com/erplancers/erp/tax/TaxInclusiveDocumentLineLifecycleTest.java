package com.erplancers.erp.tax;

import com.erplancers.erp.inventory.product.domain.Product;
import com.erplancers.erp.procurement.domain.Purchase;
import com.erplancers.erp.procurement.domain.PurchaseDetail;
import com.erplancers.erp.procurement.domain.Supplier;
import com.erplancers.erp.procurement.domain.PurchaseDetailLifecycleListener;
import com.erplancers.erp.sales.order.domain.Order;
import com.erplancers.erp.sales.order.domain.OrderLine;
import com.erplancers.erp.sales.order.domain.OrderStatus;
import com.erplancers.erp.sales.order.domain.OrderLineLifecycleListener;
import com.erplancers.erp.tax.domain.TaxPolicy;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaxInclusiveDocumentLineLifecycleTest {
    @Test
    void acceptsTaxInclusiveSalesLineWhereUnitPriceIsGross() {
        TaxPolicy policy = inclusivePolicy();
        Order order = new Order();
        order.setOrderStatus(OrderStatus.PROCESSING);
        OrderLine line = new OrderLine();
        line.setOrder(order);
        line.setProduct(new Product());
        line.setQuantity(1L);
        line.setUnitPrice(11_900L);
        line.setLineTotal(11_900L);
        line.setTaxAmount(1_900L);
        line.setTaxPolicy(policy);

        assertThatCode(() -> new OrderLineLifecycleListener().validate(line))
                .doesNotThrowAnyException();
    }

    @Test
    void acceptsTaxInclusivePurchaseLineWherePriceIsGross() {
        Supplier supplier = new Supplier();
        Purchase purchase = new Purchase();
        purchase.setSupplier(supplier);
        PurchaseDetail line = new PurchaseDetail();
        line.setPurchase(purchase);
        line.setSupplier(supplier);
        line.setProduct(new Product());
        line.setQuantity(1L);
        line.setPrice(11_900L);
        line.setLineTotal(11_900L);
        line.setTaxAmount(1_900L);
        line.setTaxPolicy(inclusivePolicy());

        assertThatCode(() -> new PurchaseDetailLifecycleListener().validate(line))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsTaxAmountGreaterThanTaxInclusiveGrossAmount() {
        Order order = new Order();
        order.setOrderStatus(OrderStatus.PROCESSING);
        OrderLine line = new OrderLine();
        line.setOrder(order);
        line.setProduct(new Product());
        line.setQuantity(1L);
        line.setUnitPrice(100L);
        line.setLineTotal(100L);
        line.setTaxAmount(101L);
        line.setTaxPolicy(inclusivePolicy());

        assertThatThrownBy(() -> new OrderLineLifecycleListener().validate(line))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("tax-inclusive/exclusive policy");
    }

    private TaxPolicy inclusivePolicy() {
        TaxPolicy policy = new TaxPolicy();
        policy.setTaxInclusive(true);
        return policy;
    }
}
