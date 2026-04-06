package com.example.tradinghelper.Entity;

import javax.persistence.*;

@Entity
@Table(name = "average_by_sales")
public class AverageBySales {
    @EmbeddedId
    private SkinId id;

    @Column(name = "average")
    private int average;

    @Column(name = "num")
    private int num;

    public AverageBySales() {
    }

    public void recountAverage(int price){
        average = (average * num + price)/(num + 1);
        num++;
    }

    public AverageBySales(SkinId id, int average) {
        this.id = id;
        this.average = average;
        num = 1;
    }

    public SkinId getId() {
        return id;
    }

    public void setId(SkinId id) {
        this.id = id;
    }

    public int getAverage() {
        return average;
    }

    public void setAverage(int average) {
        this.average = average;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    @Override
    public String toString() {
        return "AverageBySales{" +
                "id=" + id +
                ", average=" + average +
                ", num=" + num +
                '}';
    }
}
