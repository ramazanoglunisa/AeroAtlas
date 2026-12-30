
package com.aeroatlas.entity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AircraftFavoriteId implements Serializable {

    private Integer userId;
    private Integer aircraftId;

    public AircraftFavoriteId() {
    }

    public AircraftFavoriteId(Integer userId, Integer aircraftId) {
        this.userId = userId;
        this.aircraftId = aircraftId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Integer aircraftId) {
        this.aircraftId = aircraftId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AircraftFavoriteId that)) return false;

        return Objects.equals(userId, that.userId)
                && Objects.equals(aircraftId, that.aircraftId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, aircraftId);
    }
}
