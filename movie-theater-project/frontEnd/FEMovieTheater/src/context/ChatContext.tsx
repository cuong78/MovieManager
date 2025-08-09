import React, { createContext, useContext, useState, useEffect, ReactNode } from 'react';

interface Message {
  id: string;
  sender: "user" | "bot";
  text: string;
  timestamp: Date;
  actionData?: {
    type: "navigate" | "booking" | "show-button" | "ai-booking" | "booking-confirmation" | "payment";
    movieId?: number;
    showtimeId?: number;
    movieTitle?: string;
    bookingId?: string;
    bookingDetails?: any;
  };
  conversationContext?: {
    lastMovieId?: number;
    lastShowtimeId?: number;
    lastMovieTitle?: string;
  };
}

interface ConversationContext {
  lastMovieId?: number;
  lastShowtimeId?: number;
  lastMovieTitle?: string;
  isInBookingMode?: boolean;
}

interface ChatContextType {
  messages: Message[];
  conversationContext: ConversationContext;
  isOpen: boolean;
  addMessage: (message: Omit<Message, 'id' | 'timestamp'>) => void;
  clearMessages: () => void;
  updateConversationContext: (context: Partial<ConversationContext>) => void;
  setIsOpen: (open: boolean) => void;
}

const ChatContext = createContext<ChatContextType | undefined>(undefined);

const STORAGE_KEYS = {
  messages: 'movietheater_chat_messages',
  context: 'movietheater_chat_context',
  isOpen: 'movietheater_chat_is_open'
};

const DEFAULT_MESSAGE: Message = {
  id: 'welcome',
  sender: "bot",
  text: "Xin chào! 👋 Tôi là trợ lý ảo của **MovieTheater**.\n\nTôi có thể giúp bạn:\n▪️ Tìm phim hay đang chiếu 🎬\n▪️ Xem lịch chiếu và đặt vé 🎫\n▪️ Tư vấn loại ghế và phòng chiếu 💺\n▪️ Hướng dẫn thanh toán 💳\n\nBạn cần hỗ trợ gì hôm nay? ✨",
  timestamp: new Date()
};

export const ChatProvider: React.FC<{ children: ReactNode }> = ({ children }) => {
  const [messages, setMessages] = useState<Message[]>([DEFAULT_MESSAGE]);
  const [conversationContext, setConversationContext] = useState<ConversationContext>({});
  const [isOpen, setIsOpen] = useState(false);

  // Load từ localStorage khi component mount
  useEffect(() => {
    try {
      const savedMessages = localStorage.getItem(STORAGE_KEYS.messages);
      const savedContext = localStorage.getItem(STORAGE_KEYS.context);
      const savedIsOpen = localStorage.getItem(STORAGE_KEYS.isOpen);

      if (savedMessages) {
        const parsed = JSON.parse(savedMessages);
        // Chuyển timestamp string thành Date object
        const messagesWithDates = parsed.map((msg: any) => ({
          ...msg,
          timestamp: new Date(msg.timestamp)
        }));
        setMessages(messagesWithDates.length > 0 ? messagesWithDates : [DEFAULT_MESSAGE]);
      }

      if (savedContext) {
        setConversationContext(JSON.parse(savedContext));
      }

      if (savedIsOpen) {
        setIsOpen(JSON.parse(savedIsOpen));
      }
    } catch (error) {
      console.error('Error loading chat data from localStorage:', error);
      setMessages([DEFAULT_MESSAGE]);
    }
  }, []);

  // Save to localStorage khi data thay đổi
  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.messages, JSON.stringify(messages));
    } catch (error) {
      console.error('Error saving messages to localStorage:', error);
    }
  }, [messages]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.context, JSON.stringify(conversationContext));
    } catch (error) {
      console.error('Error saving context to localStorage:', error);
    }
  }, [conversationContext]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.isOpen, JSON.stringify(isOpen));
    } catch (error) {
      console.error('Error saving isOpen to localStorage:', error);
    }
  }, [isOpen]);

  const addMessage = (messageData: Omit<Message, 'id' | 'timestamp'>) => {
    const newMessage: Message = {
      ...messageData,
      id: Date.now().toString() + Math.random().toString(36).substr(2, 9),
      timestamp: new Date()
    };
    
    setMessages(prev => [...prev, newMessage]);
  };

  const clearMessages = () => {
    setMessages([DEFAULT_MESSAGE]);
    setConversationContext({});
    try {
      localStorage.removeItem(STORAGE_KEYS.messages);
      localStorage.removeItem(STORAGE_KEYS.context);
    } catch (error) {
      console.error('Error clearing chat data:', error);
    }
  };

  const updateConversationContext = (newContext: Partial<ConversationContext>) => {
    setConversationContext(prev => ({ ...prev, ...newContext }));
  };

  const contextValue: ChatContextType = {
    messages,
    conversationContext,
    isOpen,
    addMessage,
    clearMessages,
    updateConversationContext,
    setIsOpen
  };

  return (
    <ChatContext.Provider value={contextValue}>
      {children}
    </ChatContext.Provider>
  );
};

export const useChatContext = (): ChatContextType => {
  const context = useContext(ChatContext);
  if (context === undefined) {
    throw new Error('useChatContext must be used within a ChatProvider');
  }
  return context;
};
