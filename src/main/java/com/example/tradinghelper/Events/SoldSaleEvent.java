package com.example.tradinghelper.Events;

import com.example.tradinghelper.Entity.Stackable;
import org.springframework.context.ApplicationEvent;

public class SoldSaleEvent extends ApplicationEvent {

    private Stackable stackableSold;
    private Stackable stackableOld;

    private boolean my;

    public SoldSaleEvent(Object source, Stackable soldStackable, Stackable oldStackable, boolean my) {
        super(source);
        this.stackableSold = soldStackable;
        this.stackableOld = oldStackable;
        this.my = my;
    }

    public Stackable getStackableSold() {
        return stackableSold;
    }
    public Stackable getStackableOld() {
        return stackableOld;
    }

    public boolean isMy() {
        return my;
    }
}
