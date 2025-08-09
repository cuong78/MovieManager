import React, { useEffect, useState } from 'react';
import { Table, DatePicker, Button, message, Card, Statistic, Row, Col, Select } from 'antd';
import dayjs, { Dayjs } from 'dayjs';
import { apiGetLoyaltyReport} from '../../apis/apiDashboard';
import { useLoyaltyList } from '../../hooks/index.ts';
import Papa from "papaparse";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";

const { RangePicker } = DatePicker;

const LoyaltyModule: React.FC = () => {
  const [range, setRange] = useState<[Dayjs, Dayjs]>([dayjs().subtract(6, 'day'), dayjs()]);
  const [data, setData] = useState<any>(null);
  const [loading, setLoading] = useState(false);
  const [exporting, setExporting] = useState<string | boolean | null>(false);
  const { loyalties, fetchAllLoyalties } = useLoyaltyList();
  const [loyaltyId, setLoyaltyId] = useState<number | null>(null);

  useEffect(() => { fetchAllLoyalties(); }, [fetchAllLoyalties]);

  useEffect(() => {
    if (loyalties.length > 0 && !loyaltyId) {
      setLoyaltyId(loyalties[0].id);
    }
  }, [loyalties, loyaltyId]);

  const getRange = () => ({
    startDate: range[0].format('YYYY-MM-DD'),
    endDate: range[1].format('YYYY-MM-DD'),
  });

  useEffect(() => {
    if (!loyaltyId) return;
    setLoading(true);
    apiGetLoyaltyReport(loyaltyId, getRange())
      .then(res => setData(res.data && typeof res.data === 'object' ? { ...res.data, programStats: Array.isArray(res.data.programStats) ? res.data.programStats : [] } : { programStats: [] }))
      .catch(() => message.error('Lấy dữ liệu loyalty thất bại!'))
      .finally(() => setLoading(false));
  }, [range, loyaltyId]);

  // const downloadFile = (blob: Blob, filename: string) => {
  //   const url = window.URL.createObjectURL(blob);
  //   const a = document.createElement('a');
  //   a.href = url;
  //   a.download = filename;
  //   a.click();
  //   window.URL.revokeObjectURL(url);
  // };

  return <div>
    <div style={{ marginBottom: 16, display: 'flex', gap: 8 }}>
      <Select
        style={{ minWidth: 220 }}
        placeholder="Chọn chương trình Loyalty"
        value={loyaltyId ?? undefined}
        onChange={setLoyaltyId}
        options={loyalties.map(l => ({ value: l.id, label: l.programName }))}
      />
      <RangePicker value={range} onChange={v => v && setRange(v as [Dayjs, Dayjs])} />
      <Button loading={exporting==='csv'}
        disabled={!Array.isArray(data?.programStats) || data.programStats.length === 0}
        onClick={() => {
          const programStats = Array.isArray(data?.programStats) ? data.programStats : [];
          if (programStats.length === 0) {
            message.warning('No data to export!');
            return;
          }
          setExporting('csv');
          const csvData = programStats.map((item: any) => ({
            'Program Name': item.programName,
            'Members Count': item.membersCount,
            'Points Earned': item.pointsEarned,
            'Points Redeemed': item.pointsRedeemed,
          }));
          const csv = Papa.unparse(csvData);
          const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
          const url = URL.createObjectURL(blob);
          const link = document.createElement('a');
          link.href = url;
          link.setAttribute('download', 'loyalty-report.csv');
          document.body.appendChild(link);
          link.click();
          document.body.removeChild(link);
          setTimeout(() => { window.open(url, '_blank'); URL.revokeObjectURL(url); }, 100);
          setExporting(null);
          message.success('Export CSV successfully!');
        }}>Export CSV</Button>
      <Button loading={exporting==='pdf'}
        disabled={!Array.isArray(data?.programStats) || data.programStats.length === 0}
        onClick={() => {
          const programStats = Array.isArray(data?.programStats) ? data.programStats : [];
          if (programStats.length === 0) {
            message.warning('No data to export!');
            return;
          }
          setExporting('pdf');
          const doc = new jsPDF();
          doc.text('Loyalty Program Report', 10, 10);
          autoTable(doc, {
            startY: 20,
            head: [[
              'Program Name',
              'Members Count',
              'Points Earned',
              'Points Redeemed',
            ]],
            body: programStats.map((item: any) => [
              item.programName,
              item.membersCount,
              item.pointsEarned,
              item.pointsRedeemed,
            ]),
            styles: { font: 'helvetica', fontSize: 10 },
            headStyles: { fillColor: [41, 128, 185], textColor: 255 },
            theme: 'striped',
          });
          doc.save('loyalty-report.pdf');
          setExporting(null);
          message.success('Export PDF successfully!');
        }}>Export PDF</Button>
    </div>
    <Row gutter={16} style={{ marginBottom: 16 }}>
      <Col span={6}><Card loading={loading}><Statistic title="Tổng thành viên" value={data?.totalMembers || 0} /></Card></Col>
      <Col span={6}><Card loading={loading}><Statistic title="Tổng điểm tích lũy" value={data?.totalPointsEarned || 0} /></Card></Col>
      <Col span={6}><Card loading={loading}><Statistic title="Tổng điểm đã đổi" value={data?.totalPointsRedeemed || 0} /></Card></Col>
      <Col span={6}><Card loading={loading}><Statistic title="Số hạng thành viên" value={data?.tierDistribution ? Object.keys(data.tierDistribution).length : 0} /></Card></Col>
    </Row>
    <Card title="Phân bố hạng thành viên" style={{ marginBottom: 16 }} loading={loading}>
      {data?.tierDistribution && Object.keys(data.tierDistribution).length > 0 ? (
        <Table
          dataSource={Object.entries(data.tierDistribution).map(([tier, count]) => ({ tier, count }))}
          columns={[
            { title: 'Hạng', dataIndex: 'tier', key: 'tier' },
            { title: 'Số thành viên', dataIndex: 'count', key: 'count' },
          ]}
          rowKey="tier"
          pagination={false}
        />
      ) : 'Không có dữ liệu'}
    </Card>
    {/* Hiển thị bảng thống kê chương trình Loyalty nếu có dữ liệu */}
    {data?.programStats && Array.isArray(data.programStats) && data.programStats.length > 0 && (
      <Card title="Thống kê chương trình Loyalty" loading={loading}>
        <Table
          dataSource={data.programStats}
          columns={[
            { title: 'Tên chương trình', dataIndex: 'programName', key: 'programName' },
            { title: 'Số thành viên', dataIndex: 'membersCount', key: 'membersCount' },
            { title: 'Điểm tích lũy', dataIndex: 'pointsEarned', key: 'pointsEarned' },
            { title: 'Điểm đã đổi', dataIndex: 'pointsRedeemed', key: 'pointsRedeemed' },
          ]}
          rowKey="programName"
          pagination={{ pageSize: 10 }}
        />
      </Card>
    )}
  </div>;
};
export default LoyaltyModule; 