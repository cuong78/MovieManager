import React, { useEffect, useState } from 'react';
import { Table, DatePicker, Button, message, Card, Statistic, Row, Col } from 'antd';
import dayjs, { Dayjs } from 'dayjs';
import { apiGetExpenseReports} from '../../apis/apiDashboard';
import Papa from "papaparse";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";

const { RangePicker } = DatePicker;

const ExpenseModule: React.FC = () => {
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
    apiGetExpenseReports(getRange())
      .then(res => {
        // Chuẩn hóa lấy đúng data
        setData(res?.data || res);
      })
      .catch(() => message.error('Lấy dữ liệu chi phí thất bại!'))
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
      <Button loading={exporting==='pdf'} style={{ marginLeft: 8 }} onClick={() => {
        console.log('Export PDF - data.expenses:', data?.expenses);
        if (!data?.expenses || !Array.isArray(data.expenses) || data.expenses.length === 0) {
          message.warning('No data to export!');
          setExporting(null);
          return;
        }
        setExporting('pdf');
        const doc = new jsPDF();
        doc.text('Expense Report', 10, 10);
        autoTable(doc, {
          startY: 20,
          head: [[
            'Category',
            'Date',
            'Description',
            'Amount',
            'Balance after',
          ]],
          body: data.expenses.map((item: any) => [
            item.category,
            item.date,
            item.description,
            item.amount,
            item.runningBalance,
          ]),
          styles: { font: 'helvetica', fontSize: 10 },
          headStyles: { fillColor: [41, 128, 185], textColor: 255 },
          theme: 'striped',
        });
        doc.save('expense-report.pdf');
        setExporting(null);
        message.success('Export PDF successfully!');
      }}>Export PDF</Button>
      <Button loading={exporting==='csv'} style={{ marginLeft: 8 }} onClick={() => {
        console.log('Export CSV - data.expenses:', data?.expenses);
        if (!data?.expenses || !Array.isArray(data.expenses) || data.expenses.length === 0) {
          message.warning('Không có dữ liệu để export!');
          setExporting(null);
          return;
        }
        setExporting('csv');
        const csvData = data.expenses.map((item: any) => ({
          'Loại': item.category,
          'Ngày': item.date,
          'Mô tả': item.description,
          'Số tiền': item.amount,
          'Số dư sau': item.runningBalance,
        }));
        const csv = Papa.unparse(csvData);
        const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute('download', 'expense-report.csv');
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        setTimeout(() => { window.open(url, '_blank'); URL.revokeObjectURL(url); }, 100);
        setExporting(null);
        message.success('Export CSV thành công!');
      }}>Export CSV</Button>
    </div>
    <Row gutter={16} style={{ marginBottom: 16 }}>
      <Col span={6}><Card loading={loading}><Statistic title="Kỳ báo cáo" value={data?.period || ''} /></Card></Col>
      <Col span={6}><Card loading={loading}><Statistic title="Số dư đầu kỳ" value={data?.startingBalance?.toLocaleString?.() + ' VNĐ' || ''} /></Card></Col>
      <Col span={6}><Card loading={loading}><Statistic title="Tổng thu" value={data?.totalIncome?.toLocaleString?.() + ' VNĐ' || ''} /></Card></Col>
      <Col span={6}><Card loading={loading}><Statistic title="Tổng chi" value={data?.totalExpenses?.toLocaleString?.() + ' VNĐ' || ''} /></Card></Col>
      <Col span={6}><Card loading={loading}><Statistic title="Số dư cuối kỳ" value={data?.endingBalance?.toLocaleString?.() + ' VNĐ' || ''} /></Card></Col>
    </Row>
    <Card title="Chi tiết chi phí" loading={loading}>
      <Table
        dataSource={Array.isArray(data?.expenses) ? data.expenses : []}
        columns={[
          { title: 'Loại', dataIndex: 'category', key: 'category' },
          { title: 'Ngày', dataIndex: 'date', key: 'date' },
          { title: 'Mô tả', dataIndex: 'description', key: 'description' },
          { title: 'Số tiền', dataIndex: 'amount', key: 'amount', render: (v: any) => v?.toLocaleString?.() + ' VNĐ' },
          { title: 'Số dư sau', dataIndex: 'runningBalance', key: 'runningBalance', render: (v: any) => v?.toLocaleString?.() + ' VNĐ' },
        ]}
        rowKey={(_, idx) => idx as number}
        pagination={{ pageSize: 10 }}
      />
    </Card>
  </div>;
};
export default ExpenseModule; 