package com.example;

public class Manufacturer extends Entity {
    private String name;
    private String country;

    public Manufacturer() {}

    public Manufacturer(Long id, String name, String country) {
        super(id);
        this.name = name;
        this.country = country;
    }

    public Manufacturer(String name, String country) {
        this.name = name;
        this.country = country;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    @Override
    public String toString() {
        return "Manufacturer{id=" + getId() + ", name='" + name + "', country='" + country + "'}";
    }
}
