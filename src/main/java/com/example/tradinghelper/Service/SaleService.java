package com.example.tradinghelper.Service;

import com.example.tradinghelper.Entity.Sale;
import com.example.tradinghelper.Repository.SalesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class SaleService {
    @Autowired
    private SalesRepository salesRepository;

    public List<Sale> getAll(){
        return salesRepository.findAll();
    }

    public Sale get(String id){
        return salesRepository.findById(id).orElse(null);
    }

    public void delete(String id){
        salesRepository.deleteById(id);
    }

    public void delete(Sale sale){
        salesRepository.delete(sale);
    }

    public void deleteAll(Collection<Sale> sales){
        salesRepository.deleteAll(sales);
    }
}
