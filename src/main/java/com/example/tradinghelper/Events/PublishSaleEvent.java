package com.example.tradinghelper.Events;

import com.example.tradinghelper.Entity.Stackable;
import org.springframework.context.ApplicationEvent;

public class PublishSaleEvent extends ApplicationEvent {

    private Stackable newStackable;
    private Stackable oldStackable;
    private boolean my;

    public PublishSaleEvent(Object source, Stackable newStackable, Stackable oldStackable, boolean my) {
        super(source);
        this.newStackable = newStackable;
        this.oldStackable = oldStackable;
        this.my = my;
    }

    public Stackable getNewStackable() {
        return newStackable;
    }

    public Stackable getOldStackable() {
        return oldStackable;
    }

    public boolean isMy() {
        return my;
    }
}
