package com.freshmart.state;

import com.freshmart.model.OrderStatus;

/** Cancelled: final state. Advance and cancel are both refused by the base class. */
public class CancelledState extends BaseOrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CANCELLED;
    }
}
