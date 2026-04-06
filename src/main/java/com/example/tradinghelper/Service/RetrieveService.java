package com.example.tradinghelper.Service;

import com.example.tradinghelper.Entity.InventoryStackable;
import com.example.tradinghelper.Entity.Sale;
import com.example.tradinghelper.Entity.Stackable;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.Unirest;
import com.mashape.unirest.http.exceptions.UnirestException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.CookieSpecs;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.client.HttpClients;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RetrieveService {
    @Autowired
    private SaleService saleService;
    @Autowired
    private AverageService averageService;
    @Autowired
    private MySalesActuator mySalesActuator;
    @Autowired
    private BuySellService buySellService;
    @Autowired
    private AutoSellerService autoSellerService;
    @Autowired
    private SalesKeeper salesKeeper;

    @Value("${args.user.token}")
    private String userToken;

    private List<Stackable> retrievedStackableList;
    private List<Stackable> retrievedOpenList;
    private List<InventoryStackable> retrievedInventoryList;

    public List<Stackable> getRetrievedStackableList() {
        return retrievedStackableList;
    }

    public List<Stackable> getRetrievedOpenList() {
        return retrievedOpenList;
    }

    public List<InventoryStackable> getRetrievedInventoryList() {
        return retrievedInventoryList;
    }

    @Scheduled(cron = "0 */20 * * * *")
    public void printTime(){
        System.out.println("\n----- " + new Date() + " -----");
    }

    public HttpResponse<String> getResponse() {

        RequestConfig globalConfig = RequestConfig.custom()
                .setConnectTimeout(12000)
                .setSocketTimeout(12000)
                .setConnectionRequestTimeout(12000)
                .setCookieSpec(CookieSpecs.STANDARD).build();

        HttpClient httpclient = HttpClients.custom().setDefaultRequestConfig(globalConfig).build();
        Unirest.setHttpClient(httpclient);
        try {
            return Unirest.post("https://api.example.com/bounty/get-user-info-sales-2")
                    .header("authority", "api.example.com")
                    .header("accept", "*/*")
                    .header("accept-language", "ru-RU,ru;q=0.9,en-US;q=0.8,en;q=0.7")
                    .header("content-type", "application/json")
                    .header("origin", "https://example.com")
                    .header("referer", "https://example.com/")
                    .header("sec-ch-ua", "\"Chromium\";v=\"104\", \" Not A;Brand\";v=\"99\", \"Google Chrome\";v=\"104\"")
                    .header("sec-ch-ua-mobile", "?0")
                    .header("sec-ch-ua-platform", "\"Windows\"")
                    .header("sec-fetch-dest", "empty")
                    .header("sec-fetch-mode", "cors")
                    .header("sec-fetch-site", "cross-site")
                    .header("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/104.0.0.0 Safari/537.36")
                    .body("{\"bounty_id\": \"" + userToken + "\"}")
                    .asString();
        } catch (UnirestException e){
            System.out.println("! Failed to get understandable response from source");
            return null;
        }
    }

    public List<Stackable> parseStackables(String responseBody){
        //cutting sales from other data
        String stackablesString = responseBody.replaceFirst("^.*pending\".{17}", "");
        stackablesString = stackablesString.replaceFirst(",\"inventory.*$", "");

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        List<Stackable> stackablesArray = null;

        try {
            TypeReference<List<Stackable>> stackableListType = new TypeReference<List<Stackable>> () {};
            stackablesArray = objectMapper.readValue(stackablesString, stackableListType);
            //System.out.println(Arrays.toString(stackablesArray));
        } catch (JsonProcessingException e) {
            System.out.println(e);
        }

        return stackablesArray;
    }

    public List<Stackable> parseOpen(String responseBody){
        //cutting my open sales from other data
        String openString = responseBody.replaceFirst(",\"closed\":.*$", "");
        openString = openString.replaceFirst("^.\"open\":", "");

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        List<Stackable> openArray = null;

        try {
            TypeReference<List<Stackable>> openType = new TypeReference<List<Stackable>> () {};
            openArray = objectMapper.readValue(openString, openType);
            //System.out.println(Arrays.toString(openArray));
        } catch (JsonProcessingException e) {
            System.out.println(e);
        }

        return openArray;
    }

    public List<InventoryStackable> parseInventory(String responseBody){
        //cutting my inventoty sales from other data
        String inventoryString = responseBody.replaceFirst("..$", "");
        inventoryString = inventoryString.replaceFirst("^.*\"balance\":\".{1,7}\"}],\"stackables\":", "");

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        List<InventoryStackable> inventoryArray = null;

        try {
            TypeReference<List<InventoryStackable>> inventoryType = new TypeReference<List<InventoryStackable>> () {};
            inventoryArray = objectMapper.readValue(inventoryString, inventoryType);
            //System.out.println(inventoryArray);
        } catch (JsonProcessingException e) {
            System.out.println(e);
        }

        return inventoryArray;
    }

    public void retrieveData() {

        HttpResponse<String> response = getResponse();
        if(response == null) return;

        if(response.getStatus() >= 400){
            System.out.println(response.getStatus() + " - " + response.getStatusText());
            return;
        }

        List<Stackable> stackables = parseStackables(response.getBody());
        List<Stackable> open = parseOpen(response.getBody());
        List<InventoryStackable> inventory = parseInventory(response.getBody());
        //System.out.println(Arrays.toString(open));
        //System.out.println(Arrays.toString(stackables));

        if(stackables == null || open == null) return;

        retrievedStackableList = stackables;
        retrievedOpenList = open;
        retrievedInventoryList = inventory;
    }

    public void processRetrievedData(){

        // beat competitor's sales automatically
        try {
            autoSellerService.checkSales();
        } catch (UnirestException e) {
            System.out.println(e.getMessage());
        }
        //check if some of my skins are sold
        mySalesActuator.checkSold();
        //old beat check
        mySalesActuator.checkRelevance();

        List<Sale> saleList = salesKeeper.getSaleList();
        if(saleList == null){
            System.out.println("Sale list is empty in processRetrievedData.");
            return;
        }
        long currentDate = new Date().getTime()/1000;

        List<Sale> expiredSales = new ArrayList<>();
        for(Sale sale:saleList){
            //collect expired sales from db and delete them
            if(currentDate >= sale.getUtc_start() + 259200){
                System.out.println("Expired: " + sale + " Current time: " + currentDate);
                expiredSales.add(sale);
            }
        }
        salesKeeper.removeAllSales(expiredSales);

        List<Stackable> stackables = salesKeeper.getStackableList();
        if(stackables == null){
            System.out.println("Null stackables at processRetrievedData.");
            return;
        }

        //process skins, which have been sold
        for (Stackable stackable:stackables){
            findSoldSales(stackable);
        }
        //find cheap skins, recommended to buy according to history
        buySellService.findRecommendedToBuy(stackables);

        //save sale to db, if it is not too cheap
        for(Stackable stackable:stackables){
            if(saleService.get(stackable.getSale_id()) == null){
                if(!buySellService.isCheap(stackable)) {
                    salesKeeper.addSale(stackable);
                    /*AverageBySales average = averageService.getAverageBySale(
                            new SkinId(stackable.getMetadata().getChampion(), stackable.getMetadata().getName()));
                    if (average == null) {
                        average = new AverageBySales(
                                new SkinId(stackable.getMetadata().getChampion(), stackable.getMetadata().getName())
                                , stackable.getPrice());
                    } else average.recountAverage(stackable.getPrice());
                    averageService.saveAverageBySales(average);*/
                }
            }
        }
    }

    public void findSoldSales(Stackable stackable){
        List<Sale> saleList = salesKeeper.getSaleList();
        if(saleList == null){
            System.out.println("!!! Null sale list in findSoldSales !!!");
            return;
        }
        List<Sale> sameSkins = saleList.stream()
                .filter(sale -> Objects.equals(sale.getName(), stackable.getMetadata().getName())
                        && Objects.equals(sale.getChampion(), stackable.getMetadata().getChampion())
                        && stackable.getPrice() > sale.getPrice()
                )
                .collect(Collectors.toList());
        Sale cheapestSale = sameSkins.stream().min(Comparator.comparingInt(Sale::getPrice)).orElse(null);
        if (cheapestSale == null) return;

        if(cheapestSale.getPrice() < stackable.getPrice()){
            if(!salesKeeper.removedSaleIDsContains(cheapestSale.getId())) {
                System.out.println("Sold: " + cheapestSale);
                averageService.saveAverageSold(cheapestSale);
            }
            else salesKeeper.removeRemovedSaleID(cheapestSale.getId());
            for (Sale sale:sameSkins){
                if(!Objects.equals(sale.getId(), cheapestSale.getId()))
                    System.out.println("Cancelled: " + sale);
                saleService.delete(sale);
            }
            salesKeeper.removeAllSales(sameSkins);
        }
    }
}
