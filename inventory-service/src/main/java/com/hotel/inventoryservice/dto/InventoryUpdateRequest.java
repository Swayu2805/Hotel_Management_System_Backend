package com.hotel.inventoryservice.dto;

public class InventoryUpdateRequest {
    private Long roomId;
    private Integer quantity;

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}