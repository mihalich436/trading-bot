package com.example.tradinghelper.Service;

import com.example.tradinghelper.Entity.SkinId;
import com.example.tradinghelper.Entity.Stackable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class MySalesActuator {

    @Autowired
    private EmailService emailService;
    @Autowired
    private SalesKeeper salesKeeper;

    private final List<SkinId> mentionedBeatSkins = new ArrayList<>();
    private final List<Stackable> mySalesList = new ArrayList<>();
    public void checkRelevance(){
        List<Stackable> mySales = salesKeeper.getOpenList();
        List<Stackable> competitorSales = salesKeeper.getStackableList();
        if(mySales == null || competitorSales == null){
            System.out.println("Null sale list in checkRelevance.");
            return;
        }
        StringBuilder emailText = new StringBuilder();
        for(Stackable competitorSale:competitorSales){
            SkinId skin = new SkinId(competitorSale.getMetadata().getChampion(), competitorSale.getMetadata().getName());
            boolean mentioned = mentionedBeatSkins.contains(skin);
            boolean needRemove = true;
            for(Stackable mySale:mySales){
                if(Objects.equals(mySale.getMetadata().getChampion(), competitorSale.getMetadata().getChampion())
                && Objects.equals(mySale.getMetadata().getName(), competitorSale.getMetadata().getName())){
                    if(mySale.getPrice() > competitorSale.getPrice()){
                        needRemove = false;
                        if(!mentioned) {
                            mentionedBeatSkins.add(skin);
                            emailText.append(mySale.getMetadata().getChampion())
                                    .append(" - ").append(mySale.getMetadata().getName())
                                    .append(": ").append(competitorSale.getPrice())
                                    .append(" against ").append(mySale.getPrice())
                                    .append(".\n")
                                    .append("Beat this sale: http://192.168.1.220:8080/trader/beat/")
                                    .append(mySale.getSale_id()).append("/")
                                    .append(mySale.get_id()).append("/")
                                    .append(competitorSale.getPrice() - 1)
                                    .append("\n")
                                    .append("Buy competitor's skin: http://192.168.1.220:8080/trader/buy/")
                                    .append(competitorSale.getSale_id())
                                    .append("\n\n");
                            System.out.println("Your " + mySale.getMetadata().getChampion()
                                    + " - " + mySale.getMetadata().getName() + " beat: "
                                    + competitorSale.getPrice() + " against your " + mySale.getPrice());
                            break;
                        }
                    }
                }
            }
            if(needRemove && mentioned) {
                mentionedBeatSkins.remove(skin);
            }
        }

        if(emailText.length() > 0){
            emailText.append("Go to the market: https://example.com/")
                    .append("\n\nGo to the inventory: https://example.com/inventory")
                    .append("\n\nCurrent info: http://192.168.1.220:8080/trader-visual/beat");
            emailService.sendSimpleEmail(
                    "Your sale beat",
                    emailText.toString()
            );
        }
    }

    public void checkSold(){
        List<Stackable> myCurrentSales = salesKeeper.getOpenList();
        List<Stackable> competitorSales = salesKeeper.getStackableList();
        if(myCurrentSales == null){
            System.out.println("Open sales are null in checkSold.");
            return;
        }
        StringBuilder emailText = new StringBuilder();
        List<Stackable> soldSales = new ArrayList<>();
        //check for sold or cancelled skins
        for(Stackable mySale:mySalesList){
            if(myCurrentSales.stream().noneMatch(sale -> sale.getMetadata().equals(mySale.getMetadata()))){
                Stackable actualSale = competitorSales.stream()
                        .filter(sale -> sale.getMetadata().equals(mySale.getMetadata())).findFirst().orElse(null);
                if(actualSale == null || actualSale.getPrice() >= mySale.getPrice()) {
                    emailText.append(mySale.getMetadata().getChampion())
                            .append(" - ").append(mySale.getMetadata().getName())
                            .append(": ").append(mySale.getPrice()).append(".\n");
                }
                soldSales.add(mySale);
            }
        }
        //remove sold or cancelled skins
        mySalesList.removeAll(soldSales);
        //remember new sales
        for(Stackable currentSale:myCurrentSales){
            if(mySalesList.stream().noneMatch(sale -> sale.getMetadata().equals(currentSale.getMetadata()))) mySalesList.add(currentSale);
        }
        //send notification about sold skins
        if(emailText.length() > 0){
            emailText.append("Go to the market: https://example.com/");
            emailService.sendSimpleEmail(
                    "Your skin sold",
                    emailText.toString()
            );
        }
    }

    public void onCancel(String sale_id){
        mySalesList.removeIf(sale -> Objects.equals(sale.getSale_id(), sale_id));
    }
}
