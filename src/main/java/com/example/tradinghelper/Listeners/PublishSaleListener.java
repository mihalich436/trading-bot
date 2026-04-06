package com.example.tradinghelper.Listeners;

import com.example.tradinghelper.Events.PublishSaleEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class PublishSaleListener implements ApplicationListener<PublishSaleEvent> {

    @Override
    public void onApplicationEvent(PublishSaleEvent event) {
        if(event.isMy()) System.out.print("My ");
        System.out.print("Published " + event.getNewStackable().getMetadata()
                + " price: " + event.getNewStackable().getPrice());
        if(event.getOldStackable() != null) System.out.println(" previous: " + event.getOldStackable().getPrice());
        else System.out.println("");
    }
}
