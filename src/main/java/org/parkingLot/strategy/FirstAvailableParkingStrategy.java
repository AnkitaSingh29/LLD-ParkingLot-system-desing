package org.parkingLot.strategy;

import org.parkingLot.enums.SpotType;
import org.parkingLot.enums.VehicleType;
import org.parkingLot.model.ParkingSpot;

import java.util.List;


public class FirstAvailableParkingStrategy implements ParkingStrategy{


    @Override
    public ParkingSpot findSpot(VehicleType vehicleType, List<ParkingSpot> availableSpots) {

        //first we will search the desginated spot based on spot type
        SpotType preferredSpotType = getSpotType(vehicleType);

        for(ParkingSpot spot: availableSpots)
        {
            if(spot.isAvailable() == true  && spot.getSpotType() == preferredSpotType )
            {
                return spot;
            }
        }
        //second pass I will check if there are any larger spots which can accomodate current vehicle
        for(ParkingSpot spot: availableSpots)
        {
            if(spot.isAvailable() == true  && isCompatible(vehicleType , spot.getSpotType()) && spot.getSpotType() != preferredSpotType )
            {
                return spot;
            }
        }
        return null;
    }

    public SpotType getSpotType(VehicleType vehicleType)
    {
        return switch (vehicleType)
        {
            case TRUCK -> SpotType.LARGE;
            case CAR -> SpotType.COMPACT ;
            case TWO_WHEELER -> SpotType.MOTORCYCLE; // all spots can accomodate two wheeler
        };
    }

    public boolean isCompatible(VehicleType vehicleType, SpotType spotType)
    {
        return switch (vehicleType)
        {
            case TRUCK -> spotType == SpotType.LARGE;
            case CAR -> spotType == SpotType.COMPACT || spotType == SpotType.LARGE;
            case TWO_WHEELER -> true; // all spots can accomodate two wheeler
        };
    }


}
