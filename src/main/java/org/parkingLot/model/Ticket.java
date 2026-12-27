package org.parkingLot.model;

import org.parkingLot.enums.TicketStatus;
import org.parkingLot.enums.VehicleType;

import java.time.LocalDateTime;
import java.util.UUID;

public class Ticket {

    private final UUID ticketId;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private final String spotId;
    private final String licensePlate;
    private final VehicleType vehicleType;
    private TicketStatus ticketStatus;

    public Ticket(UUID ticketId,String spotId, String licensePlate, VehicleType vehicleType, LocalDateTime entryTime) {
        this.ticketId = ticketId;
        this.spotId = spotId;
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
        this.entryTime = entryTime;
        ticketStatus = TicketStatus.ACTIVE;
    }



    public void cancelTicketBooking()
    {
        if(ticketStatus == TicketStatus.ACTIVE) {
            ticketStatus = TicketStatus.CANCELLED;
        }
        else
            throw new IllegalStateException("Cannot cancel inactive status ticket. The current ticket status is"+ticketStatus);
    }
    public void completeTicketBooking()
    {
        if(ticketStatus== TicketStatus.ACTIVE) {
            ticketStatus = TicketStatus.COMPLETED;
            exitTime = LocalDateTime.now();
        }
        else
            throw new IllegalStateException("Cannot complete inactive status ticket. The current ticket status is"+ticketStatus);
    }

}

