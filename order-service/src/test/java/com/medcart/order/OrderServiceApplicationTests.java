package com.medcart.order;

import com.medcart.order.client.InventoryClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
class OrderServiceApplicationTests {

    @MockBean
    private InventoryClient inventoryClient;

    @Test
    void contextLoads() {
    }
}
