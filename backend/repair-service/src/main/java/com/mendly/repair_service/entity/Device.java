
package com.mendly.repair_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "devices")
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Device category is required")
    private String category;

    @NotBlank(message = "Device brand is required")
    private String brand;

    @NotBlank(message = "Device model is required")
    private String model;

    public Device() {
    }

    public Device(String category, String brand, String model) {
        this.category = category;
        this.brand = brand;
        this.model = model;
    }

    public Long getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}