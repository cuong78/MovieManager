import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import axios from "axios";
import jsPDF from "jspdf";

interface Booking {
  bookingId: string;
  // Thêm các trường khác tùy theo response backend
  status: string;
  createdAt: string;
  tickets: any[];
  // ...
}

const PublicTicketPage: React.FC = () => {
  const { bookingId } = useParams<{ bookingId: string }>();
  const [booking, setBooking] = useState<Booking | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!bookingId) return;
    setLoading(true);
    axios
      .get(`http://localhost:8080/api/booking/public/${bookingId}`)
      .then((res) => {
        if (res.data && res.data.statusCode === 200 && res.data.data) {
          setBooking(res.data.data);
          setError("");
        } else {
          setError("Không tìm thấy vé hoặc vé không hợp lệ.");
          setBooking(null);
        }
      })
      .catch(() => {
        setError("Không tìm thấy vé hoặc vé không hợp lệ.");
        setBooking(null);
      })
      .finally(() => setLoading(false));
  }, [bookingId]);

  if (loading) return <div style={{ textAlign: 'center' }}>Đang tải vé...</div>;
  if (error) return <div style={{ color: 'red', textAlign: 'center' }}>{error}</div>;
  if (!booking) return null;

  // Add an SVG arrow icon for the download button
  const DownloadArrowIcon = () => (
    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
      <path d="M12 4V20M12 20L5 13M12 20L19 13" stroke="#fff" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );

  return (
    <div style={{ maxWidth: 1200, margin: '40px auto', padding: 0 }}>
      <h2 style={{ textAlign: 'center', color: '#ff9800', margin: '32px 0 24px', letterSpacing: 2 }}>Movie Ticket</h2>
      <div style={{ display: 'flex', flexWrap: 'wrap', gap: 40, justifyContent: 'center', alignItems: 'flex-start' }}>
        {booking.tickets?.map((ticket, idx) => (
          <div
            key={idx}
            style={{
              width: 1200, // 3x1 ratio: very wide, short height
              minHeight: 320,
              background: '#fff',
              borderRadius: 32,
              boxShadow: '0 8px 32px #ff980055',
              padding: '40px 60px 32px 60px',
              marginBottom: 0,
              position: 'relative',
              border: '4px solid #ff9800',
              overflow: 'hidden',
              display: 'flex',
              flexDirection: 'row',
              alignItems: 'center',
              justifyContent: 'space-between',
              transition: 'box-shadow 0.2s',
            }}
          >
            <div style={{ position: 'absolute', top: 22, right: 36, color: '#ff9800', fontWeight: 700, fontSize: 26, opacity: 0.13, letterSpacing: 2 }}>
              #{idx + 1}
            </div>
            <div style={{ display: 'flex', flexDirection: 'row', width: '100%', alignItems: 'center', justifyContent: 'space-between' }}>
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ fontSize: 24, fontWeight: 700, marginBottom: 18, color: '#ff9800', letterSpacing: 1 }}>Booking code: <span style={{ color: '#333' }}>{booking.bookingId}</span></div>
                <div style={{ marginBottom: 12, fontSize: 20 }}>
                  <b>Seat:</b> <span style={{ fontSize: 26, color: '#d84315', fontWeight: 700 }}>{ticket.seatName}</span>
                </div>
                <div style={{ marginBottom: 10, fontSize: 19 }}>
                  <b>Room:</b> <span style={{ color: '#ff9800' }}>{ticket.roomName}</span>
                </div>
              </div>
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ marginBottom: 10, fontSize: 19 }}>
                  <b>Showtime:</b> <span style={{ color: '#388e3c' }}>{new Date(ticket.showtime).toLocaleString('en-US')}</span>
                </div>
                <div style={{ marginBottom: 10, fontSize: 17 }}>
                  <b>Booked at:</b> {new Date(booking.createdAt).toLocaleString('en-US')}
                </div>
                <div style={{ marginBottom: 10, fontSize: 17 }}>
                  <b>Status:</b> <span style={{ color: booking.status === 'PAID' ? '#388e3c' : '#d32f2f', fontWeight: 600 }}>{booking.status === 'PAID' ? 'Paid' : 'Unpaid'}</span>
                </div>
              </div>
              <div style={{ flex: 1, minWidth: 0, textAlign: 'center' }}>
                <button
                  onClick={() => {
                    const doc = new jsPDF({ orientation: 'portrait', unit: 'px', format: [400, 400] });
                    // Draw thick orange border
                    doc.setFillColor('#fff');
                    doc.rect(0, 0, 400, 400, 'F');
                    doc.setDrawColor('#ff9800');
                    doc.setLineWidth(12);
                    doc.rect(6, 6, 388, 388, 'D');
                    // Title
                    doc.setFont('helvetica', 'bold');
                    doc.setFontSize(24);
                    doc.setTextColor('#ff9800');
                    doc.text('Movie Ticket', 200, 60, { align: 'center' });
                    // Info
                    doc.setFont('helvetica', 'normal');
                    doc.setFontSize(16);
                    doc.setTextColor('#333');
                    doc.text(`Booking code: ${booking.bookingId}`, 40, 110);
                    doc.text(`Seat: ${ticket.seatName}`, 40, 150);
                    doc.text(`Room: ${ticket.roomName}`, 40, 190);
                    doc.text(`Showtime: ${new Date(ticket.showtime).toLocaleString('en-US')}`, 40, 230);
                    doc.text(`Booked at: ${new Date(booking.createdAt).toLocaleString('en-US')}`, 40, 270);
                    doc.setTextColor(booking.status === 'PAID' ? '#388e3c' : '#d32f2f');
                    doc.text(`Status: ${booking.status === 'PAID' ? 'Paid' : 'Unpaid'}`, 40, 310);
                    doc.save(`ticket_${booking.bookingId}_${ticket.seatName}.pdf`);
                  }}
                  style={{
                    background: '#ff9800', color: '#fff', border: 'none', borderRadius: 8, padding: '10px 24px', fontWeight: 600, fontSize: 18, cursor: 'pointer', marginTop: 12,
                    display: 'flex', alignItems: 'center', gap: 8, boxShadow: '0 4px 24px #ff980055', transition: 'filter 0.2s',
                    filter: 'none'
                  }}
                  onMouseOver={e => (e.currentTarget.style.filter = 'blur(2px)')}
                  onMouseOut={e => (e.currentTarget.style.filter = 'none')}
                >
                  <DownloadArrowIcon />
                  Download ticket
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default PublicTicketPage;
