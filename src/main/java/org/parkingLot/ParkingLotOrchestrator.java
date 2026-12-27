package org.parkingLot;

import org.parkingLot.enums.VehicleType;
import org.parkingLot.model.ParkingFloor;
import org.parkingLot.model.ParkingSpot;
import org.parkingLot.model.Ticket;
import org.parkingLot.strategy.ParkingStrategy;
import org.parkingLot.strategy.PaymentStrategy;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class ParkingLotOrchestrator {


        private final List<ParkingFloor> floors;
        private final ParkingStrategy parkingStrategy;
        private final Set<String> occupiedSpots;
        private final Map<UUID, Ticket> activeTickets;// this needs to be thread safe to avoid duplicate license plate addition
        private PaymentStrategy paymentStrategy;

        ParkingLotOrchestrator(List<ParkingFloor> floors, ParkingStrategy parkingStrategy)
        {
            this.floors = List.copyOf(floors);
            this.parkingStrategy = parkingStrategy;
            this.occupiedSpots = new HashSet<>();
            this.activeTickets = new ConcurrentHashMap<>();


        }

        public Ticket parkVehicle(String licenseNumber, VehicleType vehicleType)
        {

            //1. get the spot to park the current vehicle
            ParkingSpot spot = parkingStrategy.findSpot(vehicleType, getAllParkingSpots());

            if(spot == null)
            {
                throw new RuntimeException("No parking spot available. Visit later !!!!");
            }

            occupiedSpots.add(spot.getSpotId());

            Ticket ticket = null;
            boolean spotOccupied = false;
            boolean ticketRegistered = false;
            try {

                spotOccupied = spot.tryOccupy();
                if(!spotOccupied)
                {
                    throw new RuntimeException("Spot could not be occupied. Kindly retry !!!!");
                }

                ticket = createTicket(spot, licenseNumber, vehicleType);

                Ticket existingTicket = activeTickets.putIfAbsent(ticket.getTicketId(), ticket);
                return ticket;
            }
            catch (Exception originalException)
            {
               rollback(spotOccupied, spot, ticket, licenseNumber, ticketRegistered,originalException);
               throw new RuntimeException("Spot reservation process failed. Kindly retry !!!!",originalException);
            }
        }

        public double exitVehicle(UUID ticketId, PaymentStrategy paymentStrategy)
        {
            if(ticketId == null )
            {
                throw new RuntimeException("Invalid ticketID");
            }

            Ticket ticket = activeTickets.get(ticketId);
            if(ticket == null)
            {
                throw new RuntimeException("Ticket not found or already used");
            }
            LocalDateTime exitTime = LocalDateTime.now();
            double fee = computeFee(ticket.getEntryTime(), exitTime, ticket.getVehicleType(), paymentStrategy);
            occupiedSpots.remove(ticket.getSpotId());
            activeTickets.remove(ticketId);
            return fee;



        }
        private double computeFee(LocalDateTime entryTime, LocalDateTime exitTime, VehicleType vehicleType, PaymentStrategy paymentStrategy)
        {
            long duration = ChronoUnit.HOURS.between(entryTime, exitTime);
            return  duration * paymentStrategy.getRate(vehicleType);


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