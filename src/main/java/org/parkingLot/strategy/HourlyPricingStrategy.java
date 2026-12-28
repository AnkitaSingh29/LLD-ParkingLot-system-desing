package org.parkingLot.strategy;

import org.parkingLot.enums.VehicleType;

public class HourlyPricingStrategy implements PricingStrategy {

    public Double getRate(VehicleType vehicleType)
    {
        return switch (vehicleType)
        {
            case  TWO_WHEELER -> 100.00;
            case TRUCK -> 200.00;
            case CAR -> 150.00;
        };
    }
}
