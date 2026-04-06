package com.example.tradinghelper.Service;

import com.example.tradinghelper.Events.CancelSaleEvent;
import com.example.tradinghelper.Events.PublishSaleEvent;
import com.example.tradinghelper.Events.SoldSaleEvent;
import com.example.tradinghelper.Entity.Stackable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class SaleEventEmitter {

    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private MarketStackables marketStackables;
    @Autowired
    private MyOpenStackables openStackables;
    @Autowired
    private RetrieveService retrieveService;

    @Async
    public void updateSale(Stackable stackableNew){
        Stackable stackableOld = marketStackables.get(stackableNew.getMetadata());

        //if new sale is cheaper, then someone published new sale
        if(stackableOld == null || stackableNew.getPrice() < stackableOld.getPrice()) {
            retrieveService.retrieveData();
            List<Stackable> openList = retrieveService.getRetrievedOpenList();
            Stackable open = openList.stream()
                    .filter(stck -> Objects.equals(stck.getSale_id(), stackableNew.getSale_id()))
                    .findFirst().orElse(null);
            marketStackables.update(stackableNew, stackableOld);
            openStackables.update(open, null);
            eventPublisher.publishEvent(new PublishSaleEvent(this, stackableNew, stackableOld, open != null));
        }
        //if new sale is not cheaper, then the old one has just been sold
        else if(!Objects.equals(stackableNew.getSale_id(), stackableOld.getSale_id())) {
            Stackable open = openStackables.get(stackableOld.getSale_id());
            marketStackables.update(stackableNew, stackableOld);
            openStackables.update(open, stackableOld);
            eventPublisher.publishEvent(new SoldSaleEvent(this, stackableOld, stackableNew, open != null));
        }
    }

    @Async
    public void cancelSale(){
        retrieveService.retrieveData();

        List<Stackable> stackablesRetrieved = retrieveService.getRetrievedStackableList();
        List<Stackable> stackablesOld = marketStackables.getStackableList();

        //stackables in market list should be same as just retrieved ones, except the cancelled
        for(Stackable stackableRetrieved:stackablesRetrieved){
            Stackable stackableCancelled = stackablesOld.stream()
                    .filter(stck -> Objects.equals(stck.getMetadata(), stackableRetrieved.getMetadata()))
                    .findFirst().orElse(null);
            if(stackableCancelled != null
                    && !Objects.equals(stackableCancelled.getSale_id(), stackableRetrieved.getSale_id())
                    && stackableCancelled.getPrice() <= stackableRetrieved.getPrice()){
                Stackable open = openStackables.get(stackableCancelled.getSale_id());
                marketStackables.update(stackableRetrieved, stackableCancelled);
                if(open != null) openStackables.update(null, open);
                eventPublisher.publishEvent(new CancelSaleEvent(this, stackableCancelled, stackableRetrieved, open != null));
                return;
            }
        }
    }
}
