package com.example.tradinghelper.Events;

import com.example.tradinghelper.Entity.Stackable;
import org.springframework.context.ApplicationEvent;

public class CancelSaleEvent extends ApplicationEvent {

    private Stackable stackableCancelled;
    private Stackable stackableOld;

    private boolean my;

    public CancelSaleEvent(Object source, Stackable stackableCancelled, Stackable stackableOld, boolean my) {
        super(source);
        this.stackableCancelled = stackableCancelled;
        this.stackableOld = stackableOld;
        this.my = my;
    }

    public Stackable getStackableCancelled() {
        return stackableCancelled;
    }

    public Stackable getStackableOld() {
        return stackableOld;
    }

    public boolean isMy() {
        return my;
    }
}
