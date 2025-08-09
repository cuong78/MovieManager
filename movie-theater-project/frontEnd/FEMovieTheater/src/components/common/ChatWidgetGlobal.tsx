import React from 'react';
import ChatWidget from './ChatWidget';
import { useAuthContext } from '../../context/AuthContext';

const ChatWidgetGlobal: React.FC = () => {
  const { isAuthenticated, user } = useAuthContext();
  
  // Only show chat widget for authenticated members
  if (!isAuthenticated || !user?.roles?.includes('ROLE_MEMBER')) {
    return null;
  }

  return <ChatWidget />;
};

export default ChatWidgetGlobal;
