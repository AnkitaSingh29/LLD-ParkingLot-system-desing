package org.parkingLot;

import org.parkingLot.enums.TicketStatus;
import org.parkingLot.enums.VehicleType;
import org.parkingLot.model.ParkingFloor;
import org.parkingLot.model.ParkingSpot;
import org.parkingLot.model.Ticket;
import org.parkingLot.strategy.ParkingStrategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class ParkingLotEntryOrchestrator {


        private final List<ParkingFloor> floors;
        private final ParkingStrategy parkingStrategy;

        private final Map<String, Ticket> activeTickets = new ConcurrentHashMap<>(); // this needs to be thread safe to avoid duplicate license plate addition

        ParkingLotEntryOrchestrator(List<ParkingFloor> floors, ParkingStrategy parkingStrategy)
        {
            this.floors = List.copyOf(floors);
            this.parkingStrategy = parkingStrategy;

        }

        public Ticket parkVehicle(String licenseNumber, VehicleType vehicleType)
        {
            //1. first check if there is active ticket for the provided license, if already exits provide the same ticket
            Ticket alreadyExistingTicket = activeTickets.get(licenseNumber);
            if(alreadyExistingTicket !=null)
            {
                return alreadyExistingTicket;
            }
            //2. get the spot to park the current vehicle
            ParkingSpot spot = parkingStrategy.findSpot(vehicleType, getAllParkingSpots());

            if(spot == null)
            {
                throw new RuntimeException("No parking spot available. Visit later !!!!");
            }
            Ticket ticket = null;
            boolean spotOccupied = false;
            boolean ticketRegistered = false;
            try {

                spotOccupied = spot.tryOccupy();
                if(!spotOccupied)
                {
                    throw new RuntimeException("Spot could not be occupied. Kindly retry !!!!");
                }

                //3. once the parking spot is available lets create ticket
                ticket = createTicket(spot, licenseNumber, vehicleType);


                //4. Update the active ticket map
                Ticket existingTicket = activeTickets.putIfAbsent(licenseNumber, ticket);

                if(existingTicket != null)
                {

                    if (spotOccupied == true)
                        spot.release();
                    if (ticket != null) {
                        ticket.setTicketStatus(TicketStatus.CANCELLED);
                    }
                    return existingTicket;

                }

                ticketRegistered = true;

                return ticket;
            }
            catch (Exception originalException)
            {
               rollback(spotOccupied, spot, ticket, licenseNumber, ticketRegistered,originalException);
               throw new RuntimeException("Spot reservation process failed. Kindly retry !!!!",originalException);
            }
        }

        public List<ParkingSpot> getAllParkingSpots()
        {
            List<ParkingSpot> allParkingSpots = new ArrayList<>();
            for(ParkingFloor floor : floors)
            {
                allParkingSpots.addAll(floor.getParkingSpots());
            }
            return allParkingSpots;
        }

        public Ticket createTicket(ParkingSpot spot, String licenseNumber, VehicleType vehicleType)
        {
             Ticket ticket = new Ticket(UUID.randomUUID(),spot.getSpotId(),licenseNumber, vehicleType, LocalDateTime.now());
             ticket.setTicketStatus(TicketStatus.ACTIVE);
             return ticket;

        }

        public void rollback(boolean spotOccupied, ParkingSpot spot, Ticket ticket, String licenseNumber, boolean ticketRegistered, Exception originalException)
        {
            if(spotOccupied == true) {

                try{
                    spot.release();
                } catch (Exception cleanupException) {
                    originalException.addSuppressed(cleanupException);
                }
            }
            if (ticket != null) {
                try {
                    ticket.cancelTicketBooking();
                }
                catch (Exception cleanupException) {
                    originalException.addSuppressed(cleanupException);
                }
            }

            if(ticket!= null && ticketRegistered )
            {
                try{
                    activeTickets.remove(licenseNumber, ticket);
                }
                catch (Exception cleanupException) {
                    originalException.addSuppressed(cleanupException);
                }
            }


        }
}