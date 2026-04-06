package com.example.tradinghelper.Entity;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class Metadata {
    @Column(name = "champion")
    private String champion;
    @Column(name = "name")
    private String name;

    public Metadata() {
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
        return "Metadata{" +
                "champion='" + champion + '\'' +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Metadata metadata = (Metadata) o;
        return Objects.equals(champion, metadata.champion) && Objects.equals(name, metadata.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(champion, name);
    }
}
