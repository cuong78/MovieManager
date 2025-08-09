import React, { useState, useRef, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import "./ChatWidget.scss";
import { useAuthContext } from "../../context/AuthContext";
import { useChatContext } from "../../context/ChatContext";
import axiosInstance from "../../utils/modules/axiosInstance";
import { apiConvertSeatNamesToIds, apiCreateAIBooking } from "../../apis/modules/apiBooking";

const ChatWidget: React.FC = () => {
  const navigate = useNavigate();
  const { isAuthenticated } = useAuthContext();
  const {
    messages,
    conversationContext,
    isOpen,
    addMessage,
    clearMessages,
    updateConversationContext,
    setIsOpen
  } = useChatContext();

  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const [isTyping, setIsTyping] = useState(false);
  const [selectedText, setSelectedText] = useState("");
  const [selectionPosition, setSelectionPosition] = useState({ x: 0, y: 0 });
  const [showSelectionToolbar, setShowSelectionToolbar] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const selectionToolbarRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (isOpen && messagesEndRef.current) {
      messagesEndRef.current.scrollIntoView({ behavior: "smooth" });
    }
    
    // Check for any pending payments when chat is opened
    if (isOpen && isAuthenticated) {
      checkPendingPayments();
    }
  }, [messages, isOpen]);

  const checkPendingPayments = async () => {
    try {
      // Check if user has any recent successful payments
      const response = await axiosInstance.get('/api/booking/latest-paid');
      
      if (response.data.statusCode === 200 && response.data.data) {
        const latestBooking = response.data.data;
        const bookingTime = new Date(latestBooking.createdAt);
        const now = new Date();
        const timeDiff = now.getTime() - bookingTime.getTime();
        
        // If payment was completed within last 5 minutes and we haven't congratulated yet
        if (timeDiff < 5 * 60 * 1000) { // 5 minutes
          const hasCongratsMessage = messages.some(msg => 
            msg.sender === 'bot' && 
            msg.text.includes('Thanh toán thành công') &&
            msg.text.includes(latestBooking.bookingId)
          );
          
          if (!hasCongratsMessage) {
            setTimeout(() => {
              addMessage({
                sender: "bot",
                text: `🎉 **Chào mừng bạn trở lại!** 🎉\n\n✅ Tôi thấy bạn đã thanh toán thành công cho Booking ID: **${latestBooking.bookingId}**\n\n🎬 Cảm ơn bạn đã tin tựng và sử dụng dịch vụ AI Booking của chúng tôi!\n\n🎫 Vé đã được xác nhận và gửi đến email của bạn.\n📱 Mã QR đã sẵn sàng để quét tại rạp.\n\n🌟 Chúc bạn xem phim vui vẻ!`
              });
            }, 1000);
          }
        }
      }
    } catch (error) {
      // Silently fail - this is just a nice-to-have feature
      console.log('Could not check pending payments:', error);
    }
  };

  // Handle text selection
  useEffect(() => {
    const handleSelection = () => {
      const selection = window.getSelection();
      if (selection && selection.toString().trim().length > 0) {
        const selectedText = selection.toString().trim();
        const range = selection.getRangeAt(0);
        const rect = range.getBoundingClientRect();
        
        // Check if selection is within chat widget
        const chatWidget = document.querySelector('.chat-widget');
        if (chatWidget && chatWidget.contains(range.commonAncestorContainer)) {
          setSelectedText(selectedText);
          setSelectionPosition({
            x: rect.left + rect.width / 2,
            y: rect.top - 10
          });
          setShowSelectionToolbar(true);
        }
      } else {
        setShowSelectionToolbar(false);
        setSelectedText("");
      }
    };

    const handleClickOutside = (event: MouseEvent) => {
      if (selectionToolbarRef.current && !selectionToolbarRef.current.contains(event.target as Node)) {
        // Small delay to allow for button clicks
        setTimeout(() => {
          if (window.getSelection()?.toString().trim().length === 0) {
            setShowSelectionToolbar(false);
            setSelectedText("");
          }
        }, 100);
      }
    };

    document.addEventListener('mouseup', handleSelection);
    document.addEventListener('keyup', handleSelection);
    document.addEventListener('mousedown', handleClickOutside);

    return () => {
      document.removeEventListener('mouseup', handleSelection);
      document.removeEventListener('keyup', handleSelection);
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, []);

  const copySelectedText = async () => {
    if (selectedText) {
      try {
        await navigator.clipboard.writeText(selectedText);
        addMessage({
          sender: "bot",
          text: `✅ Đã copy: "${selectedText.length > 50 ? selectedText.substring(0, 50) + '...' : selectedText}"`
        });
        setShowSelectionToolbar(false);
        // Clear selection
        window.getSelection()?.removeAllRanges();
      } catch (err) {
        console.error('Failed to copy selected text: ', err);
      }
    }
  };

  const searchSelectedText = () => {
    if (selectedText) {
      setInput(`Tìm kiếm thông tin về: ${selectedText}`);
      setShowSelectionToolbar(false);
      // Clear selection
      window.getSelection()?.removeAllRanges();
    }
  };

  const askAboutSelectedText = () => {
    if (selectedText) {
      setInput(`Giải thích cho tôi về: ${selectedText}`);
      setShowSelectionToolbar(false);
      // Clear selection
      window.getSelection()?.removeAllRanges();
    }
  };

  const extractContextFromResponse = (response: string) => {
    const movieMatches = [...response.matchAll(/\[ID: M(\d+)-ST(\d+)\]/g)];
    if (movieMatches.length > 0) {
      const lastMatch = movieMatches[movieMatches.length - 1];
      return {
        movieId: parseInt(lastMatch[1]),
        showtimeId: parseInt(lastMatch[2])
      };
    }
    return null;
  };

  const detectSeatViewingIntent = (userMessage: string) => {
    const seatViewingKeywords = [
      'xem ghế', 'sơ đồ ghế', 'chỗ ngồi', 'ghế trống', 'vị trí ghế',
      'thông tin ghế', 'seat map', 'seat info', 'xem sơ đồ', 'ghế của phòng'
    ];
    
    return seatViewingKeywords.some(keyword => 
      userMessage.toLowerCase().includes(keyword.toLowerCase())
    );
  };

  const parseActionFromResponse = (response: string) => {
    const bookingMatch = response.match(/\[BOOKING:(\d+):(\d+):([^\]]+)\]/);
    if (bookingMatch) {
      return {
        type: "booking" as const,
        movieId: parseInt(bookingMatch[1]),
        showtimeId: parseInt(bookingMatch[2]),
        movieTitle: bookingMatch[3]
      };
    }
    return null;
  };

  const extractSeatInfoFromMessage = (userMessage: string) => {
    // Extract seat numbers like F10, A1, B5, etc.
    const seatMatches = userMessage.match(/[A-Z]\d+/gi);
    if (seatMatches) {
      return seatMatches.map(seat => seat.toUpperCase());
    }
    
    // Check for "ghế tốt nhất" or similar phrases
    const bestSeatKeywords = ['ghế tốt nhất', 'ghế vip', 'chỗ ngồi tốt', 'ghế đẹp', 'vị trí tốt'];
    const hasBestSeatIntent = bestSeatKeywords.some(keyword => 
      userMessage.toLowerCase().includes(keyword.toLowerCase())
    );
    
    if (hasBestSeatIntent) {
      return ['AUTO_VIP']; // Special flag for auto VIP seat selection
    }
    
    return null;
  };

  const detectBookingIntent = (userMessage: string, botResponse: string) => {
    const bookingKeywords = [
      'đặt vé', 'book vé', 'mua vé', 'booking', 'reserve', 'đặt chỗ',
      'tạo booking', 'đặt ghế', 'tôi muốn đặt', 'help me book', 'book this',
      'book cho tôi', 'đặt cho tôi', 'xác nhận', 'đúng rồi', 'ok', 'được',
      'đồng ý', 'confirm', 'yes'
    ];
    
    const hasBookingIntent = bookingKeywords.some(keyword => 
      userMessage.toLowerCase().includes(keyword.toLowerCase())
    );
    
    if (hasBookingIntent) {
      // First check current bot response
      let movieMatch = botResponse.match(/\[ID: M(\d+)-ST(\d+)\]/);
      
      // If not found in current response, check conversation context
      if (!movieMatch && conversationContext.lastMovieId && conversationContext.lastShowtimeId) {
        return {
          type: "ai-booking" as const,
          movieId: conversationContext.lastMovieId,
          showtimeId: conversationContext.lastShowtimeId,
          movieTitle: conversationContext.lastMovieTitle || "Selected Movie"
        };
      }
      
      // If found in current response
      if (movieMatch) {
        return {
          type: "ai-booking" as const,
          movieId: parseInt(movieMatch[1]),
          showtimeId: parseInt(movieMatch[2]),
          movieTitle: "Selected Movie"
        };
      }
    }
    
    return null;
  };

  const handleAIBooking = async (_movieId: number, showtimeId: number, seatNames: string[]) => {
    try {
      setLoading(true);
      
      // First, convert seat names to actual seat IDs
      const seatMapping = await apiConvertSeatNamesToIds(showtimeId, seatNames);
      if (!seatMapping) {
        throw new Error("Không thể chuyển đổi tên ghế thành ID");
      }
      
      // Extract seat IDs from mapping
      const seatIds = Object.values(seatMapping);
      
      // Create AI booking with real seat IDs
      const bookingData = await apiCreateAIBooking({
        showtimeDetailId: showtimeId,
        seatIds: seatIds
      });

      if (bookingData) {
        // Add AI booking confirmation message
        addMessage({
          sender: "bot",
          text: `✅ Booking đã được tạo thành công!\n\n🎬 **${bookingData.bookingDetails.movieTitle}**\n🏛️ ${bookingData.bookingDetails.cinemaRoom}\n⏰ ${new Date(bookingData.bookingDetails.showtime).toLocaleString('vi-VN')}\n💺 Ghế: ${bookingData.bookingDetails.seats.map((s: any) => s.seatNumber).join(', ')}\n💰 **Tổng tiền: ${bookingData.bookingDetails.totalPrice.toLocaleString('vi-VN')} VND**\n\n⏱️ Vui lòng xác nhận trong ${Math.ceil((new Date(bookingData.bookingDetails.confirmExpiryTime).getTime() - Date.now()) / (1000 * 60))} phút`,
          actionData: {
            type: "booking-confirmation" as const,
            bookingId: bookingData.bookingId,
            bookingDetails: bookingData.bookingDetails
          }
        });
      }
    } catch (error: any) {
      addMessage({
        sender: "bot", 
        text: `❌ Không thể tạo booking: ${error.message || 'Có lỗi xảy ra'}`
      });
    } finally {
      setLoading(false);
    }
  };

  const handleConfirmBooking = async (_bookingId: string) => {
    try {
      setLoading(true);
      const response = await axiosInstance.post('/api/booking/confirm');

      if (response.data.statusCode === 200) {
        addMessage({
          sender: "bot",
          text: "✅ Booking đã được xác nhận! Đang chuyển đến trang thanh toán...",
          actionData: {
            type: "payment" as const,
            bookingId: _bookingId
          }
        });
      }
    } catch (error: any) {
      addMessage({
        sender: "bot",
        text: `❌ Không thể xác nhận booking: ${error.response?.data?.message || 'Có lỗi xảy ra'}`
      });
    } finally {
      setLoading(false);
    }
  };

  const handleVNPayPayment = async (bookingId: string) => {
    try {
      setLoading(true);
      const response = await axiosInstance.post('/api/payment/create-vnpay-url');

      if (response.data.statusCode === 200) {
        // Open VNPay payment URL in new window
        const paymentWindow = window.open(response.data.data.vnpayUrl, '_blank');
        
        addMessage({
          sender: "bot",
          text: "🏦 Đã mở cửa sổ thanh toán VNPay! Vui lòng hoàn tất thanh toán trong cửa sổ mới.\n\n⏳ Tôi sẽ theo dõi và thông báo khi thanh toán hoàn tất..."
        });

        // Start monitoring payment status
        startPaymentMonitoring(bookingId, paymentWindow);
      }
    } catch (error: any) {
      addMessage({
        sender: "bot",
        text: `❌ Không thể tạo thanh toán VNPay: ${error.response?.data?.message || 'Có lỗi xảy ra'}`
      });
    } finally {
      setLoading(false);
    }
  };

  const startPaymentMonitoring = (bookingId: string, paymentWindow: Window | null) => {
    const checkPaymentStatus = async () => {
      try {
        // Check if payment window is closed (user completed payment)
        if (paymentWindow && paymentWindow.closed) {
          // Wait a bit for backend to process the payment
          setTimeout(async () => {
            try {
              // Check booking status to see if payment was successful
              const statusResponse = await axiosInstance.get(`/api/booking/public/${bookingId}`);
              
              if (statusResponse.data.statusCode === 200) {
                const bookingData = statusResponse.data.data;
                
                if (bookingData.status === 'PAID') {
                  // Payment successful!
                  addMessage({
                    sender: "bot",
                    text: `🎉 **Thanh toán thành công!** 🎉\n\n✅ Booking ID: **${bookingId}**\n🎬 Cảm ơn bạn đã sử dụng dịch vụ của chúng tôi!\n\n🎫 Vé của bạn đã được xác nhận và sẽ được gửi qua email.\n📱 Mã QR sẽ được tạo tự động để quét tại rạp.\n\n🚀 Đang chuyển đến trang chi tiết booking...`
                  });
                  
                  // Redirect to booking result page after a short delay
                  setTimeout(() => {
                    navigate('/booking-result-detail');
                    setIsOpen(false); // Close chat widget
                  }, 3000);
                  
                } else if (bookingData.status === 'CANCELLED' || bookingData.status === 'EXPIRED') {
                  addMessage({
                    sender: "bot",
                    text: `❌ Thanh toán không thành công hoặc đã bị hủy.\n\n🔄 Bạn có thể thử booking lại nếu cần!`
                  });
                }
              }
            } catch (error) {
              console.error('Error checking payment status:', error);
              addMessage({
                sender: "bot",
                text: `⚠️ Không thể kiểm tra trạng thái thanh toán. Vui lòng kiểm tra email hoặc trang "Booking của tôi" để xác nhận.`
              });
            }
          }, 2000);
          
          return; // Stop monitoring
        }
        
        // Continue monitoring if window is still open
        setTimeout(checkPaymentStatus, 1000);
        
      } catch (error) {
        console.error('Payment monitoring error:', error);
      }
    };
    
    // Start monitoring after a short delay
    setTimeout(checkPaymentStatus, 2000);
  };

  const handleBookingAction = (actionData: { movieId: number; showtimeId: number; movieTitle: string }) => {
    try {
      navigate(`/booking/select-seat/${actionData.movieId}/${actionData.showtimeId}`);
      setIsOpen(false);
    } catch (error) {
      console.error("Navigation error:", error);
      navigate("/movies");
      setIsOpen(false);
    }
  };

  const sendMessage = async () => {
    if (!input.trim()) return;
    
    addMessage({ 
      sender: "user", 
      text: input
    });
    
    const currentInput = input;
    setInput("");
    setLoading(true);
    setIsTyping(true);
    
    try {
      let res;
      if (isAuthenticated) {
         res = await axiosInstance.post("/api/chat-with-User", { message: currentInput });
      } else {
         res = await axiosInstance.post("/api/chat-with-guest", { message: currentInput });
      }
      
      setTimeout(() => {
        const responseText = res.data;
        
        const contextData = extractContextFromResponse(responseText);
        if (contextData) {
          updateConversationContext({
            lastMovieId: contextData.movieId,
            lastShowtimeId: contextData.showtimeId,
            lastMovieTitle: conversationContext.lastMovieTitle
          });
        }
        
        let actionData: {
          type: "navigate" | "booking" | "show-button" | "ai-booking" | "booking-confirmation" | "payment";
          movieId?: number;
          showtimeId?: number;
          movieTitle?: string;
          bookingId?: string;
          bookingDetails?: any;
        } | null = parseActionFromResponse(responseText);
        
        if (!actionData && detectSeatViewingIntent(currentInput)) {
          if (conversationContext.lastMovieId && conversationContext.lastShowtimeId) {
            actionData = {
              type: "show-button" as const,
              movieId: conversationContext.lastMovieId,
              showtimeId: conversationContext.lastShowtimeId,
              movieTitle: conversationContext.lastMovieTitle || "Phim đã chọn"
            };
          } else if (contextData) {
            actionData = {
              type: "show-button" as const,
              movieId: contextData.movieId,
              showtimeId: contextData.showtimeId,
              movieTitle: "Phim đã chọn"
            };
          }
        }
        
        if (!actionData) {
          actionData = detectBookingIntent(currentInput, responseText);
        }
        
        // Check for direct AI booking with seat information
        if (!actionData && conversationContext.isInBookingMode) {
          const seatInfo = extractSeatInfoFromMessage(currentInput);
          if (seatInfo && seatInfo.length > 0 && conversationContext.lastMovieId && conversationContext.lastShowtimeId) {
            // User specified seats while in booking mode - trigger AI booking directly
            setTimeout(() => {
              addMessage({
                sender: "bot",
                text: `🤖 Đang tạo booking tự động cho ghế ${seatInfo.join(', ')}...`
              });
              
              // Pass seat names directly instead of mock IDs
              handleAIBooking(conversationContext.lastMovieId!, conversationContext.lastShowtimeId!, seatInfo);
              
              // Reset booking mode
              updateConversationContext({
                ...conversationContext,
                isInBookingMode: false
              });
            }, 1500);
          }
        }
        
        const cleanText = responseText.replace(/\[BOOKING:\d+:\d+:[^\]]+\]/g, '');
        
        addMessage({ 
          sender: "bot", 
          text: cleanText,
          actionData: actionData || undefined,
          conversationContext: contextData ? {
            lastMovieId: contextData.movieId,
            lastShowtimeId: contextData.showtimeId,
            lastMovieTitle: conversationContext.lastMovieTitle
          } : undefined
        });
        
        setIsTyping(false);
        
        if (actionData && actionData.type === "booking" && actionData.movieId && actionData.showtimeId && actionData.movieTitle) {
          setTimeout(() => {
            handleBookingAction({
              movieId: actionData.movieId!,
              showtimeId: actionData.showtimeId!,
              movieTitle: actionData.movieTitle!
            });
          }, 1500);
        }
      }, 1000);
      
    } catch (e) {
      setTimeout(() => {
        addMessage({ 
          sender: "bot", 
          text: "Xin lỗi, có lỗi xảy ra. Vui lòng thử lại sau! 😅"
        });
        setIsTyping(false);
      }, 1000);
    } finally {
      setLoading(false);
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === "Enter" && !loading) {
      sendMessage();
    }
  };

  const formatTime = (date: Date) => {
    return date.toLocaleTimeString('vi-VN', { 
      hour: '2-digit', 
      minute: '2-digit' 
    });
  };

  const copyToClipboard = async (text: string) => {
    try {
      const cleanText = text
        .replace(/<[^>]*>/g, '')
        .replace(/&nbsp;/g, ' ')
        .replace(/&lt;/g, '<')
        .replace(/&gt;/g, '>')
        .replace(/&amp;/g, '&')
        .replace(/<br\s*\/?>/gi, '\n');
      
      await navigator.clipboard.writeText(cleanText);
      
      const tempMsg = {
        sender: "bot" as const,
        text: "✅ Đã copy nội dung tin nhắn!"
      };
      
      addMessage(tempMsg);
      
      setTimeout(() => {
        // Remove temp message logic could be implemented here
      }, 2000);
      
    } catch (err) {
      console.error('Failed to copy text: ', err);
    }
  };

  const formatBotMessage = (text: string) => {
    let formattedText = text;
    
    formattedText = formattedText.replace(/\n/g, '<br>');
    formattedText = formattedText.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>');
    formattedText = formattedText.replace(/(phim|movie)/gi, '🎬 $1');
    formattedText = formattedText.replace(/(suất chiếu|lịch chiếu|showtime)/gi, '🕐 $1');
    formattedText = formattedText.replace(/(ghế|chỗ ngồi|seat)/gi, '💺 $1');
    formattedText = formattedText.replace(/(phòng chiếu|rạp|cinema)/gi, '🏛️ $1');
    formattedText = formattedText.replace(/(giá vé|giá|price|ticket)/gi, '💰 $1');
    formattedText = formattedText.replace(/(đặt vé|booking|book)/gi, '🎫 $1');
    formattedText = formattedText.replace(/(thành viên|member|tài khoản)/gi, '👤 $1');
    formattedText = formattedText.replace(/(ưu đãi|khuyến mãi|promotion|discount)/gi, '🎉 $1');
    formattedText = formattedText.replace(/(thanh toán|payment|pay)/gi, '💳 $1');
    formattedText = formattedText.replace(/(popcorn|bỏng ngô|đồ ăn)/gi, '🍿 $1');
    formattedText = formattedText.replace(/(nước uống|drink|beverage)/gi, '🥤 $1');
    formattedText = formattedText.replace(/(THÔNG TIN|HƯỚNG DẪN|LƯU Ý|QUAN TRỌNG|CHÚ Ý|BƯỚC|CÁCH THỨC)/gi, '<strong>$1</strong>');
    formattedText = formattedText.replace(/(MovieTheater|Movie Theater)/gi, '<strong>$1</strong>');
    formattedText = formattedText.replace(/^▪️\s/gm, '▪️ ');
    formattedText = formattedText.replace(/^- /gm, '▪️ ');
    formattedText = formattedText.replace(/^\* /gm, '✨ ');
    formattedText = formattedText.replace(/^(\d+)\.?\s/gm, '<strong style="color: #3b82f6;">$1.</strong> ');
    formattedText = formattedText.replace(/"([^"]+)"/g, '<em style="color: #7c3aed; font-weight: 500;">"$1"</em>');
    formattedText = formattedText.replace(/(\d{1,2}:\d{2})/g, '⏰ <strong style="background: #f3f4f6; color: #374151; padding: 2px 6px; border-radius: 4px; font-family: monospace;">$1</strong>');
    formattedText = formattedText.replace(/(\d{1,3}(?:[.,]\d{3})*)\s*(VND|vnđ|đồng|Đ)/gi, 
      '💰 <strong style="background: linear-gradient(135deg, #10b981, #059669); color: white; padding: 2px 6px; border-radius: 4px; font-size: 0.9rem;">$1 $2</strong>');
    formattedText = formattedText.replace(/(2D|3D|IMAX|4DX)/gi, 
      '<span style="background: #3b82f6; color: white; padding: 2px 6px; border-radius: 12px; font-size: 0.8rem; font-weight: 600;">$1</span>');
    formattedText = formattedText.replace(/(VIP|NORMAL|COUPLE|Ghế VIP|Ghế thường|Ghế đôi)/gi,
      '<span style="background: #f59e0b; color: white; padding: 1px 4px; border-radius: 8px; font-size: 0.85rem; font-weight: 500;">$1</span>');
    formattedText = formattedText.replace(/(<br\s*\/?>){3,}/g, '<br>');
    formattedText = formattedText.replace(/(<br\s*\/?>){2}/g, '<br>');
    formattedText = formattedText.replace(/(THÔNG TIN|HƯỚNG DẪN|LƯU Ý|QUAN TRỌNG|CHÚ Ý)/gi, 
      '<div style="border-left: 3px solid #3b82f6; padding-left: 8px; margin: 6px 0;"><strong style="color: #3b82f6; font-size: 0.85rem; text-transform: uppercase; letter-spacing: 0.3px;">$1</strong></div>');
    
    return formattedText;
  };

  return (
    <>
      <button 
        className="chat-float-btn" 
        onClick={() => setIsOpen(!isOpen)}
        title="Chat hỗ trợ"
      >
        💬
        {!isOpen && (
          <div className="chat-notification">
            <span>Cần hỗ trợ?</span>
          </div>
        )}
      </button>
      
      {isOpen && (
        <div className="chat-widget">
          <div className="chat-header">
            <div className="chat-header-info">
              <div className="chat-avatar-header">🎬</div>
              <div>
                <span className="chat-title">MovieTheater Assistant</span>
                <div className="chat-status">● Trực tuyến</div>
              </div>
            </div>
            <div style={{ display: 'flex', gap: '8px' }}>
              <button 
                className="chat-clear-btn"
                onClick={clearMessages}
                title="Xóa lịch sử chat"
                style={{
                  background: 'transparent',
                  border: 'none',
                  color: '#fff',
                  fontSize: '1.1rem',
                  cursor: 'pointer',
                  padding: '6px',
                  borderRadius: '50%',
                  transition: 'all 0.2s'
                }}
                onMouseOver={e => (e.currentTarget.style.background = 'rgba(255,255,255,0.1)')}
                onMouseOut={e => (e.currentTarget.style.background = 'transparent')}
              >
                🗑️
              </button>
              <button 
                className="chat-close-btn"
                onClick={() => setIsOpen(false)}
                title="Đóng chat"
              >
                ✖
              </button>
            </div>
          </div>
          
          <div className="chat-body">
            {messages.map((msg) => (
              <div key={msg.id} className={`chat-msg-container ${msg.sender}`}>
                <div className={`chat-msg ${msg.sender}`}>
                  {msg.sender === 'bot' && (
                    <div className="chat-avatar">🤖</div>
                  )}
                  <div className="chat-msg-content">
                    {msg.sender === 'bot' ? (
                      <div 
                        className="chat-text bot-message"
                        dangerouslySetInnerHTML={{ __html: formatBotMessage(msg.text) }} 
                      />
                    ) : (
                      <div className="chat-text user-message">{msg.text}</div>
                    )}
                    
                    <div className="text-selection-hint">
                      Bôi đen để copy hoặc hỏi AI
                    </div>
                    
                    <button 
                      className="copy-btn"
                      onClick={() => copyToClipboard(msg.text)}
                      title="Copy toàn bộ tin nhắn"
                    >
                      📋
                    </button>
                    
                    {msg.actionData && msg.actionData.type === "booking" && (
                      <div className="booking-action-notice">
                        🚀 Đang chuyển đến trang chọn ghế cho phim "{msg.actionData.movieTitle}"...
                        <br />
                        <small>Movie ID: {msg.actionData.movieId} | Showtime ID: {msg.actionData.showtimeId}</small>
                      </div>
                    )}
                    
                    {msg.actionData && msg.actionData.type === "show-button" && (
                      <div className="seat-view-button-container">
                        <button 
                          className="seat-view-button"
                          onClick={() => handleBookingAction({
                            movieId: msg.actionData!.movieId!,
                            showtimeId: msg.actionData!.showtimeId!,
                            movieTitle: msg.actionData!.movieTitle!
                          })}
                        >
                          🎬 Xem sơ đồ ghế cho "{msg.actionData.movieTitle}"
                          <br />
                          <small>Movie ID: {msg.actionData.movieId} | Showtime ID: {msg.actionData.showtimeId}</small>
                        </button>
                      </div>
                    )}

                    {msg.actionData && msg.actionData.type === "ai-booking" && (
                      <div className="ai-booking-button-container">
                        <button 
                          className="ai-booking-button"
                          onClick={() => {
                            const userLastMessage = messages[messages.length - 2]?.text || '';
                            const seatInfo = extractSeatInfoFromMessage(userLastMessage);
                            
                            if (seatInfo && seatInfo.length > 0) {
                              // User đã specify ghế, proceed với AI booking
                              addMessage({
                                sender: "bot",
                                text: `🤖 Đang tạo booking tự động cho ghế ${seatInfo.join(', ')}...`
                              });
                              
                              // Pass seat names directly instead of mock IDs
                              handleAIBooking(msg.actionData!.movieId!, msg.actionData!.showtimeId!, seatInfo);
                            } else {
                              // User chưa specify ghế, ask for seat selection
                              addMessage({
                                sender: "bot",
                                text: `🤖 Tuyệt vời! Tôi sẽ giúp bạn tạo booking tự động cho phim "${msg.actionData!.movieTitle}".\n\n💺 Để tạo booking, bạn hãy cho tôi biết:\n• Bạn muốn đặt ghế nào? (Ví dụ: A1, A2, B5)\n• Hoặc chỉ cần nói "đặt ghế tốt nhất" để tôi tự động chọn ghế VIP cho bạn!\n\n✨ Sau khi có thông tin ghế, tôi sẽ tạo booking ngay lập tức với giá tốt nhất!`
                              });
                              
                              // Update context để AI biết đang trong chế độ booking
                              updateConversationContext({
                                ...conversationContext,
                                lastMovieId: msg.actionData!.movieId!,
                                lastShowtimeId: msg.actionData!.showtimeId!,
                                lastMovieTitle: msg.actionData!.movieTitle!,
                                isInBookingMode: true
                              });
                            }
                          }}
                        >
                          🤖 Tạo AI Booking cho "{msg.actionData.movieTitle}"
                          <br />
                          <small>AI sẽ giúp bạn tạo booking tự động</small>
                        </button>
                        
                        <button 
                          className="seat-view-button"
                          onClick={() => handleBookingAction({
                            movieId: msg.actionData!.movieId!,
                            showtimeId: msg.actionData!.showtimeId!,
                            movieTitle: msg.actionData!.movieTitle!
                          })}
                          style={{ marginTop: '8px', background: '#6c757d' }}
                        >
                          📋 Hoặc chọn ghế thủ công
                          <br />
                          <small>Xem sơ đồ ghế và chọn tự do</small>
                        </button>
                      </div>
                    )}

                    {msg.actionData && msg.actionData.type === "booking-confirmation" && (
                      <div className="booking-confirmation-container">
                        <div className="booking-confirmation-details">
                          <h4>📋 Thông tin Booking</h4>
                          <p><strong>🎬 Phim:</strong> {msg.actionData.bookingDetails?.movieTitle}</p>
                          <p><strong>🏛️ Phòng:</strong> {msg.actionData.bookingDetails?.cinemaRoom}</p>
                          <p><strong>⏰ Suất chiếu:</strong> {new Date(msg.actionData.bookingDetails?.showtime).toLocaleString('vi-VN')}</p>
                          <p><strong>💺 Ghế:</strong> {msg.actionData.bookingDetails?.seats?.map((s: any) => s.seatNumber).join(', ')}</p>
                          <p><strong>💰 Tổng tiền:</strong> {msg.actionData.bookingDetails?.totalPrice?.toLocaleString('vi-VN')} VND</p>
                        </div>
                        <div className="booking-action-buttons">
                          <button 
                            className="confirm-booking-button"
                            onClick={() => handleConfirmBooking(msg.actionData!.bookingId!)}
                            disabled={loading}
                          >
                            ✅ Xác nhận Booking
                          </button>
                        </div>
                      </div>
                    )}

                    {msg.actionData && msg.actionData.type === "payment" && (
                      <div className="payment-button-container">
                        <button 
                          className="vnpay-payment-button"
                          onClick={() => handleVNPayPayment(msg.actionData!.bookingId!)}
                          disabled={loading}
                        >
                          🏦 Thanh toán VNPay
                          <br />
                          <small>Booking ID: {msg.actionData.bookingId}</small>
                        </button>
                      </div>
                    )}
                    
                    <div className="chat-time">
                      {formatTime(msg.timestamp)}
                    </div>
                  </div>
                  {msg.sender === 'user' && (
                    <div className="chat-avatar user">👤</div>
                  )}
                </div>
              </div>
            ))}
            
            {isTyping && (
              <div className="chat-msg-container bot">
                <div className="chat-msg bot">
                  <div className="chat-avatar">🤖</div>
                  <div className="chat-msg-content">
                    <div className="typing-indicator">
                      <div className="typing-dots">
                        <span></span>
                        <span></span>
                        <span></span>
                      </div>
                      <span className="typing-text">Đang soạn tin...</span>
                    </div>
                  </div>
                </div>
              </div>
            )}
            
            <div ref={messagesEndRef} />
          </div>
          
          <div className="chat-input-container">
            <div className="chat-input-row">
              <input
                type="text"
                value={input}
                onChange={(e) => setInput(e.target.value)}
                onKeyDown={handleKeyDown}
                placeholder="Nhập tin nhắn của bạn..."
                disabled={loading}
                className="chat-input"
              />
              <button 
                onClick={sendMessage} 
                disabled={loading || !input.trim()}
                className="chat-send-btn"
                title="Gửi tin nhắn"
              >
                {loading ? "⏳" : "📤"}
              </button>
            </div>
            <div className="chat-suggestions">
              <button 
                className="suggestion-btn"
                onClick={() => setInput("Có phim gì hay đang chiếu?")}
                disabled={loading}
              >
                🎬 Phim đang chiếu
              </button>
              <button 
                className="suggestion-btn"
                onClick={() => setInput("Tôi muốn xem sơ đồ ghế phòng chiếu")}
                disabled={loading}
              >
                💺 Xem sơ đồ ghế
              </button>
            </div>
          </div>
        </div>
      )}
      
      {/* Selection Toolbar */}
      {showSelectionToolbar && selectedText && (
        <div 
          ref={selectionToolbarRef}
          className={`selection-toolbar ${showSelectionToolbar ? 'visible' : ''}`}
          style={{
            left: `${selectionPosition.x}px`,
            top: `${selectionPosition.y}px`,
            transform: 'translateX(-50%)'
          }}
        >
          <button onClick={copySelectedText} title="Copy đoạn text đã chọn">
            📋 Copy
          </button>
          <button onClick={searchSelectedText} title="Tìm kiếm thông tin về đoạn text này">
            🔍 Tìm kiếm
          </button>
          <button onClick={askAboutSelectedText} title="Hỏi AI về đoạn text này">
            🤖 Hỏi AI
          </button>
        </div>
      )}
    </>
  );
};

export default ChatWidget;

