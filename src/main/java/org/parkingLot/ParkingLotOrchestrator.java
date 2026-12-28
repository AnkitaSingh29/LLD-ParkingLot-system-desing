package org.parkingLot;

import org.parkingLot.enums.VehicleType;
import org.parkingLot.model.ActiveTicketDirectory;
import org.parkingLot.model.ParkingFloor;
import org.parkingLot.model.ParkingSpot;
import org.parkingLot.model.Ticket;
import org.parkingLot.strategy.ParkingStrategy;
import org.parkingLot.strategy.PricingStrategy;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;


//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class ParkingLotOrchestrator {


        private final List<ParkingFloor> floors;
        private final ParkingStrategy parkingStrategy;
        private final Map<String, ReentrantLock> licenseLockDirectory;

        private final ActiveTicketDirectory activeTicketDirectory;// this needs to be thread safe to avoid duplicate license plate addition

        public ParkingLotOrchestrator(List<ParkingFloor> floors, ParkingStrategy parkingStrategy)
        {
            this.floors = List.copyOf(floors);
            this.parkingStrategy = parkingStrategy;
            licenseLockDirectory = new ConcurrentHashMap<>();
            this.activeTicketDirectory = new ActiveTicketDirectory();

        }

        public Ticket parkVehicle(String licenseNumber, VehicleType vehicleType)
        {
            ReentrantLock lock = getLock(licenseNumber);
            lock.lock();
            Ticket ticket = null;

            try {
                if (activeTicketDirectory.findByLicense(licenseNumber) != null) {
                    return activeTicketDirectory.findByLicense(licenseNumber);
                }
                //1. get the spot to park the current vehicle
                ParkingSpot spot = parkingStrategy.findSpot(vehicleType, getAllParkingSpots());

                if (spot == null) {

                    ticket = activeTicketDirectory.findByLicense(licenseNumber);
                    if (ticket == null) {
                        throw new RuntimeException("Please retry the spot booking!!!!!");
                    }
                    return ticket;

                }

                boolean spotOccupied = false;
                try {

                    spotOccupied = spot.tryOccupy();
                    System.out.println(Thread.currentThread().getName() + " spotOccupied:" + spotOccupied);
                    if (!spotOccupied) {
                        //Thread.sleep(10000);

                       throw new RuntimeException("Spot booking failed. Kindly retry!!!!");
                    }

                    ticket = createTicket(spot, licenseNumber, vehicleType);

                    Ticket registeredTicket = activeTicketDirectory.register(ticket);

                    if (registeredTicket != ticket) {
                        if (spotOccupied == true)
                            spot.release();
                        ticket.cancelTicketBooking();
                    }
                    return registeredTicket;
                } catch (Exception originalException) {
                    rollback(spotOccupied, spot, ticket, originalException);
                    throw new RuntimeException("Spot reservation process failed. Kindly retry !!!!", originalException);
                }
            }
            finally {
                lock.unlock();
            }
        }
        public ReentrantLock getLock(String licenseNumber)
        {
            return licenseLockDirectory.computeIfAbsent(licenseNumber, key-> new ReentrantLock());


        }
        public double exitVehicle(UUID ticketId, PricingStrategy pricingStrategy)
        {
            if(ticketId == null )
            {
                throw new RuntimeException("Invalid ticketID");
            }

            Ticket ticket = activeTicketDirectory.findByTicketId(ticketId);

            if(ticket == null )
            {
                throw new RuntimeException("Ticket not found or already used");
            }

            ParkingSpot occupiedSpot = getParkingSpotById(ticket.getSpotId());

            if(occupiedSpot == null)
            {
                throw new RuntimeException("No spot occupied by the ticket!!!!");
            }

            LocalDateTime exitTime = LocalDateTime.now();
            double fee = computeFee(ticket.getEntryTime(), exitTime, ticket.getVehicleType(), pricingStrategy);

            ticket.completeTicketBooking();
            occupiedSpot.release();
            boolean ticketDeregestration = activeTicketDirectory.removeTicket(ticketId);
            if(!ticketDeregestration)
            {
                throw new RuntimeException("Ticket could not be removed from the active directory as no active ticket exists");
            }
            return fee;



        }
        private double computeFee(LocalDateTime entryTime, LocalDateTime exitTime, VehicleType vehicleType, PricingStrategy pricingStrategy)
        {
            long duration = ChronoUnit.HOURS.between(entryTime, exitTime);
            System.out.println("The vehicle parked duration="+duration);
            if(duration < 1)
            {
                return 20.00;
            }
            return  duration * pricingStrategy.getRate(vehicleType);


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
        public ParkingSpot getParkingSpotById(String spotId)
        {
            if(spotId ==null)
                return null;
            return  getAllParkingSpots().stream().filter((spot) -> spot.getSpotId().equals(spotId)).findFirst().orElse(null);
        }

        public Ticket createTicket(ParkingSpot spot, String licenseNumber, VehicleType vehicleType)
        {
             Ticket ticket = new Ticket(UUID.randomUUID(),spot.getSpotId(),licenseNumber, vehicleType, LocalDateTime.now());
             return ticket;

        }

        public void rollback(boolean spotOccupied, ParkingSpot spot, Ticket ticket,Exception originalException)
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


        }
}