package com.example.tradinghelper.Service;

import com.example.tradinghelper.Entity.Metadata;
import com.example.tradinghelper.Entity.Stackable;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class MyOpenStackables {

    private List<Stackable> openList;

    public void init(List<Stackable> stackableList){
        this.openList = stackableList;
    }

    public List<Stackable> getOpenList() {
        return openList;
    }

    public Stackable get(@NotNull Metadata metadata){
        if(openList == null) return null;
        return openList.stream()
                .filter(stck -> Objects.equals(stck.getMetadata(), metadata))
                .findFirst().orElse(null);

    }

    public Stackable get(@NotNull String sale_id){
        if(openList == null) return null;
        return openList.stream()
                .filter(stck -> Objects.equals(stck.getSale_id(), sale_id))
                .findFirst().orElse(null);

    }

    public void update(Stackable stackableNew, Stackable stackableOLd){
        if(openList == null) return;
        if(stackableOLd != null) openList.remove(stackableOLd);
        if(stackableNew != null) openList.add(stackableNew);
    }

    public void update(@NotNull Stackable stackableNew){
        if(openList == null) return;
        openList.stream()
                .filter(stck -> stck.getMetadata() == stackableNew.getMetadata()).findFirst()
                .ifPresent(stackableOLd -> openList.remove(stackableOLd));
        openList.add(stackableNew);
    }
}
