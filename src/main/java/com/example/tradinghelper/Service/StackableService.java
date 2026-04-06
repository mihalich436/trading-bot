package com.example.tradinghelper.Service;

import com.example.tradinghelper.Entity.Stackable;
import com.example.tradinghelper.Repository.StackablesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StackableService {
    @Autowired
    private StackablesRepository stackablesRepository;

    public void save(Stackable stackable){
        stackablesRepository.save(stackable);
    }
}
