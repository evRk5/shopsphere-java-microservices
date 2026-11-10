package com.portfolio.shopsphere.order.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.portfolio.shopsphere.order.domain.PurchaseOrder;
import com.portfolio.shopsphere.order.outbox.OutboxEvent;
import com.portfolio.shopsphere.order.outbox.OutboxRepository;
import com.portfolio.shopsphere.order.repository.OrderRepository;

@Service
public class OrderWriter {
    private final OrderRepository orders;
    private final OutboxRepository outbox;

    public OrderWriter(OrderRepository orders, OutboxRepository outbox) {
        this.orders = orders;
        this.outbox = outbox;
    }

    @Transactional
    public void saveOrderAndEvent(PurchaseOrder order, java.util.UUID eventId, String payload) {
        orders.save(order);
        outbox.save(new OutboxEvent(eventId, order.getId(), "OrderCreated", payload));
    }
}
