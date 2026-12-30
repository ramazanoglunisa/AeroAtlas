
package com.aeroatlas.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "aircraft_operator",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"aircraft_id", "operator_id"})
        }
)
public class AircraftOperator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "aircraft_operator_id")
    private Integer aircraftOperatorId;

    @ManyToOne
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @ManyToOne
    @JoinColumn(name = "operator_id", nullable = false)
    private Operator operator;

    @Column(name = "start_year")
    private Short startYear;

    @Column(name = "end_year")
    private Short endYear;

    @Column(name = "notes")
    private String notes;

    public AircraftOperator() {
    }

    public Integer getAircraftOperatorId() {
        return aircraftOperatorId;
    }

    public void setAircraftOperatorId(Integer aircraftOperatorId) {
        this.aircraftOperatorId = aircraftOperatorId;
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public void setAircraft(Aircraft aircraft) {
        this.aircraft = aircraft;
    }

    public Operator getOperator() {
        return operator;
    }

    public void setOperator(Operator operator) {
        this.operator = operator;
    }

    public Short getStartYear() {
        return startYear;
    }

    public void setStartYear(Short startYear) {
        this.startYear = startYear;
    }

    public Short getEndYear() {
        return endYear;
    }

    public void setEndYear(Short endYear) {
        this.endYear = endYear;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
