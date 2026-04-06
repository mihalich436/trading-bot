package com.example.tradinghelper.Entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonSetter;

import javax.persistence.*;

@Entity
@Table(name = "sales")
public class Stackable {
    @Transient
    private String _id;
    @Column(name = "utc_start")
    private long utc_start;
    @Id
    @Column(name = "id")
    @JsonAlias({"sale_id", "_id"})
    private String sale_id;
    @Column(name = "price")
    private int price;
    @Embedded
    private Metadata metadata;

    public Stackable() {
    }

    public String get_id() {
        return _id;
    }

    @JsonSetter("stackable_type_id")
    public void set_id(String _id) {
        this._id = _id;
    }

    public long getUtc_start() {
        return utc_start;
    }

    public void setUtc_start(long utc_start) {
        this.utc_start = utc_start;
    }

    public String getSale_id() {
        return sale_id;
    }

    public void setSale_id(String sale_id) {
        this.sale_id = sale_id;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public Metadata getMetadata() {
        return metadata;
    }

    public void setMetadata(Metadata metadata) {
        this.metadata = metadata;
    }

    @Override
    public String toString() {
        return "Stackable{" +
                "_id=" + _id +
                ", utc_start=" + utc_start +
                ", sale_id=" + sale_id +
                ", price=" + price +
                ", metadata=" + metadata +
                '}';
    }
}
