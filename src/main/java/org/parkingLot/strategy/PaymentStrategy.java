package org.parkingLot.strategy;

import org.parkingLot.enums.SpotType;
import org.parkingLot.enums.VehicleType;

public interface PaymentStrategy {
    Double getRate(VehicleType vehicleType);
}
