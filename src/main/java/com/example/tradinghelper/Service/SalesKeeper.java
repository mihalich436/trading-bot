package com.example.tradinghelper.Service;

import com.example.tradinghelper.Entity.InventoryStackable;
import com.example.tradinghelper.Entity.Metadata;
import com.example.tradinghelper.Entity.Sale;
import com.example.tradinghelper.Entity.Stackable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SalesKeeper {

    @Autowired
    private StackableService stackableService;
    @Autowired
    private SaleService saleService;

    private List<Sale> saleList;
    private List<String> removedSaleIDs = new ArrayList<>();
    private List<Stackable> openList;
    private List<Stackable> stackableList;

    private List<InventoryStackable> inventory;

    //sales from db

    public List<Sale> getSaleList() {
        if(saleList == null) saleList = saleService.getAll();
        return saleList;
    }

    public void addSale(Stackable stackable){
        if(saleList == null) saleList = saleService.getAll();
        Sale sale = new Sale(stackable.getSale_id(), stackable.getUtc_start(),
                stackable.getPrice(), stackable.getMetadata().getChampion(), stackable.getMetadata().getName());
        saleList.add(sale);
        stackableService.save(stackable);
    }

    public boolean removeSale(Stackable stackable){
        if(stackable == null) return false;
        if(saleList == null) saleList = saleService.getAll();
        boolean removed = saleList.removeIf(s -> Objects.equals(s.getId(), stackable.getSale_id()));
        if(removed) {
            saleService.delete(stackable.getSale_id());
            removedSaleIDs.add(stackable.getSale_id());
        }
        return removed;
    }

    public boolean removeSale(Sale sale){
        if(sale == null) return false;
        if(saleList == null) saleList = saleService.getAll();
        boolean removed = saleList.removeIf(s -> Objects.equals(s.getId(), sale.getId()));
        if(removed) saleService.delete(sale);
        return removed;
    }

    public void removeAllSales(Collection<Sale> sales){
        if(sales == null) return;
        if(saleList == null) saleList = saleService.getAll();
        if (saleList.removeAll(sales))
            saleService.deleteAll(sales);
    }

    public void removeAllStackablesFromSales(Collection<Stackable> stackables){
        if(stackables == null) return;
        if(saleList == null) saleList = saleService.getAll();
        for(Stackable stackable:stackables){
            saleList.removeIf(s -> Objects.equals(s.getId(), stackable.getSale_id()));
        }
    }

    //open sales, that I am selling
    public List<Stackable> getOpenList() {
        return openList;
    }

    public void setOpenList(List<Stackable> openList) {
        this.openList = openList;
    }

    public void setOpenList(Stackable[] open){
        this.openList = Arrays.stream(open).collect(Collectors.toList());
    }

    public void addOpen(Stackable stackable){
        if(openList == null) openList = new ArrayList<>();
        openList.add(stackable);
    }

    public Stackable getOpen(Metadata metadata){
        if(openList == null) return null;
        return openList.stream().filter(open -> Objects.equals(open.getMetadata(), metadata))
                .findFirst().orElse(null);
    }

    public boolean removeOpen(Stackable stackable){
        if(stackable == null) return false;
        return openList.removeIf(s -> Objects.equals(s.getSale_id(), stackable.getSale_id()));
    }

    public boolean removeAllOpen(Collection<Stackable> open){
        if(open == null) return false;
        return openList.removeAll(open);
    }

    //available stackables at the market

    public List<Stackable> getStackableList() {
        return stackableList;
    }

    public void setStackableList(List<Stackable> stackableList) {
        this.stackableList = stackableList;
    }

    public void setStackableList(Stackable[] stackables){
        this.stackableList = Arrays.stream(stackables).collect(Collectors.toList());
    }

    public void addStackable(Stackable stackable){
        if(stackableList == null) stackableList = new ArrayList<>();
        stackableList.add(stackable);
    }

    public boolean removeStackable(Stackable stackable){
        if(stackable == null || stackableList == null) return false;
        return stackableList.removeIf(s -> Objects.equals(s.getSale_id(), stackable.getSale_id()));
    }

    public boolean removeAllStackables(Collection<Stackable> stackables){
        if(stackables == null) return false;
        return stackableList.removeAll(stackables);
    }

    public Stackable getStackable(Metadata metadata){
        if(stackableList == null || metadata == null) return null;
        return stackableList.stream()
                .filter(stck -> Objects.equals(stck.getMetadata(), metadata))
                .findFirst().orElse(null);
    }

    //removed sales

    public List<String> getRemovedSaleIDs() {
        return removedSaleIDs;
    }

    public boolean removedSaleIDsContains(String saleID){
        return removedSaleIDs.contains(saleID);
    }

    public void removeRemovedSaleID(String saleID){
        removedSaleIDs.remove(saleID);
    }

    //inventory

    public List<InventoryStackable> getInventory() {
        return inventory;
    }

    public void setInventory(List<InventoryStackable> inventory) {
        this.inventory = inventory;
    }
}
