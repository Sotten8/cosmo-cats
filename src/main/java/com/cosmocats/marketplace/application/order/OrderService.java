package com.cosmocats.marketplace.application.order;

import com.cosmocats.marketplace.domain.common.PageResult;
import com.cosmocats.marketplace.domain.model.Order;
import com.cosmocats.marketplace.domain.model.OrderStatus;

import java.util.List;
import java.util.UUID;

public interface OrderService {

    Order placeOrder(UUID customerId, List<OrderLine> lines);

    PageResult<Order> findAll(int page, int size);

    Order findById(UUID id);

    Order findByOrderNumber(String orderNumber);

    Order updateStatus(UUID id, OrderStatus status);

    void delete(UUID id);
}
