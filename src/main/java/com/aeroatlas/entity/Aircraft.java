
package com.aeroatlas.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "aircraft")
public class Aircraft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "aircraft_id")
    private Integer aircraftId;

    @Column(name = "model_name", length = 50, nullable = false)
    private String modelName;

    @ManyToOne
    @JoinColumn(name = "manufacturer_id", nullable = false)
    private Manufacturer manufacturer;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private AircraftCategory category;

    @Column(name = "first_flight_year")
    private Short firstFlightYear;

    @Column(name = "production_start_year")
    private Short productionStartYear;

    @Column(name = "production_end_year")
    private Short productionEndYear;

    @Column(name = "max_speed")
    private Integer maxSpeed;

    @Column(name = "range_km")
    private Integer rangeKm;

    @Column(name = "service_ceiling")
    private Integer serviceCeiling;

    @Column(name = "crew_count")
    private Short crewCount;

    @Column(name = "capacity")
    private Integer capacity;

    // Azami faydalı yük kapasitesi (kg)
    @Column(name = "max_payload_kg", precision = 12, scale = 2)
    private BigDecimal maxPayloadKg;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    public Aircraft() {
    }

    public Integer getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Integer aircraftId) {
        this.aircraftId = aircraftId;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public Manufacturer getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(Manufacturer manufacturer) {
        this.manufacturer = manufacturer;
    }

    public AircraftCategory getCategory() {
        return category;
    }

    public void setCategory(AircraftCategory category) {
        this.category = category;
    }

    public Short getFirstFlightYear() {
        return firstFlightYear;
    }

    public void setFirstFlightYear(Short firstFlightYear) {
        this.firstFlightYear = firstFlightYear;
    }

    public Short getProductionStartYear() {
        return productionStartYear;
    }

    public void setProductionStartYear(Short productionStartYear) {
        this.productionStartYear = productionStartYear;
    }

    public Short getProductionEndYear() {
        return productionEndYear;
    }

    public void setProductionEndYear(Short productionEndYear) {
        this.productionEndYear = productionEndYear;
    }

    public Integer getMaxSpeed() {
        return maxSpeed;
    }

    public void setMaxSpeed(Integer maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public Integer getRangeKm() {
        return rangeKm;
    }

    public void setRangeKm(Integer rangeKm) {
        this.rangeKm = rangeKm;
    }

    public Integer getServiceCeiling() {
        return serviceCeiling;
    }

    public void setServiceCeiling(Integer serviceCeiling) {
        this.serviceCeiling = serviceCeiling;
    }

    public Short getCrewCount() {
        return crewCount;
    }

    public void setCrewCount(Short crewCount) {
        this.crewCount = crewCount;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public BigDecimal getMaxPayloadKg() {
        return maxPayloadKg;
    }

    public void setMaxPayloadKg(BigDecimal maxPayloadKg) {
        this.maxPayloadKg = maxPayloadKg;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
