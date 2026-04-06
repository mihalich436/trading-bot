package com.example.tradinghelper.Entity;

import javax.persistence.*;

@Entity
@Table(name = "autoseller")
public class AutoSeller {

    @Id
    @Column(name = "skin_id")
    private String skinId;

    @Column(name = "price_min")
    private int priceMin;

    @Column(name = "price_max")
    private int priceMax;

    @Column(name = "active")
    private boolean active;

    @Transient
    private long lastUpdate;

    public AutoSeller() {
    }

    public AutoSeller(String skinId, int priceMin, int priceMax) {
        this.skinId = skinId;
        if(priceMin < priceMax) {
            this.priceMin = priceMin;
            this.priceMax = priceMax;
        }
        else{
            this.priceMin = priceMax;
            this.priceMax = priceMin;
        }
        active = false;
    }

    public String getSkinId() {
        return skinId;
    }

    public void setSkinId(String skinId) {
        this.skinId = skinId;
    }

    public int getPriceMin() {
        return priceMin;
    }

    public void setPriceMin(int priceMin) {
        this.priceMin = priceMin;
    }

    public int getPriceMax() {
        return priceMax;
    }

    public void setPriceMax(int priceMax) {
        this.priceMax = priceMax;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public long getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(long lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public String toString() {
        return "AutoSeller{" +
                "skinId='" + skinId + '\'' +
                ", priceMin=" + priceMin +
                ", priceMax=" + priceMax +
                ", active=" + active +
                '}';
    }
}
