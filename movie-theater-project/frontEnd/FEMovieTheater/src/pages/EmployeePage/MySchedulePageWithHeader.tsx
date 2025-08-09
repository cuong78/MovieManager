import React from 'react';
import { useNavigate } from 'react-router-dom';
import EmployeeLayout from '../../layouts/EmployeeLayout/EmployeeLayout';
import MySchedulePage from './MySchedulePage';

const MySchedulePageWithHeader: React.FC = () => {
  const navigate = useNavigate();
  return (
    <EmployeeLayout
      showScanHeader
      showOrderButton
      onOrderClick={() => navigate('/employee')}
      onScanClick={() => navigate('/employee/scan-ticket')}
    >
      <MySchedulePage />
    </EmployeeLayout>
  );
};

export default MySchedulePageWithHeader; 