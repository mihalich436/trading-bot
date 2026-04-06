package com.example.tradinghelper.Entity;

import com.fasterxml.jackson.annotation.JsonSetter;

public class InventoryStackable {

    private String _id;
    private Metadata metadata;
    private int balance;
    private int price;
    private int marketPrice;
    private String sale_id;
    private int averagePrice;
    private AutoSeller seller;

    public InventoryStackable() {
    }

    public String get_id() {
        return _id;
    }

    @JsonSetter("stackable_type_id")
    public void set_id(String _id) {
        this._id = _id;
    }

    public Metadata getMetadata() {
        return metadata;
    }

    public void setMetadata(Metadata metadata) {
        this.metadata = metadata;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getMarketPrice() {
        return marketPrice;
    }

    public void setMarketPrice(int marketPrice) {
        this.marketPrice = marketPrice;
    }

    public String getSale_id() {
        return sale_id;
    }

    public void setSale_id(String sale_id) {
        this.sale_id = sale_id;
    }

    public int getBalance() {
        return balance;
    }

    public void setBalance(int balance) {
        this.balance = balance;
    }

    public int getAveragePrice() {
        return averagePrice;
    }

    public void setAveragePrice(int averagePrice) {
        this.averagePrice = averagePrice;
    }

    public AutoSeller getSeller() {
        return seller;
    }

    public void setSeller(AutoSeller seller) {
        this.seller = seller;
    }

    @Override
    public String toString() {
        return "InventoryStackable{" +
                "_id='" + _id + '\'' +
                ", metadata=" + metadata +
                ", balance=" + balance +
                '}';
    }
}
