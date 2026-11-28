package com.portfolio.retail.model;

/** Types of stock movement. Each type has an inherent direction (in/out of stock). */
public enum MovementType {
    SALE(false),       // goods sold → stock decreases
    WRITE_OFF(false),  // damage / loss → stock decreases
    RECEIPT(true),     // goods received from supplier → stock increases
    RETURN(true);      // customer return → stock increases

    private final boolean inbound;

    MovementType(boolean inbound) {
        this.inbound = inbound;
    }

    public boolean isInbound() {
        return inbound;
    }
}
