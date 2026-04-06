package com.example.tradinghelper.Service;

import com.example.tradinghelper.Entity.AutoSeller;
import com.example.tradinghelper.Entity.SkinId;
import com.example.tradinghelper.Entity.Stackable;
import com.example.tradinghelper.Repository.AutoSellerRepository;
import com.mashape.unirest.http.exceptions.UnirestException;
import com.example.tradinghelper.Entity.AverageSold;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class AutoSellerService {
    @Autowired
    private AutoSellerRepository autoSellerRepository;
    @Autowired
    private BuySellService buySellService;
    @Autowired
    private SalesKeeper salesKeeper;
    @Autowired
    private MySalesActuator mySalesActuator;
    @Autowired
    private AverageService averageService;

    private List<AutoSeller> sellers;
    private long minUpdateTime = 300000;
    private long maxUpdateTime = 86400000;

    public List<AutoSeller> getSellers() {
        return sellers;
    }

    public void addSeller(String skinId, int priceMin, int priceMax){
        AutoSeller seller = new AutoSeller(skinId, priceMin, priceMax);
        if(sellers.stream().noneMatch(s -> Objects.equals(s.getSkinId(), seller.getSkinId()))){
            sellers.add(seller);
            autoSellerRepository.save(seller);
            System.out.println("Auto-selling this: " + skinId
                    + " for " + priceMin + " - " + priceMax);
        }
        else{
            System.out.println("Attempt to add existing auto-seller.");
        }
    }

    public void addSeller(AutoSeller seller){
        if(sellers.stream().noneMatch(s -> Objects.equals(s.getSkinId(), seller.getSkinId()))){
            sellers.add(seller);
            autoSellerRepository.save(seller);
            System.out.println("Auto-selling this: " + seller.getSkinId()
                    + " for " + seller.getPriceMin() + " - " + seller.getPriceMax());
        }
        else{
            System.out.println("Attempt to add existing auto-seller.");
        }
    }

    public void removeSeller(String skinId){
        AutoSeller seller = sellers.stream()
                .filter(s -> Objects.equals(s.getSkinId(), skinId)).findFirst().orElse(null);
        if(seller == null){
            System.out.println("Attempt to remove not existing auto-seller.");
            return;
        }
        sellers.remove(seller);
        autoSellerRepository.delete(seller);
        System.out.println("Auto-seller removed.");
    }

    private String cancelSale(Stackable sale) throws UnirestException {
        String result = buySellService.cancelSale(sale.getSale_id());
        mySalesActuator.onCancel(sale.getSale_id());
        salesKeeper.removeSale(sale);
        return result;
    }

    public void checkSales() throws UnirestException {
        if (sellers == null) sellers = autoSellerRepository.findAll();
        List<AutoSeller> finishedSellers = new ArrayList<>();
        List<Stackable> removedSales = new ArrayList<>();
        List<Stackable> mySales = salesKeeper.getOpenList();
        List<Stackable> competitorSales = salesKeeper.getStackableList();
        long currentTime = new Date().getTime();

        if(mySales == null || competitorSales == null){
            System.out.println("Null mySales or competitorSales in autoseller.checkSales");
            return;
        }

        for(AutoSeller seller : sellers){
            //try to find the same skin in my sales
            Stackable mySale = mySales.stream()
                    .filter(sale -> Objects.equals(sale.get_id(), seller.getSkinId()))
                    .findFirst().orElse(null);

            //if skin is sold, then seller is done
            if(mySale == null && seller.isActive()){
                finishedSellers.add(seller);
                System.out.println("Auto-sold this: " + seller.getSkinId());
                continue;
            }

            //try to find the same skin in competitor's sales
            Stackable competitorSale = competitorSales.stream()
                    .filter(sale -> Objects.equals(sale.get_id(), seller.getSkinId()))
                    .findFirst().orElse(null);

            //if sale is cancelled, try to sell the skin again
            if(mySale == null){
                //if there is no such skin available, then sell mine for max price
                if(competitorSale == null) {
                    buySellService.sell(seller.getSkinId(), seller.getPriceMax());
                }
                //if there is one too expensive, then sell for max price
                else if(competitorSale.getPrice() > seller.getPriceMax()) {
                    buySellService.sell(seller.getSkinId(), seller.getPriceMax());
                }
                //if there is one priced between min and max
                else if(competitorSale.getPrice() > seller.getPriceMin()) {
                    buySellService.sell(seller.getSkinId(), competitorSale.getPrice() - 1);
                    //System.out.println("Auto-selling your " + competitorSale.getMetadata() + " for " + (competitorSale.getPrice() - 1));
                }
                //if there is one too cheap, then wait
            }
            //if my sale exists
            else{
                if(competitorSale == null){
                    System.out.println("Strange shit with NULL SALE in auto-seller " + seller.getSkinId());
                    continue;
                }
                //if my sale is the cheapest, then do nothing; seller is active
                if(Objects.equals(competitorSale.getSale_id(), mySale.getSale_id())) {
                    long updateTime = minUpdateTime;
                    AverageSold averageSold = averageService.getAverageSold(
                            new SkinId(mySale.getMetadata().getChampion(), mySale.getMetadata().getName())
                    );
                    if(averageSold != null && mySale.getPrice() > averageSold.getAverage()){
                        updateTime += (maxUpdateTime - minUpdateTime) * (mySale.getPrice() - averageSold.getAverage())/ averageSold.getAverage();
                    }
                    //if time to update, then cancel and post the sale
                    if(currentTime - seller.getLastUpdate() > updateTime){
                        if(seller.isActive()) {
                            seller.setActive(false);
                            autoSellerRepository.save(seller);
                        }
                        cancelSale(mySale);
                        removedSales.add(mySale);
                        seller.setLastUpdate(currentTime);
                        continue;
                    }
                    if(!seller.isActive()) {
                        seller.setActive(true);
                        autoSellerRepository.save(seller);
                    }
                    continue;
                }
                //otherwise competitor has beat it, need to cancel my sale; seller must wait
                String result = cancelSale(mySale);
                removedSales.add(mySale);
                if(!Objects.equals(result, "{\"result\":\"Sale Canceled.\"}")){
                    System.out.println("Strange shit with CANCEL in auto-seller " + seller.getSkinId());
                    continue;
                }
                if(seller.isActive()) {
                    seller.setActive(false);
                    autoSellerRepository.save(seller);
                }
                //if competitor's is not too cheap, then beat it
                if(competitorSale.getPrice() >= seller.getPriceMin()){
                    buySellService.sell(seller.getSkinId(), competitorSale.getPrice()-1);
                    System.out.println("Auto-seller beat " + competitorSale.getMetadata()
                            + " to " + (competitorSale.getPrice()-1));
                }
                //if it is too cheap, then do nothing
            }
        }

        autoSellerRepository.deleteAll(finishedSellers);
        sellers.removeAll(finishedSellers);
        salesKeeper.removeAllStackablesFromSales(removedSales);
        salesKeeper.removeAllStackables(removedSales);
        salesKeeper.removeAllOpen(removedSales);
    }
}
