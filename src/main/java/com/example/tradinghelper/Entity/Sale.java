package com.example.tradinghelper.Entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "sales")
public class Sale {
    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "utc_start")
    private long utc_start;

    @Column(name = "price")
    private int price;

    @Column(name = "champion")
    private String champion;

    @Column(name = "name")
    private String name;

    public Sale() {
    }

    public Sale(String id, long utc_start, int price, String champion, String name) {
        this.id = id;
        this.utc_start = utc_start;
        this.price = price;
        this.champion = champion;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getUtc_start() {
        return utc_start;
    }

    public void setUtc_start(long utc_start) {
        this.utc_start = utc_start;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String getChampion() {
        return champion;
    }

    public void setChampion(String champion) {
        this.champion = champion;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Sale{" +
                "id='" + id + '\'' +
                ", utc_start=" + utc_start +
                ", price=" + price +
                ", champion='" + champion + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}
