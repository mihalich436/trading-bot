package com.example.tradinghelper.Service;

import com.example.tradinghelper.Entity.Metadata;
import com.example.tradinghelper.Entity.Stackable;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class MarketStackables {

    private List<Stackable> stackableList;

    public void init(List<Stackable> stackableList){
        this.stackableList = stackableList;
    }

    public List<Stackable> getStackableList() {
        return stackableList;
    }

    public Stackable get(@NotNull Metadata metadata){
        if(stackableList == null) return null;
        return stackableList.stream()
                .filter(stck -> Objects.equals(stck.getMetadata(), metadata))
                .findFirst().orElse(null);

    }

    public void update(Stackable stackableNew, Stackable stackableOLd){
        if(stackableList == null) return;
        if(stackableOLd != null) stackableList.remove(stackableOLd);
        if(stackableNew != null) stackableList.add(stackableNew);
    }

    public void update(@NotNull Stackable stackableNew){
        if(stackableList == null) return;
        stackableList.stream()
                .filter(stck -> stck.getMetadata() == stackableNew.getMetadata()).findFirst()
                .ifPresent(stackableOLd -> stackableList.remove(stackableOLd));
        stackableList.add(stackableNew);
    }
}
