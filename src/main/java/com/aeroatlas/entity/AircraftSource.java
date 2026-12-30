
package com.aeroatlas.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "aircraft_source")
public class AircraftSource {

    @EmbeddedId
    private AircraftSourceId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("aircraftId")
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("sourceId")
    @JoinColumn(name = "source_id", nullable = false)
    private Source source;

    @Column(name = "access_date", nullable = false)
    private LocalDate accessDate;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public AircraftSource() {
    }

    @PrePersist
    protected void onCreate() {
        if (accessDate == null) {
            accessDate = LocalDate.now();
        }
    }

    public AircraftSourceId getId() {
        return id;
    }

    public void setId(AircraftSourceId id) {
        this.id = id;
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public void setAircraft(Aircraft aircraft) {
        this.aircraft = aircraft;
    }

    public Source getSource() {
        return source;
    }

    public void setSource(Source source) {
        this.source = source;
    }

    public LocalDate getAccessDate() {
        return accessDate;
    }

    public void setAccessDate(LocalDate accessDate) {
        this.accessDate = accessDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
