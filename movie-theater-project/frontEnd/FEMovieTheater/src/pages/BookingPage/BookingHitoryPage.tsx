import React from 'react';
import {BookingHistory} from '../../components/Booking/BookingHistory.tsx';
import UserLayout from "../../layouts/UserLayout/UserLayout.tsx";

const BookingHistoryPage: React.FC = () => <UserLayout children={<BookingHistory />} />;

export default BookingHistoryPage;
