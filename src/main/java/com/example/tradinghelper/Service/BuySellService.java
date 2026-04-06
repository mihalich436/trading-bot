package com.example.tradinghelper.Service;

import com.example.tradinghelper.Entity.SkinId;
import com.example.tradinghelper.Entity.Stackable;
import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.Unirest;
import com.mashape.unirest.http.exceptions.UnirestException;
import com.example.tradinghelper.Entity.AverageSold;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class BuySellService {
    @Autowired
    private EmailService emailService;
    @Autowired
    private AverageService averageService;
    @Autowired
    private SaleService saleService;
    @Autowired
    private SalesKeeper salesKeeper;

    @Value("${args.user.token}")
    private String userToken;

    private final List<Stackable> mentionedSales = new ArrayList<>();

    public void findCheap(List<Stackable> stackables){
        for(Stackable stackable:stackables){
            //find the same skin, which was bought earlier
            Stackable mentionedSale = mentionedSales.stream()
                    .filter(stck -> Objects.equals(stck.getSale_id(), stackable.getSale_id()))
                    .findAny().orElse(null);
            if(mentionedSale != null) {
                //skip sale, if it is still present at the market but was processed earlier
                if (Objects.equals(stackable.getSale_id(), mentionedSale.getSale_id())) continue;
                //clear the sale, which was processed and is not present in market
                else {
                    mentionedSales.remove(mentionedSale);
                }
            }
            //buy a cheap skin
            if(isCheap(stackable)) {
                mentionedSales.add(stackable);
                buyCheap(stackable, "Good Old Http");
            }
        }
    }

    @Async
    public void checkIfCheap(Stackable stackable){
        //find the same skin, which was bought earlier
        Stackable mentionedSale = mentionedSales.stream()
                .filter(stck -> Objects.equals(stck.getSale_id(), stackable.getSale_id()))
                .findAny().orElse(null);
        if(mentionedSale != null) {
            //skip sale, if it is still present at the market but was processed earlier
            if (Objects.equals(stackable.getSale_id(), mentionedSale.getSale_id())) return;
                //clear the sale, which was processed and is not present in market
            else {
                mentionedSales.remove(mentionedSale);
            }
        }
        //buy a cheap skin
        if(isCheap(stackable)) {
            mentionedSales.add(stackable);
            buyCheap(stackable, "WebSocket");
        }
    }

    @Async
    void buyCheap(Stackable stackable, String buyerName){
        try {
            String result = buy(stackable.getSale_id());
            mentionedSales.add(stackable);
            System.out.println("* Bought: "
                    + stackable.getMetadata().getChampion() + " - "
                    + stackable.getMetadata().getName()
                    + " for " + stackable.getPrice());
            emailService.sendSimpleEmail(
                    "Bought "
                            + stackable.getMetadata().getChampion() + " - " + stackable.getMetadata().getName()
                            + " for " + stackable.getPrice(),
                    result + "\n"
                            + "by " + buyerName
                            + "\nGo to the market: https://example.com/"
            );
        } catch (UnirestException e) {
            System.out.println(buyerName + " exception: " + e.getMessage());
        }
    }

    public boolean isCheap(Stackable stackable){
        SkinId skin = new SkinId(stackable.getMetadata().getChampion(), stackable.getMetadata().getName());
        AverageSold averageSold = averageService.getAverageSold(skin);
        if(averageSold == null) return false;
        double coef = 0.4;
        if(averageSold.getAverage() > 6000) coef = 0.6;
        return (stackable.getPrice() < averageSold.getAverage() * coef)
                || (stackable.getPrice() < averageSold.getAverage() && stackable.getPrice() < averageSold.getStock());
    }

    public void findRecommendedToBuy(List<Stackable> stackables){
        StringBuilder emailText = new StringBuilder();
        for(Stackable stackable:stackables) {
            if(mentionedSales.contains(stackable)) continue;
            if (saleService.get(stackable.getSale_id()) == null) {
                SkinId skin = new SkinId(stackable.getMetadata().getChampion(), stackable.getMetadata().getName());
                if (recommendedToBuy(stackable) > 0) {
                    System.out.println(
                            "Recommended: " + skin.getChampion() + " - "
                                    + skin.getName() + " for "
                                    + stackable.getPrice()
                                    + ". Average sold: " + averageService.getAverageSold(skin).getAverage()
                    );
                }
                if (recommendedToBuy(stackable) == 2){
                    emailText.append(skin.getChampion()).append(" - ").append(skin.getName())
                            .append(" for ").append(stackable.getPrice())
                            .append(". Average sold: ").append(averageService.getAverageSold(skin).getAverage())
                            .append("\n")
                            .append("Fast purchase: http://192.168.1.220:8080/trader/buy/")
                            .append(stackable.getSale_id()).append("\n\n");
                }
            }
        }
        if(emailText.length() > 0){
            emailText.append("Go to the market: https://example.com/");
            emailService.sendSimpleEmail(
                    "Recommended skins",
                    emailText.toString()
            );
        }
    }
    public short recommendedToBuy(Stackable stackable){
        AverageSold averageSold = averageService.getAverageSold(
                new SkinId(stackable.getMetadata().getChampion(), stackable.getMetadata().getName())
        );
        if(averageSold == null) return 0;
        if(stackable.getPrice() < averageSold.getAverage() * 0.75) return 2;
        if(stackable.getPrice() < averageSold.getAverage() * 0.85) return 1;
        return 0;
    }

    public String buy(String sale_id) throws UnirestException {
        HttpResponse<String> response = Unirest.post("https://api.example.com/bounty/buy")
                .header("sec-ch-ua", "\"Chromium\";v=\"104\", \" Not A;Brand\";v=\"99\", \"Google Chrome\";v=\"104\"")
                .header("sec-ch-ua-mobile", "?0")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/104.0.0.0 Safari/537.36")
                .header("sec-ch-ua-platform", "\"Windows\"")
                .header("Content-Type", "application/json")
                .header("Accept", "*/*")
                .header("host", "api.example.com")
                .header("authority", "api.example.com")
                .header("accept-language", "ru-RU,ru;q=0.9,en-US;q=0.8,en;q=0.7")
                .header("Origin", "https://example.com")
                .header("Referer", "https://example.com/")
                .header("Cookie", "AWSALB=HyDf0tDg+wnGWCpy0FpivXuWeTgyl57p6buNDjO0b4Yfl06R6oNYb6cmSyP3n078UcxNFnAcRq+ed+jbBMBXQ05srnWdOa3QEDIugmWIjtyk0uDZEqcecwMviOlP; AWSALBCORS=HyDf0tDg+wnGWCpy0FpivXuWeTgyl57p6buNDjO0b4Yfl06R6oNYb6cmSyP3n078UcxNFnAcRq+ed+jbBMBXQ05srnWdOa3QEDIugmWIjtyk0uDZEqcecwMviOlP")
                .body("{\"bounty_id\":\"" + userToken + "\",\"sale_id\":\""
                        + sale_id + "\"}")
                .asString();
        if(response.getBody().startsWith("<!DOCTYPE html>")){
            System.out.println("{Purchase failed}");
            return "{purchase failed}";
        }
        System.out.println(response.getBody());
        return response.getBody();
    }

    public String cancelSale(String sale_id) throws UnirestException {
        HttpResponse<String> response = Unirest.post("https://api.example.com/bounty/cancel-sale")
                .header("sec-ch-ua", "\"Chromium\";v=\"104\", \" Not A;Brand\";v=\"99\", \"Google Chrome\";v=\"104\"")
                .header("sec-ch-ua-mobile", "?0")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/104.0.0.0 Safari/537.36")
                .header("sec-ch-ua-platform", "\"Windows\"")
                .header("Content-Type", "application/json")
                .header("Accept", "*/*")
                .header("host", "api.example.com")
                .header("authority", "api.example.com")
                .header("accept-language", "ru-RU,ru;q=0.9,en-US;q=0.8,en;q=0.7")
                .header("Origin", "https://example.com")
                .header("Referer", "https://example.com/")
                .header("Cookie", "AWSALB=feNCSrJxklRSkBrDgFKO6EaGtbcO7z545JF4Bc0wXbRJliWRnG++kmXgw+oEWmsbB9SRTq3HhtVKrFZKwkxM2zWjvkayHRXPlNkMDnkb9kaVZnwSF/Aq1QlZqFyd; AWSALBCORS=feNCSrJxklRSkBrDgFKO6EaGtbcO7z545JF4Bc0wXbRJliWRnG++kmXgw+oEWmsbB9SRTq3HhtVKrFZKwkxM2zWjvkayHRXPlNkMDnkb9kaVZnwSF/Aq1QlZqFyd")
                .body("{\"bounty_id\":\"" + userToken + "\",\"trade_id\":\"" + sale_id + "\",\"stackable_type_id\":\"undefined\"}")
                .asString();
        return response.getBody();
    }

    public String sell(String stackable_type_id, int price) throws UnirestException {
        HttpResponse<String> response = Unirest.post("https://api.example.com/bounty/sell")
                .header("sec-ch-ua", "\"Chromium\";v=\"104\", \" Not A;Brand\";v=\"99\", \"Google Chrome\";v=\"104\"")
                .header("sec-ch-ua-mobile", "?0")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/104.0.0.0 Safari/537.36")
                .header("sec-ch-ua-platform", "\"Windows\"")
                .header("Content-Type", "application/json")
                .header("Accept", "*/*")
                .header("authority", "api.example.com")
                .header("accept-language", "ru-RU,ru;q=0.9,en-US;q=0.8,en;q=0.7")
                .header("Origin", "https://example.com")
                .header("Referer", "https://example.com/")
                .header("Cookie", "AWSALB=0as0F72zIE6ldL6odGU7d9K56GYHaeLLOR97Ht2YQsKRD5GjZ/u6I80J2GO9JTDJADW2YvhM32hph6r1cFznUf+qcAzTGt06erguB8g6WAR5p7v9FJ4DCBeZowz/; AWSALBCORS=0as0F72zIE6ldL6odGU7d9K56GYHaeLLOR97Ht2YQsKRD5GjZ/u6I80J2GO9JTDJADW2YvhM32hph6r1cFznUf+qcAzTGt06erguB8g6WAR5p7v9FJ4DCBeZowz/")
                .body("{\"stackable_type_id\": \"" + stackable_type_id + "\",\"bounty_id\": \"" + userToken + "\",\"price\": \"" + price + "\"}")
                .asString();
        return response.getBody();
    }
}
