package com.freshmart.state;

import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;

import java.util.Optional;

/** Placed: can move to Out for Delivery, and can be cancelled. */
public class PlacedState extends BaseOrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.PLACED;
    }

    @Override
    public Optional<OrderStatus> getNextStatus() {
        return Optional.of(OrderStatus.OUT_FOR_DELIVERY);
    }

    @Override
    public OrderState advance(Order order) {
        return new OutForDeliveryState();
    }

    @Override
    public OrderState cancel(Order order) {
        return new CancelledState();
    }

    @Override
    public boolean canCancel() {
        return true;
    }
}
