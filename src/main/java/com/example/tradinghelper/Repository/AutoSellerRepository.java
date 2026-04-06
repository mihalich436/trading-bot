package com.example.tradinghelper.Repository;

import com.example.tradinghelper.Entity.AutoSeller;
import com.example.tradinghelper.Entity.SkinId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutoSellerRepository extends JpaRepository<AutoSeller, SkinId> {
}
