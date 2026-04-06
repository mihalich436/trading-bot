package com.example.tradinghelper.Repository;

import com.example.tradinghelper.Entity.AverageBySales;
import com.example.tradinghelper.Entity.SkinId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AverageBySalesRepository extends JpaRepository<AverageBySales, SkinId> {
}
