package com.example.tradinghelper.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.tradinghelper.Entity.InventoryStackable;
import com.example.tradinghelper.Entity.Stackable;
import io.socket.client.IO;
import io.socket.client.Socket;
import io.socket.engineio.client.transports.WebSocket;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import java.net.URI;
import java.util.*;

@Service
public class WebsocketBuyer {

    @Autowired
    private SaleEventEmitter saleEventEmitter;
    @Autowired
    private BuySellService buySellService;
    @Autowired
    private RetrieveService retrieveService;
    @Autowired
    private MarketStackables marketStackables;
    @Autowired
    private MyOpenStackables openStackables;

    private Socket socket;
    private boolean buyerIsActive = false;

    public boolean isBuyerIsActive() {
        return buyerIsActive;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void runWebSocket() {

        System.out.println("Initializing sales' list...");

        retrieveService.retrieveData();

        marketStackables.init(retrieveService.getRetrievedStackableList());
        openStackables.init(retrieveService.getRetrievedOpenList());
        List<InventoryStackable> inventoryStackableList = retrieveService.getRetrievedInventoryList();

        System.out.println("Starting connection to websocket...");
        URI uri = URI.create("https://example.com/api");

        //set headers
        Map<String, List<String>> headers = new HashMap<>();
        List<String> headerValue = new ArrayList<>();
        headerValue.add("\"Google Chrome\";v=\"105\", \"Not)A;Brand\";v=\"8\", \"Chromium\";v=\"105\"");
        headers.put("sec-ch-ua", headerValue);

        headerValue = new ArrayList<>();
        headerValue.add("*/*");
        headers.put("Accept", headerValue);

        headerValue = new ArrayList<>();
        headerValue.add("?0");
        headers.put("sec-ch-ua-mobile", headerValue);

        headerValue = new ArrayList<>();
        headerValue.add("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/105.0.0.0 Safari/537.36");
        headers.put("User-Agent", headerValue);

        headerValue = new ArrayList<>();
        headerValue.add("\"Windows\"");
        headers.put("sec-ch-ua-platform", headerValue);

        headerValue = new ArrayList<>();
        headerValue.add("api.example.com");
        headers.put("host", headerValue);

        headerValue = new ArrayList<>();
        headerValue.add("Your cookie");
        headers.put("Cookie", headerValue);

        //init socket
        IO.Options options = IO.Options.builder()
                // ...
                .setTransports(new String[]{WebSocket.NAME})
                .setExtraHeaders(headers)
                .build();

        socket = IO.socket(uri, options);
        socket.on(Socket.EVENT_CONNECT, args -> {
            System.out.println(">>> Websocket connected");
            buyerIsActive = true;
        });
        socket.on(Socket.EVENT_CONNECT_ERROR, args -> System.out.println("Connection error: " + Arrays.toString(args)));
        socket.on(Socket.EVENT_DISCONNECT, args -> {
            System.out.println(">>> Websocket disconnected");
            buyerIsActive = false;
        });

        socket.on("update store", args -> {
            //System.out.println("Update store caught: " + Arrays.toString(args));
            Stackable stackable = parseStackable(Arrays.toString(args));
            //System.out.println(stackable);
            if(stackable != null) {
                buySellService.checkIfCheap(stackable);
                saleEventEmitter.updateSale(stackable);
            }
            else{
                saleEventEmitter.cancelSale();
            }
        });

        socket.connect();
    }

    private Stackable parseStackable(String stackableStr){
        //cutting sales from other data
        stackableStr = stackableStr.replaceFirst("^...", "");
        stackableStr = stackableStr.replaceFirst("],.*$", "");
        stackableStr = stackableStr.replaceFirst("\"_id\":\"\\d{37,43}\",", "");

        if(stackableStr.equals("")) return null;

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        Stackable stackable = null;

        try {
            stackable = objectMapper.readValue(stackableStr, Stackable.class);
        }catch (JsonProcessingException e){
            System.out.println(e.getMessage());
        }

        return stackable;
    }

    @PreDestroy
    private void stopWebsocket(){
        System.out.println("Stopping the socket...");
        socket.disconnect();
    }
}
