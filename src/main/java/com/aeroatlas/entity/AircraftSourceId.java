
package com.aeroatlas.entity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AircraftSourceId implements Serializable {

    private Integer aircraftId;
    private Integer sourceId;

    public AircraftSourceId() {
    }

    public AircraftSourceId(Integer aircraftId, Integer sourceId) {
        this.aircraftId = aircraftId;
        this.sourceId = sourceId;
    }

    public Integer getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Integer aircraftId) {
        this.aircraftId = aircraftId;
    }

    public Integer getSourceId() {
        return sourceId;
    }

    public void setSourceId(Integer sourceId) {
        this.sourceId = sourceId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AircraftSourceId that)) return false;
        return Objects.equals(aircraftId, that.aircraftId)
                && Objects.equals(sourceId, that.sourceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(aircraftId, sourceId);
    }
}
