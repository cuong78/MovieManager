import React, { useEffect, useState } from 'react';
import { Row, Col, Card, DatePicker, Button } from 'antd';
import { BarChart, Bar, CartesianGrid, XAxis, YAxis, Tooltip, Legend, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';
import dayjs, { Dayjs } from 'dayjs';
import { apiGetOrderVolumeOverview } from '../../apis/apiDashboard';
import axiosInstance from "../../utils/modules/axiosInstance.ts";
import { Table } from 'antd';
import Papa from "papaparse";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable"

const { MonthPicker } = DatePicker;
const COLORS = [
  "#0088FE",
  "#00C49F",
  "#FFBB28",
  "#FF8042",
  "#8884d8",
  "#82ca9d",
];

type PieLabelProps = {
  cx: number;
  cy: number;
  midAngle: number;
  innerRadius: number;
  outerRadius: number;
  value: number;
};

const renderCustomizedLabel = ({
  cx,
  cy,
  midAngle,
  innerRadius,
  outerRadius,
  value,
}: PieLabelProps) => {
  const RADIAN = Math.PI / 180;
  const radius = innerRadius + (outerRadius - innerRadius) * 0.7;
  const x = cx + radius * Math.cos(-midAngle * RADIAN);
  const y = cy + radius * Math.sin(-midAngle * RADIAN);
  return (
    <text
      x={x}
      y={y}
      fill="#222"
      fontSize={16}
      fontWeight={700}
      textAnchor="middle"
      dominantBaseline="central"
    >
      {value}
    </text>
  );
};

const DashboardOverview: React.FC = () => {
  const [month, setMonth] = useState<Dayjs>(dayjs());
  const [loading, setLoading] = useState(false);
  const [orderStats, setOrderStats] = useState<any>({});
  const [revenueSummary, setRevenueSummary] = useState<any>({});
  const [revenueDetails, setRevenueDetails] = useState<any[]>([]);

  useEffect(() => {
    setLoading(true);
    const req = {
      month: month.month() + 1,
      year: month.year(),
    };
    Promise.all([
      apiGetOrderVolumeOverview(req),
      axiosInstance.post("/api/admin/report/revenue", req),
    ])
      .then(([orderRes, revenueRes]) => {
        setOrderStats(orderRes.data || {});
        setRevenueSummary(revenueRes.data?.data?.summary || {});
        setRevenueDetails(revenueRes.data?.data?.details || []);
      })
      .finally(() => setLoading(false));
  }, [month]);

  // Chuẩn hóa dữ liệu cho biểu đồ
  const ordersPerDayData = orderStats?.ordersPerDay
    ? Object.entries(orderStats.ordersPerDay).map(([date, value]) => ({
        date,
        value,
      }))
    : [];
  const statusDistributionData = orderStats?.statusDistribution
    ? Object.entries(orderStats.statusDistribution).map(([status, value]) => ({
        name: status,
        value,
      }))
    : [];
  const ordersByCategoryData = orderStats?.ordersByCategory
    ? Object.entries(orderStats.ordersByCategory).map(([cat, value]) => ({
        name: cat,
        value,
      }))
    : [];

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
    <div>
      <div style={{ marginBottom: 16 }}>
        <MonthPicker
          value={month}
          onChange={(v) => v && setMonth(v)}
          style={{ marginRight: 8 }}
          placeholder="Chọn tháng/năm"
        />
      </div>
      {/* KHU VỰC 1: ĐƠN HÀNG */}
      <Card title="THÔNG TIN ĐƠN HÀNG" style={{ marginBottom: 24 }}>
        <Row gutter={16} className="mb-4">
          <Col span={6}>
            <Card loading={loading} style={{ marginBottom: 16 }}>
              <div style={{ textAlign: "center", padding: "12px 0" }}>
                <div style={{ fontSize: 16, fontWeight: 600, marginBottom: 4 }}>
                  Tổng Số Đơn
                </div>
                <div style={{ fontSize: 24, fontWeight: 700 }}>
                  {orderStats?.totalOrders || 0}
                </div>
              </div>
            </Card>
            <Card loading={loading} style={{ marginBottom: 16 }}>
              <div style={{ textAlign: "center", padding: "12px 0" }}>
                <div style={{ fontSize: 16, fontWeight: 600, marginBottom: 4 }}>
                  Tổng Doanh Thu
                </div>
                <div style={{ fontSize: 24, fontWeight: 700 }}>
                  {(revenueSummary?.totalRevenue ?? 0).toLocaleString()} VNĐ
                </div>
              </div>
            </Card>
            <Card loading={loading}>
              <div style={{ textAlign: "center", padding: "12px 0" }}>
                <div style={{ fontSize: 16, fontWeight: 600, marginBottom: 4 }}>
                  Tổng Giảm Giá Khuyến Mãi
                </div>
                <div style={{ fontSize: 20, fontWeight: 700 }}>
                  {(
                    revenueSummary?.totalPromotionDiscount ?? 0
                  ).toLocaleString()}{" "}
                  VNĐ
                </div>
                <div
                  style={{
                    fontSize: 16,
                    fontWeight: 600,
                    marginBottom: 4,
                    marginTop: 8,
                  }}
                >
                  Tổng Giảm Giá Coupon
                </div>
                <div style={{ fontSize: 20, fontWeight: 700 }}>
                  {(revenueSummary?.totalCouponDiscount ?? 0).toLocaleString()}{" "}
                  VNĐ
                </div>
              </div>
            </Card>
          </Col>
          <Col span={9}>
            <Card title="Phân Loại Đơn" loading={loading} extra={
              <Row gutter={8} justify="end">
                <Col>
                  <Button type="primary" size="small" disabled={ordersByCategoryData.length === 0} onClick={() => exportTablePDF(
                    ordersByCategoryData.map(d => ({ Category: d.name, Value: d.value })),
                    ["Category", "Value"],
                    "orders_by_category.pdf",
                    "Orders by Category"
                  )}>Export PDF</Button>
                </Col>
                <Col>
                  <Button type="default" size="small" disabled={ordersByCategoryData.length === 0} onClick={() => exportTableCSV(
                    ordersByCategoryData.map(d => ({ Category: d.name, Value: d.value })),
                    ["Category", "Value"],
                    "orders_by_category.csv"
                  )}>Export CSV</Button>
                </Col>
              </Row>
            }>
              <ResponsiveContainer width="100%" height={180}>
                <PieChart>
                  <Pie
                    data={ordersByCategoryData}
                    dataKey="value"
                    nameKey="name"
                    cx="50%"
                    cy="50%"
                    outerRadius={60}
                    label={renderCustomizedLabel}
                    labelLine={false}
                  >
                    {ordersByCategoryData.map((entry, idx) => (
                      <Cell
                        key={`cat-${idx}`}
                        fill={COLORS[idx % COLORS.length]}
                      />
                    ))}
                  </Pie>
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            </Card>
          </Col>
          <Col span={9}>
            <Card title="Trạng Thái Đơn Hàng" loading={loading} extra={
              <Row gutter={8} justify="end">
                <Col>
                  <Button type="primary" size="small" disabled={statusDistributionData.length === 0} onClick={() => exportTablePDF(
                    statusDistributionData.map(d => ({ Status: d.name, Value: d.value })),
                    ["Status", "Value"],
                    "order_status_distribution.pdf",
                    "Order Status Distribution"
                  )}>Export PDF</Button>
                </Col>
                <Col>
                  <Button type="default" size="small" disabled={statusDistributionData.length === 0} onClick={() => exportTableCSV(
                    statusDistributionData.map(d => ({ Status: d.name, Value: d.value })),
                    ["Status", "Value"],
                    "order_status_distribution.csv"
                  )}>Export CSV</Button>
                </Col>
              </Row>
            }>
              <ResponsiveContainer width="100%" height={180}>
                <PieChart>
                  <Pie
                    data={statusDistributionData}
                    dataKey="value"
                    nameKey="name"
                    cx="50%"
                    cy="50%"
                    outerRadius={60}
                    label={renderCustomizedLabel}
                    labelLine={false}
                  >
                    {statusDistributionData.map((entry, idx) => (
                      <Cell
                        key={`status-${idx}`}
                        fill={COLORS[idx % COLORS.length]}
                      />
                    ))}
                  </Pie>
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            </Card>
          </Col>
        </Row>
        <Row gutter={16} className="mb-4">
          <Col span={24}>
            <Card title="Số Đơn Theo Ngày" loading={loading} extra={
              <Row gutter={8} justify="end">
                <Col>
                  <Button type="primary" size="small" disabled={ordersPerDayData.length === 0} onClick={() => exportTablePDF(
                    ordersPerDayData.map(d => ({ Date: d.date, Value: d.value })),
                    ["Date", "Value"],
                    "orders_per_day.pdf",
                    "Orders per Day"
                  )}>Export PDF</Button>
                </Col>
                <Col>
                  <Button type="default" size="small" disabled={ordersPerDayData.length === 0} onClick={() => exportTableCSV(
                    ordersPerDayData.map(d => ({ Date: d.date, Value: d.value })),
                    ["Date", "Value"],
                    "orders_per_day.csv"
                  )}>Export CSV</Button>
                </Col>
              </Row>
            }>
              <ResponsiveContainer width="100%" height={240}>
                <BarChart data={ordersPerDayData}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="date" />
                  <YAxis />
                  <Tooltip formatter={(value) => [`${value}`, "Đơn hàng"]} />
                  <Legend />
                  <Bar dataKey="value" fill="#8884d8" name="Đơn hàng" />
                </BarChart>
              </ResponsiveContainer>
            </Card>
          </Col>
        </Row>
      </Card>
      {/* KHU VỰC 2: CHI TIẾT DOANH THU */}
      <Card title="CHI TIẾT DOANH THU THEO SẢN PHẨM" style={{ marginBottom: 24 }} loading={loading} extra={
        <Row gutter={8} justify="end">
          <Col>
            <Button type="primary" size="small" disabled={revenueDetails.length === 0} onClick={() => exportTablePDF(
              revenueDetails.map(d => ({
                "Product Name": d.productName,
                "Unit Price": d.unitPrice,
                "Quantity Sold": d.quantitySold,
                "Total Revenue": d.totalRevenue,
              })),
              ["Product Name", "Unit Price", "Quantity Sold", "Total Revenue"],
              "revenue_details.pdf",
              "Revenue Details by Product"
            )}>Export PDF</Button>
          </Col>
          <Col>
            <Button type="default" size="small" disabled={revenueDetails.length === 0} onClick={() => exportTableCSV(
              revenueDetails.map(d => ({
                "Product Name": d.productName,
                "Unit Price": d.unitPrice,
                "Quantity Sold": d.quantitySold,
                "Total Revenue": d.totalRevenue,
              })),
              ["Product Name", "Unit Price", "Quantity Sold", "Total Revenue"],
              "revenue_details.csv"
            )}>Export CSV</Button>
          </Col>
        </Row>
      }>
        <Table
          dataSource={revenueDetails}
          columns={[
            {
              title: "Tên Sản Phẩm",
              dataIndex: "productName",
              key: "productName",
            },
            {
              title: "Đơn Giá",
              dataIndex: "unitPrice",
              key: "unitPrice",
              render: (v: any) => v?.toLocaleString?.() + " VNĐ",
            },
            {
              title: "Số Lượng Bán",
              dataIndex: "quantitySold",
              key: "quantitySold",
            },
            {
              title: "Tổng Doanh Thu",
              dataIndex: "totalRevenue",
              key: "totalRevenue",
              render: (v: any) => v?.toLocaleString?.() + " VNĐ",
            },
          ]}
          rowKey={(r) => r.productName + r.unitPrice}
          pagination={false}
        />
      </Card>
    </div>
  );
};
export default DashboardOverview;
