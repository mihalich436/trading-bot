package com.example.tradinghelper.Repository;

import com.example.tradinghelper.Entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesRepository extends JpaRepository<Sale, String> {
}
