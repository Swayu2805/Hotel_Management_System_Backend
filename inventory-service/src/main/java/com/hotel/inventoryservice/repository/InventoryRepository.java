package com.hotel.inventoryservice.repository;

import com.hotel.inventoryservice.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByRoomId(Long roomId);
    List<Inventory> findByHotelId(Long hotelId);
}