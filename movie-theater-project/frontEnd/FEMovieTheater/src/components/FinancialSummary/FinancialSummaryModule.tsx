import React, { useEffect, useState } from 'react';
import { Table, DatePicker, Button, Select, message, Card, Statistic, Row, Col, Tag } from 'antd';
import dayjs, { Dayjs } from 'dayjs';
import {
  apiGetFinancialSummaryMonthly, apiGetFinancialSummaryQuarterly, apiGetFinancialSummaryCustom,
} from '../../apis/apiDashboard';
import Papa from "papaparse";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";

const { RangePicker } = DatePicker;

const FinancialSummaryModule: React.FC = () => {
  const [range, setRange] = useState<[Dayjs, Dayjs]>([dayjs().startOf('month'), dayjs()]);
  const [summaryType, setSummaryType] = useState<'monthly'|'quarterly'|'custom'>('monthly');
  const [data, setData] = useState<any>(null);
  const [loading, setLoading] = useState(false);
  const [exporting, setExporting] = useState<string | null>(null);
  const [month, setMonth] = useState<number>(dayjs().month() + 1);
  const [year, setYear] = useState<number>(dayjs().year());
  const [quarter, setQuarter] = useState<number>(Math.floor(dayjs().month() / 3) + 1);

  const getRequest = () => {
    if (summaryType === 'monthly') {
      return { month, year };
    } else if (summaryType === 'quarterly') {
      return { quarter, year };
    } else {
      return { startDate: range[0].format('YYYY-MM-DD'), endDate: range[1].format('YYYY-MM-DD') };
    }
  };

  // Chuẩn hóa mapping cho mọi loại response
  const normalizeData = (raw: any) => {
    if (!raw) return null;
    const d = raw.data || raw;
    return {
      period: d.period,
      totalRevenue: d.totalRevenue,
      totalExpense: d.totalExpense,
      netProfit: d.netProfit,
      status: d.status,
      breakdown: d.weeklyBreakdown || d.breakdown || null,
      comparison: d.comparison || null
    };
  };

  useEffect(() => {
    setLoading(true);
    let api;
    if (summaryType === 'monthly') api = apiGetFinancialSummaryMonthly;
    else if (summaryType === 'quarterly') api = apiGetFinancialSummaryQuarterly;
    else api = apiGetFinancialSummaryCustom;
    api(getRequest())
      .then(res => setData(normalizeData(res)))
      .catch(() => message.error('Lấy dữ liệu tổng kết tài chính thất bại!'))
      .finally(() => setLoading(false));
  }, [range, summaryType, month, year, quarter]);

  // const downloadFile = (blob: Blob, filename: string) => {
  //   const url = window.URL.createObjectURL(blob);
  //   const a = document.createElement('a');
  //   a.href = url;
  //   a.download = filename;
  //   a.click();
  //   window.URL.revokeObjectURL(url);
  // };

  return <div>
    <div style={{ marginBottom: 16, display: 'flex', alignItems: 'center', gap: 8 }}>
      <Select value={summaryType} onChange={setSummaryType} style={{ width: 140 }}>
        <Select.Option value="monthly">Theo Tháng</Select.Option>
        <Select.Option value="quarterly">Theo Quý</Select.Option>
        <Select.Option value="custom">Tùy chỉnh</Select.Option>
      </Select>
      {summaryType === 'monthly' && <>
        <Select value={month} onChange={setMonth} style={{ width: 100 }}>
          {[...Array(12)].map((_, i) => <Select.Option key={i+1} value={i+1}>{`Tháng ${i+1}`}</Select.Option>)}
        </Select>
        <Select value={year} onChange={setYear} style={{ width: 100 }}>
          {[...Array(5)].map((_, i) => <Select.Option key={year-i} value={year-i}>{year-i}</Select.Option>)}
        </Select>
      </>}
      {summaryType === 'quarterly' && <>
        <Select value={quarter} onChange={setQuarter} style={{ width: 100 }}>
          {[1,2,3,4].map(q => <Select.Option key={q} value={q}>{`Quý ${q}`}</Select.Option>)}
        </Select>
        <Select value={year} onChange={setYear} style={{ width: 100 }}>
          {[...Array(5)].map((_, i) => <Select.Option key={year-i} value={year-i}>{year-i}</Select.Option>)}
        </Select>
      </>}
      {summaryType === 'custom' && <RangePicker value={range} onChange={v => v && setRange(v as [Dayjs, Dayjs])} />}
      <Button loading={exporting==='pdf'} style={{ marginLeft: 8 }} onClick={() => {
        console.log('Export PDF - data.breakdown:', data?.breakdown);
        if (!data?.breakdown || !Array.isArray(data.breakdown) || data.breakdown.length === 0) {
          message.warning('No data to export!');
          setExporting(null);
          return;
        }
        setExporting('pdf');
        const doc = new jsPDF();
        doc.text('Financial Report', 10, 10);
        const isMonthly = summaryType === 'monthly';
        autoTable(doc, {
          startY: 20,
          head: [[
            isMonthly ? 'Week' : 'Month',
            'Revenue',
            'Expense',
            'Net Profit',
          ]],
          body: data.breakdown.map((item: any) => [
            isMonthly ? item.week : item.month,
            item.revenue,
            item.expense,
            item.netProfit,
          ]),
          styles: { font: 'helvetica', fontSize: 10 },
          headStyles: { fillColor: [41, 128, 185], textColor: 255 },
          theme: 'striped',
        });
        doc.save('financial-summary.pdf');
        setExporting(null);
        message.success('Export PDF successfully!');
      }}>Export PDF</Button>
      <Button loading={exporting==='csv'} style={{ marginLeft: 8 }} onClick={() => {
        console.log('Export CSV - data.breakdown:', data?.breakdown);
        if (!data?.breakdown || !Array.isArray(data.breakdown) || data.breakdown.length === 0) {
          message.warning('No data to export!');
          setExporting(null);
          return;
        }
        setExporting('csv');
        const isMonthly = summaryType === 'monthly';
        const csvData = data.breakdown.map((item: any) => ({
          [isMonthly ? 'Week' : 'Month']: isMonthly ? item.week : item.month,
          'Revenue': item.revenue,
          'Expense': item.expense,
          'Net Profit': item.netProfit,
        }));
        const csv = Papa.unparse(csvData);
        const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute('download', 'financial-summary.csv');
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        setTimeout(() => { window.open(url, '_blank'); URL.revokeObjectURL(url); }, 100);
        setExporting(null);
        message.success('Export CSV successfully!');
      }}>Export CSV</Button>
    </div>
    <Row gutter={16} style={{ marginBottom: 16 }}>
      <Col span={6}><Card loading={loading}><Statistic title="Kỳ báo cáo" value={data?.period || ''} /></Card></Col>
      <Col span={6}><Card loading={loading}><Statistic title="Tổng doanh thu" value={data?.totalRevenue?.toLocaleString?.() + ' VNĐ' || ''} /></Card></Col>
      <Col span={6}><Card loading={loading}><Statistic title="Tổng chi phí" value={data?.totalExpense?.toLocaleString?.() + ' VNĐ' || ''} /></Card></Col>
      <Col span={6}><Card loading={loading}>
        <Statistic
          title="Lợi nhuận ròng"
          value={data?.netProfit?.toLocaleString?.() + ' VNĐ' || ''}
          valueStyle={data?.status === 'profit' ? { color: 'green' } : { color: 'red' }}
          prefix={data?.status === 'profit' ? <Tag color="green">Lãi</Tag> : <Tag color="red">Lỗ</Tag>}
        />
      </Card></Col>
    </Row>
    {data?.breakdown && Array.isArray(data.breakdown) && data.breakdown.length > 0 && (
      <Card title={summaryType === 'monthly' ? 'Chi tiết theo tuần' : 'Chi tiết theo tháng'} style={{ marginBottom: 16 }} loading={loading}>
        <Table
          dataSource={data.breakdown}
          columns={summaryType === 'monthly' ? [
            { title: 'Tuần', dataIndex: 'week', key: 'week' },
            { title: 'Doanh thu', dataIndex: 'revenue', key: 'revenue', render: (v: any) => v?.toLocaleString?.() + ' VNĐ' },
            { title: 'Chi phí', dataIndex: 'expense', key: 'expense', render: (v: any) => v?.toLocaleString?.() + ' VNĐ' },
            { title: 'Lợi nhuận', dataIndex: 'netProfit', key: 'netProfit', render: (v: any) => v?.toLocaleString?.() + ' VNĐ' },
          ] : [
            { title: 'Tháng', dataIndex: 'month', key: 'month' },
            { title: 'Doanh thu', dataIndex: 'revenue', key: 'revenue', render: (v: any) => v?.toLocaleString?.() + ' VNĐ' },
            { title: 'Chi phí', dataIndex: 'expense', key: 'expense', render: (v: any) => v?.toLocaleString?.() + ' VNĐ' },
            { title: 'Lợi nhuận', dataIndex: 'netProfit', key: 'netProfit', render: (v: any) => v?.toLocaleString?.() + ' VNĐ' },
          ]}
          rowKey={summaryType === 'monthly' ? 'week' : 'month'}
          pagination={false}
        />
      </Card>
    )}
    {data?.comparison && (
      <Card title="So sánh với kỳ trước" style={{ marginBottom: 16 }} loading={loading}>
        {summaryType === 'monthly' && data.comparison.previousMonth && (
          <div>
            Tháng trước ({data.comparison.previousMonth.month}/{data.comparison.previousMonth.year}):
            <b> {data.comparison.previousMonth.netProfit?.toLocaleString?.()} VNĐ</b>
            <Tag color={data.comparison.previousMonth.profitChange?.startsWith('+') ? 'green' : 'red'} style={{ marginLeft: 8 }}>
              {data.comparison.previousMonth.profitChange}
            </Tag>
          </div>
        )}
        {summaryType === 'quarterly' && data.comparison.previousQuarter && (
          <div>
            Quý trước (Q{data.comparison.previousQuarter.quarter}/{data.comparison.previousQuarter.year}):
            <b> {data.comparison.previousQuarter.netProfit?.toLocaleString?.()} VNĐ</b>
            <Tag color={data.comparison.previousQuarter.profitChange?.startsWith('+') ? 'green' : 'red'} style={{ marginLeft: 8 }}>
              {data.comparison.previousQuarter.profitChange}
            </Tag>
          </div>
        )}
      </Card>
    )}
  </div>;
};
export default FinancialSummaryModule; 