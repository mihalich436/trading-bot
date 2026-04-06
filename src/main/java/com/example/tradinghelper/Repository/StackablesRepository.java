package com.example.tradinghelper.Repository;

import com.example.tradinghelper.Entity.Stackable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StackablesRepository extends JpaRepository<Stackable, String> {
}
