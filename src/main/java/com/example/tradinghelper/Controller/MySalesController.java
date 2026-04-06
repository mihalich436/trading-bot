package com.example.tradinghelper.Controller;

import com.example.tradinghelper.Entity.AutoSeller;
import com.example.tradinghelper.Service.AutoSellerService;
import com.example.tradinghelper.Service.MySalesActuator;
import com.mashape.unirest.http.exceptions.UnirestException;
import com.example.tradinghelper.Service.BuySellService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@Controller
@RequestMapping("/trader")
public class MySalesController {

    @Autowired
    private BuySellService buySellService;
    @Autowired
    private MySalesActuator mySalesActuator;
    @Autowired
    private AutoSellerService autoSellerService;

    @RequestMapping("/buy/{sale_id}")
    public String buy(Model model, @PathVariable String sale_id){
        String result;
        try {
            result = buySellService.buy(sale_id);
        } catch (UnirestException e) {
            System.out.println(e.getMessage());
            result = e.getMessage();
        }
        model.addAttribute("resultText", result);
        return "transactionResultPage";
    }

    @RequestMapping("/beat/{sale_id}/{stackable_id}/{price}")
    public String beat(Model model, @PathVariable String sale_id, @PathVariable String stackable_id, @PathVariable int price){
        StringBuilder result = new StringBuilder();
        try {
            result.append(buySellService.cancelSale(sale_id));
            if(Objects.equals(result.toString(), "{\"result\":\"Sale Canceled.\"}")){
                mySalesActuator.onCancel(sale_id);
                result.append(" ");
                result.append(buySellService.sell(stackable_id, price));
            }
        } catch (UnirestException e){
            result.append(e.getMessage());
        }
        model.addAttribute("resultText", result.toString());
        return "transactionResultPage";
    }

    @RequestMapping("/cancel/{sale_id}")
    public String cancel(Model model, @PathVariable String sale_id){
        String result;
        try{
            result = buySellService.cancelSale(sale_id);
        } catch (UnirestException e){
            result = e.getMessage();
        }
        model.addAttribute("resultText", result);
        return "transactionResultPage";
    }

    @RequestMapping("/buy-cancel/{competitorSale_id}/{mySale_id}")
    public String buyAndCancel(Model model, @PathVariable String competitorSale_id, @PathVariable String mySale_id){
        StringBuilder result = new StringBuilder();
        //buy competitor's skin
        try {
            result.append(buySellService.buy(competitorSale_id));
        } catch (UnirestException e) {
            System.out.println(e.getMessage());
            result.append(e.getMessage());
        }
        result.append(" ");
        //cancel my sale
        try{
            result.append(buySellService.cancelSale(mySale_id));
        } catch (UnirestException e){
            result.append(e.getMessage());
        }
        model.addAttribute("resultText", result.toString());
        return "transactionResultPage";
    }

    @RequestMapping("/auto-sell/{skinId}/{priceMin}/{priceMax}")
    public String addAutoSeller(Model model, @PathVariable String skinId, @PathVariable int priceMin, @PathVariable int priceMax){
        autoSellerService.addSeller(skinId, priceMin, priceMax);
        model.addAttribute("resultText", "Auto-seller added.");
        return "transactionResultPage";
    }

    @PostMapping("/auto-sell")
    public String addAutoSeller(Model model, @ModelAttribute AutoSeller seller){
        autoSellerService.addSeller(seller);
        model.addAttribute("resultText", "Auto-seller added.");
        return "transactionResultPage";
    }

    @RequestMapping("/auto-sell-cancel/{skinId}")
    public String removeAutoSeller(Model model, @PathVariable String skinId){
        autoSellerService.removeSeller(skinId);
        model.addAttribute("resultText", "Auto-seller removed.");
        return "transactionResultPage";
    }
}
