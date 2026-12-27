package org.parkingLot;

import org.parkingLot.enums.SpotType;
import org.parkingLot.enums.VehicleType;
import org.parkingLot.model.ParkingFloor;
import org.parkingLot.model.ParkingSpot;
import org.parkingLot.model.Ticket;
import org.parkingLot.strategy.FirstAvailableParkingStrategy;
import org.parkingLot.strategy.HourlyPaymentStrategy;

import java.util.List;

public class ParkingLotGateService {
    public static void main(String[] args)
    {
        ParkingSpot spot1 = new ParkingSpot("Spot1", SpotType.COMPACT);
        ParkingSpot spot2 = new ParkingSpot("spot2", SpotType.LARGE);
        ParkingSpot spot3 = new ParkingSpot("spot3", SpotType.MOTORCYCLE);
        ParkingSpot spot4 = new ParkingSpot("spot4", SpotType.COMPACT);
        ParkingSpot spot5 = new ParkingSpot("spot5", SpotType.COMPACT);
        List<ParkingSpot> firstFloorSpots = List.of(spot1,spot2,spot3,spot4,spot5);
        ParkingFloor floor1 = new ParkingFloor("floor1", firstFloorSpots);



        ParkingSpot spot6 = new ParkingSpot("spot6", SpotType.LARGE);
        ParkingSpot spot7 = new ParkingSpot("spot7", SpotType.LARGE);
        ParkingSpot spot8 = new ParkingSpot("spot8", SpotType.MOTORCYCLE);
        ParkingSpot spot9 = new ParkingSpot("spot9", SpotType.COMPACT);
        ParkingSpot spot10 = new ParkingSpot("spot10", SpotType.MOTORCYCLE);
        List<ParkingSpot> secondFloorSpots = List.of(spot6,spot7,spot8,spot9,spot10);
        ParkingFloor floor2 = new ParkingFloor("floor2", secondFloorSpots);

        List<ParkingFloor> floors = List.of(floor1, floor2);
        //My building is ready now I can go ahead and allow the vehicles to come in

        ParkingLotOrchestrator orchestrator = new ParkingLotOrchestrator(floors, new FirstAvailableParkingStrategy());
        Ticket ticket = orchestrator.parkVehicle("17K23492D", VehicleType.TRUCK);

        System.out.println(orchestrator.exitVehicle(ticket.getTicketId(),new HourlyPaymentStrategy()));
    }
}
