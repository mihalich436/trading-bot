package com.example.tradinghelper.Entity;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "average_sold")
public class AverageSold {
    @EmbeddedId
    private SkinId id;


    private static final int max_num = 30;

    @Column(name = "num")
    private int num;

    @Column(name = "average1")
    private int average1;

    @Column(name = "average2")
    private int average2;

    @Column(name = "average3")
    private int average3;

    @Column(name = "stock")
    private int stock;


    public AverageSold() {
    }

    private void moveAverages(){
        average3 = average2;
        average2 = average1;
        average1 = 0;
        num = 0;
    }

    public void recountAverage(int price){
        if(num >= max_num) moveAverages();
        average1 = (average1 * num + price)/(num + 1);
        num++;
    }

    public AverageSold(SkinId id, int average) {
        this.id = id;
        this.average1 = average;
        average2 = 0;
        average3 = 0;
        num = 1;
    }

    public SkinId getId() {
        return id;
    }

    public void setId(SkinId id) {
        this.id = id;
    }

    public int getAverage() {
        int sum = average1 * num;
        int divider = num;
        if(average2 > 0){
            sum += average2 * max_num;
            divider += max_num;
        }if(average3 > 0){
            sum += average3 * max_num / 2;
            divider += max_num / 2;
        }
        return sum / divider;
    }

    public int getAverage1() {
        return average1;
    }

    public void setAverage1(int average1) {
        this.average1 = average1;
    }

    public int getAverage2() {
        return average2;
    }

    public void setAverage2(int average2) {
        this.average2 = average2;
    }

    public int getAverage3() {
        return average3;
    }

    public void setAverage3(int average3) {
        this.average3 = average3;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    @Override
    public String toString() {
        return "AverageSold{" +
                "id=" + id +
                ", num=" + num +
                ", average1=" + average1 +
                ", average2=" + average2 +
                ", average3=" + average3 +
                ", stock=" + stock +
                '}';
    }
}
