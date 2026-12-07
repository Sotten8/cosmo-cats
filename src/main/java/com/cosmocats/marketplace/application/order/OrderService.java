package com.cosmocats.marketplace.application.order;

import com.cosmocats.marketplace.domain.common.PageResult;
import com.cosmocats.marketplace.domain.model.Order;
import com.cosmocats.marketplace.domain.model.OrderStatus;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

public interface OrderService {

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    Order placeOrder(UUID customerId, List<OrderLine> lines);

    @PreAuthorize("hasRole('ADMIN')")
    PageResult<Order> findAll(int page, int size);

    @PreAuthorize("hasRole('ADMIN')")
    Order findById(UUID id);

    @PreAuthorize("hasRole('ADMIN')")
    Order findByOrderNumber(String orderNumber);

    @PreAuthorize("hasRole('ADMIN')")
    Order updateStatus(UUID id, OrderStatus status);

    @PreAuthorize("hasRole('ADMIN')")
    void delete(UUID id);
}
