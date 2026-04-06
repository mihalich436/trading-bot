package com.example.tradinghelper.Controller;

import com.example.tradinghelper.Entity.*;
import com.example.tradinghelper.Service.AutoSellerService;
import com.example.tradinghelper.Service.SalesKeeper;
import com.example.tradinghelper.Entity.*;
import com.example.tradinghelper.Service.AverageService;
import com.example.tradinghelper.Service.RetrieveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;

@Controller
@RequestMapping("/trader-visual")
public class SimpleInterfaceController {

    @Autowired
    private RetrieveService retrieveService;
    @Autowired
    private SalesKeeper salesKeeper;
    @Autowired
    private AutoSellerService autoSellerService;
    @Autowired
    private AverageService averageService;

    @RequestMapping("/getAll")
    public String getAll(Model model){
        List<Stackable> stackables = salesKeeper.getStackableList();
        if(stackables == null){
            model.addAttribute("errorText", "Got empty array.");
            return "errorPage";
        }

        model.addAttribute("stackables", stackables);
        return "allSalesPage";
    }

    @RequestMapping("/beat")
    public String beat(Model model){

        List<Stackable> competitorSales = salesKeeper.getStackableList();
        List<Stackable> mySales = salesKeeper.getOpenList();

        if(competitorSales == null || mySales == null){
            model.addAttribute("errorText", "Got empty array.");
            return "errorPage";
        }

        List<Pair<Stackable, Stackable>> beatList = new ArrayList<>();

        for(Stackable mySale: mySales){
            Stackable competitorSale = competitorSales.stream()
                    .filter(sale -> Objects.equals(sale.getMetadata(), mySale.getMetadata())).findFirst()
                    .orElse(null);
            if(competitorSale == null) continue;
            if(Objects.equals(competitorSale.getSale_id(), mySale.getSale_id())) continue;

            beatList.add(Pair.of(mySale, competitorSale));
        }

        model.addAttribute("beatList", beatList);

        return "beatPage";
    }

    @RequestMapping("/my-sales")
    public String mySalesPage(Model model){
        List<Stackable> stackableList = salesKeeper.getStackableList();
        List<Stackable> openList = salesKeeper.getOpenList();
        List<AutoSeller> autoSellers = autoSellerService.getSellers();
        List<InventoryStackable> inventory = salesKeeper.getInventory();

        for(InventoryStackable stackable:inventory){
            Stackable open = openList.stream()
                    .filter(o -> Objects.equals(o.get_id(), stackable.get_id()))
                    .findFirst().orElse(null);
            if(open != null){
                stackable.setSale_id(open.getSale_id());
                stackable.setPrice(open.getPrice());
            }

            stackableList.stream()
                    .filter(o -> Objects.equals(o.get_id(), stackable.get_id()))
                    .findFirst().ifPresent(atMarket -> stackable.setMarketPrice(atMarket.getPrice()));

            AverageSold averageSold = averageService.getAverageSold(
                    new SkinId(stackable.getMetadata().getChampion(), stackable.getMetadata().getName())
            );
            if(averageSold != null) stackable.setAveragePrice(averageSold.getAverage());

            AutoSeller seller = autoSellers.stream()
                    .filter(autoSeller -> Objects.equals(autoSeller.getSkinId(), stackable.get_id()))
                    .findFirst().orElse(null);
            stackable.setSeller(seller);
        }

        inventory.sort((o1, o2) -> {
            if (o1.getSeller() != null && o2.getSeller() == null) return 1;
            if (o1.getSeller() == null && o2.getSeller() != null) return -1;
            return 0;
        });
        model.addAttribute("inventory", inventory);

        return "mySales";
    }
}
