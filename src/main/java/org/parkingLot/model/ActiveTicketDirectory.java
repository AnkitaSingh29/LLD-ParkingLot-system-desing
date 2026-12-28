package org.parkingLot.model;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ActiveTicketDirectory {

    private final Map<String, Ticket> activeLicenseDirectory;
    private final Map<UUID, Ticket> activeTicketDirectory;

    public ActiveTicketDirectory()
    {
        activeLicenseDirectory = new ConcurrentHashMap<>();
        activeTicketDirectory = new ConcurrentHashMap<>();
    }

    public Ticket register(Ticket ticket)
    {
        if(ticket == null)
            throw new RuntimeException("Provide valid ticket for registration !!");

        Ticket ticketInLicenseDirectory = activeLicenseDirectory.putIfAbsent(ticket.getlicensePlate(), ticket);

        if(ticketInLicenseDirectory!= null)
            return ticketInLicenseDirectory;

        Ticket ticketInTicketDirectory = activeTicketDirectory.putIfAbsent(ticket.getTicketId(), ticket);

        if(ticketInTicketDirectory != null) {
            activeLicenseDirectory.remove(ticket.getlicensePlate(), ticket);
            return ticketInTicketDirectory;
        }


        return ticket;
    }


    public Ticket findByLicense(String licenseNumber)
    {
        return activeLicenseDirectory.get(licenseNumber);
    }
    public Ticket findByTicketId(UUID ticketID)
    {
        return activeTicketDirectory.get(ticketID);
    }
    public boolean removeTicket(UUID ticketID)
    {
        if(ticketID == null)
        {
            throw new RuntimeException("Kindly enter a valid ticketId!!!!!");
        }
        Ticket ticket = activeTicketDirectory.get(ticketID);
        if(ticket == null)
        {
            return false;
        }
        activeLicenseDirectory.remove(ticket.getlicensePlate(), ticket);
        activeTicketDirectory.remove(ticketID,ticket);
        return true;
    }
}
