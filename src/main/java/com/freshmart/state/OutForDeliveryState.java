package com.freshmart.state;

import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;

import java.util.Optional;

/** Out for Delivery: can move to Delivered. Cancel is refused by the base class. */
public class OutForDeliveryState extends BaseOrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.OUT_FOR_DELIVERY;
    }

    @Override
    public Optional<OrderStatus> getNextStatus() {
        return Optional.of(OrderStatus.DELIVERED);
    }

    @Override
    public OrderState advance(Order order) {
        return new DeliveredState();
    }
}
