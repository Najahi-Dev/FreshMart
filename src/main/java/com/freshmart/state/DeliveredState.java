package com.freshmart.state;

import com.freshmart.model.OrderStatus;

/** Delivered: final state. Advance and cancel are both refused by the base class. */
public class DeliveredState extends BaseOrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.DELIVERED;
    }
}
