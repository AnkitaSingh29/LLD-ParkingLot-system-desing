package org.parkingLot.model;

import org.parkingLot.enums.SpotType;

import java.util.concurrent.atomic.AtomicBoolean;

public class ParkingSpot {

    private final String spotId;

    private final SpotType spotType;

    private final AtomicBoolean occupancy = new AtomicBoolean(false);

    //when creating new parking spot i need to have the id and type of the spot
    public ParkingSpot(String spotId, SpotType type)
    {
        this.spotId = spotId;
        this.spotType = type;
    }

    //for each parking spot I need to check if it occupied, i need to try to occupy if free and release on exit
    public boolean tryOccupy() {
        return occupancy.compareAndSet(false, true);
    }

    public void release()
    {
        occupancy.set(false);
    }

    public boolean isAvailable()
    {
        return !occupancy.get(); // initially when not occupied we are storing occupancy as false so when this method is called we need to return true instead)
    }

    public SpotType getSpotType()
    {
        return spotType;
    }
    public String getSpotId()
    {
        return spotId;
    }

    @Override
    public String toString() {
        return "ParkingSpot{" +
                "spotId='" + spotId + '\'' +
                ", spotType=" + spotType +
                ", occupancy=" + occupancy +
                '}';
    }
}