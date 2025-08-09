package com.group5.movietheater.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.*;

import com.group5.movietheater.enums.TicketStatus;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ticketId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showtime_detail_id", nullable = false)
    private ShowtimeDetail showtimeDetail;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Enumerated(EnumType.STRING)
    private TicketStatus status = TicketStatus.UNUSED; // Thêm trạng thái vé

    private String qrToken; // Thêm token cho QR code

    @PrePersist
    public void generateQrToken() {
        if (this.qrToken == null) {
            this.qrToken = UUID.randomUUID().toString();
        }
    }
}
