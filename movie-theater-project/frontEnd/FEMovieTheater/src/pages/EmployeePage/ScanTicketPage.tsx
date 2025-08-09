import React, { useRef, useState } from "react";
import EmployeeLayout from "../../layouts/EmployeeLayout/EmployeeLayout";
import { useNavigate } from "react-router-dom";
import { BrowserQRCodeReader } from "@zxing/browser";
import { apiScanBooking } from "../../apis";
import { message } from "antd";

// Camera SVG icon
const CameraSVG = () => (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
      <rect x="3" y="7" width="18" height="12" rx="2" stroke="#1890ff" strokeWidth="2"/>
      <circle cx="12" cy="13" r="3" stroke="#1890ff" strokeWidth="2"/>
      <rect x="8" y="3" width="8" height="4" rx="1" stroke="#1890ff" strokeWidth="2"/>
    </svg>
);

const ScanTicketPage: React.FC = () => {
  const navigate = useNavigate();
  const videoRef = useRef<HTMLVideoElement>(null);
  const [cameraOn, setCameraOn] = useState(false);
  const [stream, setStream] = useState<MediaStream | null>(null);
  const [scanning, setScanning] = useState(false);
  const [scanResult, setScanResult] = useState<string | null>(null);
  const [confirmResult, setConfirmResult] = useState<any>(null);
  const [confirmMessage, setConfirmMessage] = useState<string | null>(null);

  const handleOpenCamera = async () => {
    // Reset dữ liệu cũ khi mở lại camera
    setScanResult(null);
    setConfirmResult(null);
    setConfirmMessage(null);
    if (!cameraOn) {
      try {
        const mediaStream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: "environment" } });
        setStream(mediaStream);
        setCameraOn(true);
        if (videoRef.current) {
          videoRef.current.srcObject = mediaStream;
          videoRef.current.play();
        }
      } catch (err) {
        alert("Không thể truy cập camera. Hãy kiểm tra quyền truy cập!");
      }
    }
  };

  // Attach stream to video when cameraOn changes
  React.useEffect(() => {
    if (cameraOn && stream && videoRef.current) {
      videoRef.current.srcObject = stream;
      videoRef.current.play();
    }
  }, [cameraOn, stream]);

  // Cleanup stream on unmount
  React.useEffect(() => {
    return () => {
      if (stream) {
        stream.getTracks().forEach(track => track.stop());
      }
    };
  }, [stream]);

  // Hàm quét QR code
  React.useEffect(() => {
    let codeReader: BrowserQRCodeReader | null = null;
    let stop = false;
    if (cameraOn && videoRef.current && !scanning) {
      codeReader = new BrowserQRCodeReader();
      setScanning(true);
      codeReader.decodeFromVideoDevice(undefined, videoRef.current, (result, err) => {
        if (result && !stop) {
          stop = true;
          setScanResult(result.getText());
          setScanning(false);
          // Không gọi API xác nhận vé ở đây nữa
          setCameraOn(false);
          if (stream) {
            stream.getTracks().forEach(track => track.stop());
          }
        }else {
            if (err && !stop) {
                console.error("Error decoding QR code:", err);
            }
        }
      });
    }
    return () => {
      stop = true;
      // Không cần cleanup đặc biệt, decodeFromVideoDevice sẽ tự quản lý stream
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [cameraOn, videoRef, stream]);

  // Hàm xác nhận vé khi ấn nút
  const handleConfirmBooking = async () => {
    if (!scanResult) return;

    let bookingId = scanResult;

    try {
      const url = new URL(scanResult);
      // Lấy phần hash, ví dụ: "#/ticket/uuid"
      const hash = url.hash; // "#/ticket/c935036e-38b6-49b3-8b4c-630143c67c7f"
      const hashPaths = hash.split('/');
      bookingId = hashPaths[hashPaths.length - 1] || bookingId;
    } catch (e) {
      // Nếu không phải URL, giữ nguyên bookingId
    }

    const res = await apiScanBooking(bookingId);
    if (res?.statusCode === 200) {
      message.success('Xác nhận vé thành công!');
      // Sau khi xác nhận vé, gọi lại API public để lấy trạng thái mới nhất
      fetch(`/api/booking/public/${bookingId}`)
        .then(r => r.json())
        .then(data => {
          if (data && data.data) {
            setConfirmResult({ ...data.data, ...res.data });
          } else {
            setConfirmResult(res.data);
          }
        })
        .catch(() => setConfirmResult(res.data));
      setConfirmMessage(res.message || null);
    } else {
      message.error(res?.message || 'Xác nhận vé thất bại!');
      setConfirmResult(null);
      setConfirmMessage(res?.message || null);
    }
  };

  // Helper: build tickets array if only seats/info are present
  const getTickets = () => {
    if (confirmResult?.tickets && Array.isArray(confirmResult.tickets) && confirmResult.tickets.length > 0) {
      return confirmResult.tickets;
    }
    // Nếu không có tickets, nhưng có seats (mảng string) và các trường khác
    if (confirmResult?.seats && Array.isArray(confirmResult.seats)) {
      return confirmResult.seats.map((seat: string) => ({
        movieTitle: confirmResult.movie || '',
        showtime: confirmResult.showtime || '',
        room: confirmResult.room || '',
        seatNumber: seat,
        customerName: confirmResult.customerName || '',
      }));
    }
    return [];
  };

  // Hàm in vé
  const handlePrintTickets = () => {
    if (!confirmResult) return;
    const tickets = getTickets();
    const printWindow = window.open('', '', 'width=800,height=600');
    if (!printWindow) return;
    printWindow.document.write('<html><head><title>In vé</title>');
    printWindow.document.write('<style>body{font-family:sans-serif;padding:24px;} .ticket{border:1px solid #1890ff;border-radius:12px;padding:24px;margin-bottom:32px;box-shadow:0 2px 8px rgba(0,0,0,0.06);} .qr{font-size:14px;color:#1890ff;margin-bottom:8px;} .title{font-size:20px;font-weight:700;margin-bottom:12px;} .info{margin-bottom:6px;} .label{font-weight:600;} </style>');
    printWindow.document.write('</head><body>');
    printWindow.document.write(`<div class="qr">Booking ID: ${confirmResult.bookingId}</div>`);
    tickets.forEach((ticket: any, idx: number) => {
      printWindow.document.write('<div class="ticket">');
      printWindow.document.write(`<div class="title">Vé xem phim</div>`);
      printWindow.document.write(`<div class="info"><span class="label">Phim:</span> ${ticket.movieTitle}</div>`);
      printWindow.document.write(`<div class="info"><span class="label">Suất chiếu:</span> ${ticket.showtime}</div>`);
      printWindow.document.write(`<div class="info"><span class="label">Phòng:</span> ${ticket.room}</div>`);
      printWindow.document.write(`<div class="info"><span class="label">Ghế:</span> ${ticket.seatNumber}</div>`);
      if (ticket.customerName) printWindow.document.write(`<div class="info"><span class="label">Khách:</span> ${ticket.customerName}</div>`);
      printWindow.document.write('</div>');
      if (idx < tickets.length - 1) {
        printWindow.document.write('<div style="page-break-after:always;"></div>');
      }
    });
    printWindow.document.write('</body></html>');
    printWindow.document.close();
    printWindow.focus();
    setTimeout(() => {
      printWindow.print();
      printWindow.close();
    }, 300);
  };

  return (
      <EmployeeLayout
          showScanHeader
          showOrderButton
          scanActive={true}
          onOrderClick={() => navigate('/employee')}
          onScanClick={() => navigate('/employee/scan-ticket')}
      >
        <div style={{ display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "flex-start", minHeight: "60vh", marginTop: 60 }}>
          {/* Scan area */}
          <div style={{
            width: 500,
            height: 400,
            background: "#111",
            borderRadius: 18,
            boxShadow: "0 4px 24px rgba(0,0,0,0.12)",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            overflow: "hidden",
            marginBottom: 32,
            position: "relative"
          }}>
            <video
                ref={videoRef}
                style={{ width: "100%", height: "100%", objectFit: "cover", display: cameraOn ? "block" : "none" }}
                autoPlay
                playsInline
                muted
            />
            {/* Overlay scan box */}
            <div
                style={{
                  position: "absolute",
                  top: "50%",
                  left: "50%",
                  width: 240,
                  height: 240,
                  transform: "translate(-50%, -50%)",
                  border: "3px solid #fff",
                  borderRadius: 18,
                  boxShadow: "0 0 16px 2px rgba(0,0,0,0.10)",
                  pointerEvents: "none"
                }}
            />
          </div>
          {/* Open camera button */}
          <button
              onClick={handleOpenCamera}
              style={{
                display: "flex",
                alignItems: "center",
                gap: 8,
                background: cameraOn ? "#eee" : "#1890ff",
                color: cameraOn ? "#1890ff" : "#fff",
                border: cameraOn ? "2px solid #1890ff" : "none",
                borderRadius: 8,
                fontWeight: 600,
                fontSize: 17,
                padding: "10px 28px 10px 18px",
                cursor: cameraOn ? "default" : "pointer",
                boxShadow: cameraOn ? "none" : "0 2px 8px rgba(0,0,0,0.08)",
                transition: "background 0.2s, color 0.2s",
                margin: "0 auto"
              }}
              disabled={cameraOn}
          >
            <CameraSVG />
            <span style={{marginLeft: 2}}>Mở camera</span>
          </button>
          {/* Hiển thị kết quả quét nếu có */}
          {scanResult && (
              <div style={{marginTop: 24, color: '#1890ff', fontWeight: 500, fontSize: 18, textAlign: 'center'}}>
                Mã QR: {scanResult}
                <br />
                {/* Thêm link có thể click */}
                {/* Đã bỏ nút Xem vé này theo yêu cầu */}
                {/* Ẩn nút xác nhận sau khi đã xác nhận (thành công hoặc thất bại) */}
                {!confirmResult && (
                    <button
                        onClick={handleConfirmBooking}
                        style={{
                          marginTop: 16,
                          background: '#1890ff',
                          color: '#fff',
                          border: 'none',
                          borderRadius: 8,
                          fontWeight: 600,
                          fontSize: 16,
                          padding: '10px 32px',
                          cursor: 'pointer',
                          boxShadow: '0 2px 8px rgba(0,0,0,0.08)',
                          transition: 'background 0.2s, color 0.2s',
                        }}
                    >
                      Xác nhận vé
                    </button>
                )}
                {/* Hiển thị kết quả xác nhận vé nếu có */}
                {confirmResult && (
                    <div style={{
                      marginTop: 24,
                      background: '#f6faff',
                      color: '#222',
                      borderRadius: 12,
                      padding: 20,
                      boxShadow: '0 2px 8px rgba(0,0,0,0.04)',
                      display: 'inline-block',
                      textAlign: 'left',
                      fontSize: 16
                    }}>
                      {confirmMessage && (
                          <div style={{ color: '#1890ff', fontWeight: 600, marginBottom: 10 }}>{confirmMessage}</div>
                      )}
                      {/* Nút in vé */}
                      <button
                          onClick={handlePrintTickets}
                          style={{
                            marginBottom: 18,
                            background: '#1890ff',
                            color: '#fff',
                            border: 'none',
                            borderRadius: 8,
                            fontWeight: 600,
                            fontSize: 16,
                            padding: '8px 28px',
                            cursor: 'pointer',
                            boxShadow: '0 2px 8px rgba(0,0,0,0.08)',
                            transition: 'background 0.2s, color 0.2s',
                            display: 'block'
                          }}
                      >
                        In vé
                      </button>
                      <div><b>Trạng thái:</b> {confirmResult.status}</div>
                      <div><b>Booking ID:</b> {confirmResult.bookingId}</div>
                      <div><b>Số vé in:</b> {getTickets().length}</div>
                      {getTickets().length > 0 && (
                        <div style={{marginTop: 10}}>
                          <b>Thông tin vé:</b>
                          <ul style={{margin: 0, paddingLeft: 20}}>
                            {getTickets().map((ticket: any, idx: number) => (
                              <li key={idx}>
                                <div><b>Phim:</b> {ticket.movieTitle}</div>
                                <div><b>Suất chiếu:</b> {ticket.showtime}</div>
                                <div><b>Phòng:</b> {ticket.room}</div>
                                <div><b>Ghế:</b> {ticket.seatNumber}</div>
                                {ticket.customerName && <div><b>Khách:</b> {ticket.customerName}</div>}
                              </li>
                            ))}
                          </ul>
                        </div>
                      )}
                    </div>
                )}
              </div>
          )}
        </div>
      </EmployeeLayout>
  );
};

export default ScanTicketPage;
