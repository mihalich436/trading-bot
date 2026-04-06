package com.example.tradinghelper.Listeners;

import com.example.tradinghelper.Events.CancelSaleEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class CancelSaleListener implements ApplicationListener<CancelSaleEvent> {

    @Override
    public void onApplicationEvent(CancelSaleEvent event) {
        if(event.isMy()) System.out.print("My ");
        System.out.println("Cancelled " + event.getStackableOld().getMetadata() + " now: "
                + event.getStackableOld().getPrice() + " before: " + event.getStackableCancelled().getPrice());
    }
}
