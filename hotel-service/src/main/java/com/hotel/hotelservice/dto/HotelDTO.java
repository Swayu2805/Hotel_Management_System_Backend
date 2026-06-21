package com.hotel.hotelservice.dto;

public class HotelDTO {
    private String name;
    private String address;
    private String city;
    private String country;
    private Integer starRating;
    private String description;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public Integer getStarRating() { return starRating; }
    public void setStarRating(Integer starRating) { this.starRating = starRating; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}