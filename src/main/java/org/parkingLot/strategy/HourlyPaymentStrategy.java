package org.parkingLot.strategy;

import org.parkingLot.enums.SpotType;
import org.parkingLot.enums.VehicleType;

public class HourlyPaymentStrategy implements PaymentStrategy{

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
