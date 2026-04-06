package com.example.tradinghelper.Repository;

import com.example.tradinghelper.Entity.AverageSold;
import com.example.tradinghelper.Entity.SkinId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AverageSoldRepository extends JpaRepository<AverageSold, SkinId> {
}
