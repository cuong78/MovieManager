import React, { useEffect, useState } from 'react';
import { Button, DatePicker, message, Table, Card, Statistic, Row, Col } from 'antd';
import dayjs, { Dayjs } from 'dayjs';
import {apiGetDashboardStats } from '../../apis/apiDashboard';
import Papa from "papaparse";
import jsPDF from "jspdf";

const { RangePicker } = DatePicker;

const ReportsModule: React.FC = () => {
  const [range, setRange] = useState<[Dayjs, Dayjs]>([dayjs().subtract(6, 'day'), dayjs()]);
  const [data, setData] = useState<any>(null);
  const [loading, setLoading] = useState(false);
  const [exporting, setExporting] = useState<string | null>(null);

  const getRange = () => ({
    startDate: range[0].format('YYYY-MM-DD'),
    endDate: range[1].format('YYYY-MM-DD'),
  });

  useEffect(() => {
    setLoading(true);
    apiGetDashboardStats(getRange())
      .then(res => setData(res?.data || res))
      .catch(() => message.error('Lấy dữ liệu report tổng hợp thất bại!'))
      .finally(() => setLoading(false));
  }, [range]);

  // const downloadFile = (blob: Blob, filename: string) => {
  //   const url = window.URL.createObjectURL(blob);
  //   const a = document.createElement('a');
  //   a.href = url;
  //   a.download = filename;
  //   a.click();
  //   window.URL.revokeObjectURL(url);
  // };

  return <div>
    <div style={{ marginBottom: 16 }}>
      <RangePicker value={range} onChange={v => v && setRange(v as [Dayjs, Dayjs])} />
    </div>
    <Row gutter={16} style={{ marginBottom: 16 }}>
      <Col span={8}><Card loading={loading}><Statistic title="Tổng số đơn" value={data?.totalOrders || 0} /></Card></Col>
      <Col span={8}><Card loading={loading}><Statistic title="Đơn đã hoàn thành" value={data?.statusDistribution?.fulfilled || 0} /></Card></Col>
      <Col span={8}><Card loading={loading}><Statistic title="Đơn đã huỷ" value={data?.statusDistribution?.cancelled || 0} /></Card></Col>
    </Row>
    <Card title="Phân loại đơn theo Category" style={{ marginBottom: 16 }} loading={loading}>
      {data?.ordersByCategory && Object.keys(data.ordersByCategory).length > 0 ? (
        <Table
          dataSource={Object.entries(data.ordersByCategory).map(([category, count]) => ({ category, count }))}
          columns={[
            { title: 'Category', dataIndex: 'category', key: 'category' },
            { title: 'Số lượng', dataIndex: 'count', key: 'count' },
          ]}
          rowKey="category"
          pagination={false}
        />
      ) : 'Không có dữ liệu'}
    </Card>
    <Card title="Số đơn theo ngày" loading={loading}>
      {data?.ordersPerDay && Object.keys(data.ordersPerDay).length > 0 ? (
        <Table
          dataSource={Object.entries(data.ordersPerDay).map(([date, count]) => ({ date, count }))}
          columns={[
            { title: 'Ngày', dataIndex: 'date', key: 'date' },
            { title: 'Số đơn', dataIndex: 'count', key: 'count' },
          ]}
          rowKey="date"
          pagination={false}
        />
      ) : 'Không có dữ liệu'}
    </Card>
    <div style={{ marginBottom: 16 }}>
      <Button loading={exporting==='sales-csv'} onClick={() => {
        console.log('Export Sales Trends CSV - data.ordersPerDay:', data?.ordersPerDay);
        setExporting('sales-csv');
        if (!data?.ordersPerDay || Object.keys(data.ordersPerDay).length === 0) {
          message.warning('Không có dữ liệu để export!');
          setExporting(null);
          return;
        }
        const csvData = Object.entries(data.ordersPerDay).map(([date, count]) => ({ Ngày: date, 'Số đơn': count }));
        const csv = Papa.unparse(csvData);
        const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute('download', 'sales-trends.csv');
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        setTimeout(() => { window.open(url, '_blank'); URL.revokeObjectURL(url); }, 100);
        setExporting(null);
        message.success('Export Sales Trends CSV thành công!');
      }}>Export Sales Trends (CSV)</Button>
      <Button loading={exporting==='product-csv'} onClick={() => {
        console.log('Export Product Performance CSV - data.ordersByCategory:', data?.ordersByCategory);
        setExporting('product-csv');
        if (!data?.ordersByCategory || Object.keys(data.ordersByCategory).length === 0) {
          message.warning('Không có dữ liệu để export!');
          setExporting(null);
          return;
        }
        const csvData = Object.entries(data.ordersByCategory).map(([category, count]) => ({ Category: category, 'Số lượng': count }));
        const csv = Papa.unparse(csvData);
        const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute('download', 'product-performance.csv');
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        setTimeout(() => { window.open(url, '_blank'); URL.revokeObjectURL(url); }, 100);
        setExporting(null);
        message.success('Export Product Performance CSV thành công!');
      }}>Export Product Performance (CSV)</Button>
      <Button loading={exporting==='product-pdf'} onClick={() => {
        console.log('Export Product Performance PDF - data.ordersByCategory:', data?.ordersByCategory);
        setExporting('product-pdf');
        if (!data?.ordersByCategory || Object.keys(data.ordersByCategory).length === 0) {
          message.warning('Không có dữ liệu để export!');
          setExporting(null);
          return;
        }
        const doc = new jsPDF();
        doc.text('Báo cáo Phân loại đơn theo Category', 10, 10);
        let y = 20;
        doc.text('Category', 10, y);
        doc.text('Số lượng', 80, y);
        y += 10;
        Object.entries(data.ordersByCategory).forEach(([category, count]) => {
          doc.text(String(category), 10, y);
          doc.text(String(count), 80, y);
          y += 10;
          if (y > 270) {
            doc.addPage();
            y = 20;
          }
        });
        doc.save('product-performance.pdf');
        setExporting(null);
        message.success('Export Product Performance PDF thành công!');
      }}>Export Product Performance (PDF)</Button>
    </div>
  </div>;
};
export default ReportsModule; 