package com.example.tradinghelper.Entity;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class SkinId implements Serializable {
    @Column(name = "champion")
    private String champion;

    @Column(name = "name")
    private String name;

    public SkinId() {
    }

    public SkinId(String champion, String name) {
        this.champion = champion;
        this.name = name;
    }

    public String getChampion() {
        return champion;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SkinId skinId = (SkinId) o;
        return Objects.equals(champion, skinId.champion) && Objects.equals(name, skinId.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(champion, name);
    }

    @Override
    public String toString() {
        return "SkinId{" +
                "champion='" + champion + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}
