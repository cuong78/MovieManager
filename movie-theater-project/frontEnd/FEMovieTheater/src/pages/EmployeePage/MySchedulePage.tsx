import React, { useEffect, useState } from 'react';
import { Typography, Button, Spin, DatePicker, Modal } from 'antd';
import { AiOutlineSchedule } from 'react-icons/ai';
import dayjs, { Dayjs } from 'dayjs';
import isSameOrBefore from 'dayjs/plugin/isSameOrBefore';
dayjs.extend(isSameOrBefore);
import { apiGetMySchedule, apiGetNextWeekAvailableShifts, apiRegisterAvailability } from '../../apis';
import { EmployeeScheduleResponse, NextWeekScheduleResponse } from '../../interfaces';
import { toast } from 'react-toastify';

const { Title } = Typography;
const { RangePicker } = DatePicker;

const SHIFT_NAMES = ['Ca 1', 'Ca 2', 'Ca 3', 'Ca 4'];
const SHIFT_COLORS = ['#1890ff', '#faad14', '#ff7a45', '#ff4d4f'];

function getStartOfWeek(date: Dayjs) {
  // Trả về thứ 2 của tuần
  const day = date.day();
  return date.subtract(day === 0 ? 6 : day - 1, 'day').startOf('day');
}

const LOCAL_STORAGE_KEY = 'employee-schedule-date-range';

const getInitialDateRange = (): [Dayjs, Dayjs] => {
  const saved = localStorage.getItem(LOCAL_STORAGE_KEY);
  if (saved) {
    try {
      const parsed = JSON.parse(saved);
      if (Array.isArray(parsed) && parsed.length === 2 && parsed[0] && parsed[1]) {
        return [dayjs(parsed[0]), dayjs(parsed[1])];
      }
    } catch {}
  }
  const start = getStartOfWeek(dayjs());
  return [start, start.add(6, 'day')];
};

