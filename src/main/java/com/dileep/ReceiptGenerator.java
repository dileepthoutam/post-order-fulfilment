package com.dileep;

public class ReceiptGenerator {

    public ReceiptDocument generate(TicketEvent ticketEvent, String sourceQueue) {
        String fileName = "receipt-" + ticketEvent.getId() + ".txt";
        String contents = """
                Ticket Fulfilment Receipt
                ========================
                Ticket Id: %s
                Customer: %s
                Journey: %s
                Ticket Type: %s
                Status: %s
                Source Queue: %s
                Created At: %s
                Updated At: %s
                """.formatted(
                ticketEvent.getId(),
                ticketEvent.getCustomerName(),
                ticketEvent.getJourneyName(),
                ticketEvent.getTicketType(),
                ticketEvent.getStatus(),
                sourceQueue,
                ticketEvent.getCreatedAt(),
                ticketEvent.getUpdatedAt()
        );
        return new ReceiptDocument(fileName, contents);
    }
}
