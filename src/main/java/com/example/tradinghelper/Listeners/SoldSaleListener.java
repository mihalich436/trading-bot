package com.example.tradinghelper.Listeners;

import com.example.tradinghelper.Events.SoldSaleEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class SoldSaleListener implements ApplicationListener<SoldSaleEvent> {

    @Override
    public void onApplicationEvent(SoldSaleEvent event) {
        if(event.isMy()) System.out.println("My ");
        System.out.println("Sold " + event.getStackableSold().getMetadata()
                + " for " + event.getStackableSold().getPrice() + " now: " + event.getStackableOld().getPrice());
    }
}
