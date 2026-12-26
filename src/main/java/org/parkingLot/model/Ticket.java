package org.parkingLot.model;

import org.parkingLot.enums.TicketStatus;
import org.parkingLot.enums.VehicleType;

import java.time.LocalDateTime;
import java.util.UUID;

public class Ticket {

    private final UUID ticketId;
    private final LocalDateTime entryTime;
    LocalDateTime exitTime;
    private final String spotId;
    private final String licensePlate;
    VehicleType vehicleType;
    TicketStatus ticketStatus;

    public Ticket(UUID ticketId,String spotId, String licensePlate, VehicleType vehicleType, LocalDateTime entryTime) {
        this.ticketId = ticketId;
        this.spotId = spotId;
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
        this.entryTime = entryTime;
    }


    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public void setTicketStatus(TicketStatus ticketStatus) {
        this.ticketStatus = ticketStatus;
    }
}
