package com.example.tradinghelper.Service;

import com.example.tradinghelper.Entity.AverageBySales;
import com.example.tradinghelper.Entity.Sale;
import com.example.tradinghelper.Entity.SkinId;
import com.example.tradinghelper.Repository.AverageBySalesRepository;
import com.example.tradinghelper.Repository.AverageSoldRepository;
import com.example.tradinghelper.Entity.AverageSold;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class AverageService {

    @Autowired
    private AverageBySalesRepository averageBySalesRepository;

    @Autowired
    private AverageSoldRepository averageSoldRepository;
    @Autowired
    private SaleService saleService;

    private List<AverageSold> averageSoldList;

    public AverageSold getAverageSold(SkinId id){
        if(averageSoldList == null) averageSoldList = averageSoldRepository.findAll();
        return averageSoldList.stream().filter(skin -> Objects.equals(skin.getId(), id)).findFirst().orElse(null);
    }

    public AverageBySales getAverageBySale(SkinId id){
        return averageBySalesRepository.findById(id).orElse(null);
    }

    public void saveAverageSold(Sale sale){
        if(averageSoldList == null) averageSoldList = averageSoldRepository.findAll();
        AverageSold averageSold = averageSoldList.stream()
                .filter(skin -> Objects.equals(skin.getId(), new SkinId(sale.getChampion(), sale.getName())))
                .findFirst().orElse(null);
        if(averageSold == null){
            averageSold = new AverageSold(new SkinId(sale.getChampion(), sale.getName()), sale.getPrice());
            averageSoldList.add(averageSold);
        }
        else{
            averageSold.recountAverage(sale.getPrice());
        }
        averageSoldRepository.save(averageSold);
    }

    public void saveAverageBySales(AverageBySales average){
        averageBySalesRepository.save(average);
    }

    public void countAverageBySales(){
        List<Sale> saleList = saleService.getAll();
        List<AverageBySales> averageList = new ArrayList<>();

        for(Sale sale:saleList){
            AverageBySales average = averageList.stream()
                    .filter(a -> Objects.equals(a.getId(), new SkinId(sale.getChampion(), sale.getName())))
                    .findAny().orElse(null);
            if(average == null) {
                average = new AverageBySales(new SkinId(sale.getChampion(), sale.getName()), sale.getPrice());
                averageList.add(average);
            }
            else {
                average.recountAverage(sale.getPrice());
            }
            averageBySalesRepository.save(average);
        }
    }
}
