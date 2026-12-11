package com.selfdriving.server.dto;

import lombok.Data;
import java.util.List;

@Data
public class CarRequest {
    private String brand;
    private String model;
    private Integer year;
    private String fuelType;
    private Boolean isTBoard = false;
    private Double dailyRate;
    private Double kmRate;
    private Integer allowedKm;
    private String location;
    private List<String> images;
    private Long ownerId;
    private Long organizationId;
}
