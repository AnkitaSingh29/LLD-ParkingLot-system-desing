package org.parkingLot.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ParkingFloor {

    private String floorId;
    private List<ParkingSpot> parkingSpots;

    public ParkingFloor(String floorId, List<ParkingSpot> parkingSpots)
    {
        this.floorId = floorId;
        this.parkingSpots = new ArrayList<>(parkingSpots);
    }

    public List<ParkingSpot> getParkingSpots()
    {
        return Collections.unmodifiableList(parkingSpots);
    }

    @Override
    public String toString() {
        return "ParkingFloor{" +
                "floorId='" + floorId + '\'' +
                ", parkingSpots=" + parkingSpots +
                '}';
    }
}
