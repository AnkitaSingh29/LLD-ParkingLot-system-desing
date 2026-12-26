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
public class ParkingLotOrchestrator {


        private final List<ParkingFloor> floors;
        private final ParkingStrategy parkingStrategy;

        private final Map<String, Ticket> activeTickets = new ConcurrentHashMap<>(); // this needs to be thread safe to avoid duplicate license plate addition

        ParkingLotOrchestrator(List<ParkingFloor> floors, ParkingStrategy parkingStrategy)
        {
            this.floors = List.copyOf(floors);
            this.parkingStrategy = parkingStrategy;

        }

        public Ticket parkVehicle(String licenseNumber, VehicleType vehicleType)
        {
            //1. first check if there is active ticket for the provided license, if already exits provide the same ticket
            if(activeTickets.containsKey(licenseNumber))
            {
                return activeTickets.get(licenseNumber);
            }
            //2. get the spot to park the current vehicle
            ParkingSpot spot = parkingStrategy.findSpot(vehicleType, getAllParkingSpots());
            if(spot == null)
            {
                throw new RuntimeException("No parking spot available. Visit later !!!!");
            }
            Ticket ticket = null;
            try {
                spot.tryOccupy();

                //3. once the parking spot is available lets create ticket

                ticket = createTicket(spot, licenseNumber, vehicleType);

                //4. Update the active ticket map
                activeTickets.putIfAbsent(licenseNumber, ticket);
                return ticket;
            }
           catch (Exception e)
           {
               spot.release();
               if(ticket != null)
               {
                   ticket.setTicketStatus(TicketStatus.CANCELLED);
               }
               if(activeTickets.containsKey(licenseNumber))
               {
                   activeTickets.remove(licenseNumber);
               }
               throw new RuntimeException("Spot reservation process failed. Kindly retry !!!!");
           }


        }



        //1. when a vehicle arrives we need to update the active ticket list and register the license plate and create ticket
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
}