const MySchedulePage: React.FC = () => {
  // RangePicker state
  const [dateRange, setDateRange] = useState<[Dayjs, Dayjs]>(getInitialDateRange());
  const [loading, setLoading] = useState(false);
  const [schedules, setSchedules] = useState<EmployeeScheduleResponse[]>([]);
  const [nextWeekShifts, setNextWeekShifts] = useState<NextWeekScheduleResponse[]>([]);
  const [registerModal, setRegisterModal] = useState<{
    open: boolean;
    workDate: string;
    shiftName: string;
    shiftNumber: number;
  } | null>(null);
  const [registering, setRegistering] = useState(false);

  // Tính toán các ngày trong khoảng đã chọn
  const days: Dayjs[] = [];
  let d = dateRange[0];
  while (d.isSameOrBefore(dateRange[1], 'day')) {
    days.push(d);
    d = d.add(1, 'day');
  }
  const rangeStr = `${dateRange[0].format('DD/MM/YYYY')} - ${dateRange[1].format('DD/MM/YYYY')}`;

  const fetchSchedule = async () => {
    setLoading(true);
    try {
      const data = await apiGetMySchedule(
        dateRange[0].format('YYYY-MM-DD'),
        dateRange[1].format('YYYY-MM-DD')
      );
      if (data) {
        setSchedules(data);
      } else {
        setSchedules([]);
        toast.error('Không lấy được dữ liệu lịch làm việc!');
      }
    } catch (err) {
      setSchedules([]);
      toast.error('Có lỗi khi lấy lịch làm việc!');
    } finally {
      setLoading(false);
    }
  };

  const fetchNextWeekShifts = async () => {
    setLoading(true);
    try {
      const data = await apiGetNextWeekAvailableShifts();
      if (data) {
        setNextWeekShifts(data);
      } else {
        setNextWeekShifts([]);
        toast.error('Không lấy được dữ liệu ca trống tuần sau!');
      }
    } catch (err) {
      setNextWeekShifts([]);
      toast.error('Có lỗi khi lấy ca trống tuần sau!');
    } finally {
      setLoading(false);
    }
  };

  const handleRegisterShift = (workDate: string, shiftName: string, shiftNumber: number) => {
    setRegisterModal({ open: true, workDate, shiftName, shiftNumber });
  };
  const handleConfirmRegister = async () => {
    if (!registerModal) return;
    setRegistering(true);
    try {
      const res = await apiRegisterAvailability({
        workDate: registerModal.workDate,
        availableShiftNumbers: [registerModal.shiftNumber],
      });
      if (res) {
        console.log("acb")
        // Xác định tuần của workDate vừa đăng ký
        const registeredDate = dayjs(registerModal.workDate);
        const registeredWeekStart = getStartOfWeek(registeredDate);
        const registeredWeekEnd = registeredWeekStart.add(6, 'day');
        // Nếu tuần đang xem khác tuần vừa đăng ký, chuyển dateRange sang tuần đó
        if (!registeredWeekStart.isSame(dateRange[0], 'day')) {
          setDateRange([registeredWeekStart, registeredWeekEnd]);
          // fetchSchedule và fetchNextWeekShifts sẽ tự động chạy qua useEffect
        }
      }
      await fetchSchedule();
      await fetchNextWeekShifts();
    } catch (err) {
      toast.error('Có lỗi khi đăng ký ca!');
    } finally {
      setRegistering(false);
      setRegisterModal(null);
    }
  };

  useEffect(() => {
    fetchSchedule();
    // eslint-disable-next-line
  }, [dateRange[0], dateRange[1]]);

  // Luôn fetch ca trống tuần sau khi vào trang
  useEffect(() => {
    fetchNextWeekShifts();
    // eslint-disable-next-line
  }, []);

  useEffect(() => {
    localStorage.setItem(LOCAL_STORAGE_KEY, JSON.stringify([dateRange[0].toISOString(), dateRange[1].toISOString()]));
  }, [dateRange[0], dateRange[1]]);

  // Lấy ca làm việc theo ngày và tên ca
  const getShift = (date: Dayjs, shiftName: string) => {
    return schedules.find(sch => sch.shiftName === shiftName && dayjs(sch.workDate).isSame(date, 'day'));
  };

  // Reset về tuần hiện tại
  const resetToThisWeek = () => {
    const start = getStartOfWeek(dayjs());
    setDateRange([start, start.add(6, 'day')]);
  };

  return (
    <div style={{ padding: 32, maxWidth: 1100, margin: '0 auto' }}>
      <Title level={2} style={{margin:0, display:'flex', alignItems:'center', gap:8}}>
        <AiOutlineSchedule style={{color:'#1890ff', fontSize:32}}/>
        My Schedule
      </Title>
      <div style={{marginTop:24, marginBottom:24, display:'flex', alignItems:'center', gap:16, flexWrap:'wrap'}}>
        <span>Chọn khoảng ngày:</span>
        <Button onClick={() => {
          const start = dateRange[0].subtract(7, 'day');
          setDateRange([start, start.add(6, 'day')]);
        }}>Tuần trước</Button>
        <RangePicker
          value={dateRange}
          onChange={(vals) => {
            if (vals && vals[0] && vals[1]) setDateRange([vals[0], vals[1]]);
          }}
          format="DD/MM/YYYY"
          allowClear={false}
        />
        <Button onClick={() => {
          const start = dateRange[0].add(7, 'day');
          setDateRange([start, start.add(6, 'day')]);
        }}>Tuần sau</Button>
        <Button onClick={resetToThisWeek}>Tuần này</Button>
        <span style={{fontWeight:600, fontSize:18}}>{rangeStr}</span>
      </div>
      <div style={{overflowX:'auto', background:'#fff', borderRadius:12, boxShadow:'0 2px 8px #0001', padding:24}}>
        <table style={{
          width: '100%',
          borderCollapse: 'separate',
          borderSpacing: 0,
          minWidth: days.length * 110,
          border: '2px solid #e0e0e0',
          borderRadius: 12,
          boxShadow: '0 2px 12px #0001',
          overflow: 'hidden',
        }}>
          <thead>
            <tr>
              <th style={{
                padding: 8,
                borderBottom: '2px solid #eee',
                background: '#fafafa',
                textAlign: 'center',
                position: 'sticky',
                left: 0,
                zIndex: 3,
                minWidth: 110,
                maxWidth: 110,
                width: 110,
                borderRight: '2px solid #b3d4fc',
                boxShadow: '2px 0 8px -2px #b3d4fc55',
              }}>Ca / Ngày</th>
              {days.map((d, idx) => (
                <th key={idx} style={{padding:8, borderBottom:'2px solid #eee', background:'#fafafa', textAlign:'center'}}>
                  <div style={{fontWeight:600}}>{d.format('dd')}</div>
                  <div style={{fontSize:13, color:'#888'}}>{d.format('DD/MM')}</div>
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {SHIFT_NAMES.map((shift, rowIdx) => (
              <tr key={shift}>
                <td style={{
                  padding: 8,
                  fontWeight: 600,
                  background: '#fafafa',
                  textAlign: 'center',
                  borderRight: '2px solid #b3d4fc',
                  color: SHIFT_COLORS[rowIdx],
                  position: 'sticky',
                  left: 0,
                  zIndex: 2,
                  minWidth: 110,
                  maxWidth: 110,
                  width: 110,
                  boxShadow: '2px 0 8px -2px #b3d4fc55',
                }}>
                  <span>{shift}</span>
                </td>
                {days.map((d, colIdx) => {
                  const sch = getShift(d, shift);
                  let nextWeekInfo = null;
                  if (nextWeekShifts.length > 0) {
                    const found = nextWeekShifts.find(s => s.shiftName === shift && dayjs(s.workDate).isSame(d, 'day'));
                    if (found && !sch) {
                      nextWeekInfo = found;
                    }
                  }
                  return (
                    <td key={colIdx} style={{padding:8, textAlign:'center', borderBottom:'1px solid #f0f0f0', borderRight:'1px solid #f0f0f0'}}>
                      {sch ? (
                        <div style={{
                          background: SHIFT_COLORS[rowIdx],
                          color: '#fff',
                          borderRadius: 8,
                          padding: '6px 0',
                          fontWeight: 500,
                          boxShadow: '0 1px 4px #0002',
                          fontSize:15
                        }}>
                          {sch.shiftName}<br/>
                          {dayjs(sch.startTime).format('HH:mm')} - {dayjs(sch.endTime).format('HH:mm')}
                        </div>
                      ) : nextWeekInfo ? (
                        <div style={{
                          background: '#e6f7ff',
                          color: '#1890ff',
                          borderRadius: 8,
                          padding: '6px 0',
                          fontWeight: 500,
                          boxShadow: '0 1px 4px #0002',
                          fontSize:15,
                          border: '1px dashed #1890ff',
                          display: 'flex',
                          flexDirection: 'column',
                          alignItems: 'center',
                          gap: 4,
                        }}>
                          {nextWeekInfo.shiftName}<br/>
                          {dayjs(nextWeekInfo.startTime).format('HH:mm')} - {dayjs(nextWeekInfo.endTime).format('HH:mm')}<br/>
                          <span style={{fontSize:13}}>{nextWeekInfo.status}</span>
                          {nextWeekInfo.status === 'Full' ? (
                            <span style={{
                              marginTop: 4,
                              background: '#ff4d4f',
                              color: '#fff',
                              borderRadius: 6,
                              padding: '2px 12px',
                              fontWeight: 600,
                              fontSize: 14,
                              display: 'inline-block',
                            }}>Full</span>
                          ) : (
                            <button
                              style={{
                                marginTop: 4,
                                background: '#1890ff',
                                color: '#fff',
                                border: 'none',
                                borderRadius: 6,
                                padding: '2px 12px',
                                fontWeight: 600,
                                fontSize: 14,
                                cursor: 'pointer',
                                boxShadow: '0 1px 4px #0001',
                                transition: 'background 0.2s',
                              }}
                              onClick={() => handleRegisterShift(nextWeekInfo.workDate, nextWeekInfo.shiftName, rowIdx + 1)}
                            >
                              Đăng ký
                            </button>
                          )}
                        </div>
                      ) : (
                        <span style={{color:'#bbb', fontSize:13}}>Nghỉ</span>
                      )}
                    </td>
                  );
                })}
              </tr>
            ))}
          </tbody>
        </table>
        {loading && <Spin style={{ display: 'block', margin: '40px auto' }} />}
      </div>
      {/* Modal xác nhận đăng ký ca */}
      <Modal
        open={!!registerModal}
        onCancel={() => setRegisterModal(null)}
        onOk={handleConfirmRegister}
        okText="Đăng ký"
        cancelText="Hủy"
        confirmLoading={registering}
        title="Xác nhận đăng ký ca làm"
      >
        {registerModal && (
          <div>
            Bạn chắc chắn muốn đăng ký lịch làm ngày <b>{dayjs(registerModal.workDate).format('DD/MM/YYYY')}</b> cho <b>{registerModal.shiftName}</b>?<br/>
            <span style={{color:'red'}}>Đăng ký rồi sẽ không thể thay đổi.</span>
          </div>
        )}
      </Modal>
    </div>
  );
};

export default MySchedulePage;