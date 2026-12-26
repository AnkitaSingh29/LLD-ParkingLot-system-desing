package org.parkingLot.strategy;


import org.parkingLot.enums.VehicleType;
import org.parkingLot.model.ParkingSpot;

import java.util.List;

public interface ParkingStrategy {


        //based on the strategy return me the available parking spot. It needs the vechile type and the available spots to choose from
        ParkingSpot findSpot(VehicleType vehicleType, List<ParkingSpot> availableSpots);



}
