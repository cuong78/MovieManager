package com.group5.movietheater.service;

import java.util.List;
import java.util.Map;

public interface PrintService {
    List<String> getAvailablePrinters();

    void printTicket(String printerName, Map<String, Object> ticketData);

    void printMultipleTickets(String printerName, List<Map<String, Object>> ticketsData);

    byte[] generateTicketImage(Map<String, Object> ticketData) throws Exception;
}
