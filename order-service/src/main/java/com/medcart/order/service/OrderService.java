package com.medcart.order.service;

import com.medcart.order.dto.OrderRequest;
import com.medcart.order.dto.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrder(OrderRequest request);

    OrderResponse getOrderByNumber(String orderNumber);

    List<OrderResponse> getAllOrders();
}
