package com.erplancers.erp.common.workflow;

import com.erplancers.erp.common.security.domain.ErpPolicy;
import com.erplancers.erp.common.security.domain.ErpUser;
import com.erplancers.erp.common.security.repository.ErpAccessRuleRepository;
import com.erplancers.erp.common.security.repository.ErpUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StockMovementAuthorizationIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ErpUserRepository users;
    @Autowired ErpAccessRuleRepository policies;
    @Autowired PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        policies.deleteAll();
        users.deleteAll();
        ErpUser operator = new ErpUser();
        operator.setUsername("inventory-operator");
        operator.setPassword(passwordEncoder.encode("inventory-pass"));
        operator.setLevel("USER");
        operator.getRoles().add("INVENTORY");
        users.save(operator);

        allow("INVENTORY", "order", "WRITE");
        allow("INVENTORY", "product-stock-location", "WRITE");
        allow("INVENTORY", "purchase", "WRITE");
        allow("INVENTORY", "stock-item", "WRITE");
        // Deliberately do not grant stock-movement WRITE.
    }

    @Test
    void salesOrderCreationRequiresStockMovementWritePermission() throws Exception {
        mvc.perform(post("/api/workflows/sales/orders")
                        .with(httpBasic("inventory-operator", "inventory-pass"))
                        .contentType("application/json")
                        .content("""
                                {
                                  "idempotencyKey": "auth-sales-order",
                                  "customerId": 1,
                                  "shippingContactId": 1,
                                  "currencyId": 1,
                                  "storeId": 1,
                                  "lines": [
                                    {"productId": 1, "quantity": 1, "unitPrice": 100}
                                  ],
                                  "createInvoice": false
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void receiveAllPurchaseLinesRequiresStockMovementWritePermission() throws Exception {
        mvc.perform(post("/api/workflows/procurement/purchases/1/receive")
                        .with(httpBasic("inventory-operator", "inventory-pass"))
                        .param("storeId", "1")
                        .contentType("application/json")
                        .content("""
                                {"idempotencyKey": "auth-purchase-receipt"}
                                """))
                .andExpect(status().isForbidden());
    }

    private void allow(String role, String resource, String action) {
        ErpPolicy policy = new ErpPolicy();
        policy.setRole(role);
        policy.setModule("*");
        policy.setResource(resource);
        policy.setAction(action);
        policy.setEffect(ErpPolicy.PolicyEffect.ALLOW);
        policies.save(policy);
    }
}
