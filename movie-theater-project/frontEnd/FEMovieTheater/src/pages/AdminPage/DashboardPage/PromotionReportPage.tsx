import React, { useState, useEffect } from 'react';
import { Card, DatePicker, Button,  message } from 'antd';
import dayjs, { Dayjs } from 'dayjs';
import { BarChart, Bar, XAxis, YAxis, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import AdminLayout from '../../../layouts/AdminLayout/AdminLayout';
import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';
import Papa from 'papaparse';
import axiosInstance from "../../../utils/modules/axiosInstance.ts";

const { RangePicker } = DatePicker;

const PromotionReportPage: React.FC = () => {
  const [range, setRange] = useState<[Dayjs, Dayjs]>([dayjs().startOf('month'), dayjs()]);
  const [data, setData] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);

  const fetchData = async () => {
    setLoading(true);
    try {
      const params = {
        startDate: range[0].format('YYYY-MM-DD'),
        endDate: range[1].format('YYYY-MM-DD'),
      };
      const res = await axiosInstance.get('/api/admin/report/promotion-usage', { params });
      setData(res.data?.data || []);
    } catch (e) {
      message.error('Lấy dữ liệu promotion report thất bại!');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
    // eslint-disable-next-line
  }, [range]);

  // Export helpers
  const exportTableCSV = (data: any[], headers: string[], filename: string) => {
    if (!Array.isArray(data) || data.length === 0) return;
    const csv = Papa.unparse({ fields: headers, data: data.map(row => headers.map(h => row[h])) });
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
  };
  const exportTablePDF = (data: any[], headers: string[], filename: string, title: string) => {
    if (!Array.isArray(data) || data.length === 0) return;
    const doc = new jsPDF();
    doc.text(title, 10, 10);
    autoTable(doc, {
      startY: 20,
      head: [headers],
      body: data.map(row => headers.map(h => row[h])),
      styles: { font: 'helvetica', fontSize: 10 },
      headStyles: { fillColor: [41, 128, 185], textColor: 255 },
      theme: 'striped',
    });
    doc.save(filename);
  };

  return (
    <AdminLayout>
      <div>
        <div style={{ marginBottom: 16 }}>
          <RangePicker value={range} onChange={v => v && setRange(v as [Dayjs, Dayjs])} />
          <Button style={{ marginLeft: 8 }} onClick={fetchData} loading={loading}>Lấy dữ liệu</Button>
        </div>
        <Card title="Biểu đồ số lần sử dụng khuyến mãi" style={{ marginBottom: 24 }} loading={loading} extra={
          <div style={{ display: 'flex', gap: 8, justifyContent: 'flex-end' }}>
            <Button type="primary" size="small" disabled={data.length === 0} onClick={() => exportTablePDF(
              data.map((d: any) => ({ 'Promotion Name': d.promotionName, 'Times Used': d.timesUsed })),
              ['Promotion Name', 'Times Used'],
              'promotion_usage.pdf',
              'Promotion Usage Report'
            )}>Export PDF</Button>
            <Button type="default" size="small" disabled={data.length === 0} onClick={() => exportTableCSV(
              data.map((d: any) => ({ 'Promotion Name': d.promotionName, 'Times Used': d.timesUsed })),
              ['Promotion Name', 'Times Used'],
              'promotion_usage.csv'
            )}>Export CSV</Button>
          </div>
        }>
          <ResponsiveContainer width="100%" height={350}>
            <BarChart data={data} margin={{ top: 20, right: 30, left: 0, bottom: 5 }}>
              <XAxis dataKey="promotionName" />
              <YAxis />
              <Tooltip />
              <Legend />
              <Bar dataKey="timesUsed" fill="#8884d8" name="Số lần sử dụng" />
            </BarChart>
          </ResponsiveContainer>
        </Card>
        <Card title="Biểu đồ doanh thu khuyến mãi" loading={loading} extra={
          <div style={{ display: 'flex', gap: 8, justifyContent: 'flex-end' }}>
            <Button type="primary" size="small" disabled={data.length === 0} onClick={() => exportTablePDF(
              data.map((d: any) => ({
                'Promotion Name': d.promotionName,
                'Total Discounted': d.totalDiscounted,
                'Total Revenue': d.totalRevenue,
              })),
              ['Promotion Name', 'Total Discounted', 'Total Revenue'],
              'promotion_revenue.pdf',
              'Promotion Revenue Report'
            )}>Export PDF</Button>
            <Button type="default" size="small" disabled={data.length === 0} onClick={() => exportTableCSV(
              data.map((d: any) => ({
                'Promotion Name': d.promotionName,
                'Total Discounted': d.totalDiscounted,
                'Total Revenue': d.totalRevenue,
              })),
              ['Promotion Name', 'Total Discounted', 'Total Revenue'],
              'promotion_revenue.csv'
            )}>Export CSV</Button>
          </div>
        }>
          <ResponsiveContainer width="100%" height={350}>
            <BarChart data={data} margin={{ top: 20, right: 30, left: 0, bottom: 5 }}>
              <XAxis dataKey="promotionName" />
              <YAxis />
              <Tooltip />
              <Legend />
              <Bar dataKey="totalDiscounted" fill="#82ca9d" name="Tổng giảm giá" />
              <Bar dataKey="totalRevenue" fill="#ffc658" name="Tổng doanh thu" />
            </BarChart>
          </ResponsiveContainer>
        </Card>
      </div>
    </AdminLayout>
  );
};

export default PromotionReportPage; 