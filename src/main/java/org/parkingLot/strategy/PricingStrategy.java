package org.parkingLot.strategy;

import org.parkingLot.enums.VehicleType;

public interface PricingStrategy {
    Double getRate(VehicleType vehicleType);
}
