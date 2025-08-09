import React, { useEffect, useState } from 'react';
import { Row, Col, Card, Select, DatePicker, Button} from 'antd';
import { BarChart, Bar, CartesianGrid, XAxis, YAxis, Tooltip, Legend, ResponsiveContainer, Line } from 'recharts';
import dayjs, { Dayjs } from 'dayjs';
import { apiGetSalesTrends, apiGetCustomerOrderPatterns, apiGetProductPerformance} from '../../apis/apiDashboard';
import {SalesTrendsResponse, CustomerOrderPatternResponse, SalesTrendsRequest, CustomerOrderPatternRequest} from "../../interfaces";

const { Option } = Select;
const { RangePicker } = DatePicker;
import Papa from "papaparse";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable"

// Helper for hour options
const hourOptions = Array.from({ length: 24 }, (_, i) => ({
  label: `${i.toString().padStart(2, "0")}:00`,
  value: i,
}));

const AnalyticsModule: React.FC = () => {
  const [analyticsRange, setAnalyticsRange] = useState<[Dayjs, Dayjs]>([
    dayjs().subtract(6, "day"),
    dayjs(),
  ]);
  const [analyticsType, setAnalyticsType] = useState<"all" | "movie" | "food">(
    "all"
  );
  const [analyticsFilter, setAnalyticsFilter] = useState<
    "day" | "month" | "hour"
  >("day");
  const [salesTrends, setSalesTrends] = useState<
    SalesTrendsResponse | null | undefined
  >(null);
  const [orderPatterns, setOrderPatterns] = useState<
    CustomerOrderPatternResponse[] | null | undefined
  >(null);
  const [loading, setLoading] = useState(false);

  // For hour filter
  const [hourDay, setHourDay] = useState<Dayjs>(dayjs());
  const [hourRange, setHourRange] = useState<[number, number]>([0, 23]);

  // For month filter
  const [monthRange, setMonthRange] = useState<[Dayjs, Dayjs]>([
    dayjs().startOf("month"),
    dayjs().startOf("month"),
  ]);

  const [patternCategory, setPatternCategory] = useState<
    "all" | "movie" | "food"
  >("all");
  const [patternRange, setPatternRange] = useState<[Dayjs, Dayjs]>([
    dayjs().subtract(6, "day"),
    dayjs(),
  ]);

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

  useEffect(() => {
    setLoading(true);
    // Prepare request based on filter
    let dateRange: any = {};
    if (analyticsFilter === "day") {
      dateRange = {
        startDate: analyticsRange[0].format("YYYY-MM-DD"),
        endDate: analyticsRange[1].format("YYYY-MM-DD"),
      };
    } else if (analyticsFilter === "month") {
      dateRange = {
        startDate: monthRange[0].format("YYYY-MM"),
        endDate: monthRange[1].format("YYYY-MM"),
      };
    } else if (analyticsFilter === "hour") {
      // Only allow one day, and select hour range
      dateRange = {
        startDate:
          hourDay.format("YYYY-MM-DD") +
          " " +
          hourRange[0].toString().padStart(2, "0") +
          ":00",
        endDate:
          hourDay.format("YYYY-MM-DD") +
          " " +
          (hourRange[1] === 24
            ? "23:59"
            : hourRange[1].toString().padStart(2, "0") + ":00"),
      };
    }

    const salesTrendsRequest: SalesTrendsRequest = {
      type: analyticsType,
      filter: analyticsFilter,
      dateRange,
    };

    const customerOrderPatternRequest: CustomerOrderPatternRequest = {
      filter: {
        category: patternCategory,
        dateRange: {
          startDate: patternRange[0].format("YYYY-MM-DD"),
          endDate: patternRange[1].format("YYYY-MM-DD"),
        },
      },
    };

    Promise.all([
      apiGetSalesTrends(salesTrendsRequest),
      apiGetCustomerOrderPatterns(customerOrderPatternRequest),
      apiGetProductPerformance({
        dateRange:
          analyticsFilter === "day"
            ? {
                startDate: analyticsRange[0].format("YYYY-MM-DD"),
                endDate: analyticsRange[1].format("YYYY-MM-DD"),
              }
            : analyticsFilter === "month"
            ? {
                startDate: monthRange[0].format("YYYY-MM"),
                endDate: monthRange[1].format("YYYY-MM"),
              }
            : {
                startDate: hourDay.format("YYYY-MM-DD"),
                endDate: hourDay.format("YYYY-MM-DD"),
              },
      }),
    ])
      .then(([sales, order]) => {
        setSalesTrends(sales);
        if (order) {
          setOrderPatterns(order);
        }
      })
      .finally(() => setLoading(false));
  }, [
    analyticsRange,
    analyticsType,
    analyticsFilter,
    hourDay,
    hourRange,
    monthRange,
    patternCategory,
    patternRange,
  ]);

  return (
    <div>
      <div style={{ marginBottom: 16 }}>
        {/* Date/Month/Hour Picker logic */}
        {analyticsFilter === "day" && (
          <RangePicker
            value={analyticsRange}
            onChange={(v) => v && setAnalyticsRange(v as [Dayjs, Dayjs])}
            style={{ marginRight: 8 }}
          />
        )}
        {analyticsFilter === "month" && (
          <RangePicker
            picker="month"
            value={monthRange}
            onChange={(v) => v && setMonthRange(v as [Dayjs, Dayjs])}
            style={{ marginRight: 8 }}
          />
        )}
        {analyticsFilter === "hour" && (
          <>
            <DatePicker
              value={hourDay}
              onChange={(v) => v && setHourDay(v)}
              style={{ marginRight: 8 }}
            />
            <Select
              value={hourRange[0]}
              onChange={(v) => setHourRange([v, hourRange[1]])}
              style={{ width: 80, marginRight: 4 }}
            >
              {hourOptions.map((opt) => (
                <Option key={opt.value} value={opt.value}>
                  {opt.label}
                </Option>
              ))}
            </Select>
            <span style={{ margin: "0 4px" }}>đến</span>
            <Select
              value={hourRange[1]}
              onChange={(v) => setHourRange([hourRange[0], v])}
              style={{ width: 80, marginRight: 8 }}
            >
              {hourOptions.map((opt) => (
                <Option key={opt.value} value={opt.value}>
                  {opt.label}
                </Option>
              ))}
            </Select>
          </>
        )}
        <Select
          value={analyticsType}
          onChange={setAnalyticsType}
          style={{ width: 120, marginRight: 8 }}
        >
          <Option value="all">Tất cả</Option>
          <Option value="movie">Phim</Option>
          <Option value="food">Đồ ăn</Option>
        </Select>
        <Select
          value={analyticsFilter}
          onChange={setAnalyticsFilter}
          style={{ width: 120 }}
        >
          <Option value="day">Ngày</Option>
          <Option value="month">Tháng</Option>
          <Option value="hour">Giờ</Option>
        </Select>
      </div>
      <Row gutter={16} className="mb-4">
        <Col span={16}>
          <Card title="Revenue by Day" loading={loading} extra={
            <Row gutter={8} justify="end">
              <Col>
                <Button type="primary" size="small" disabled={!salesTrends?.data?.revenue || salesTrends.data.revenue.length === 0} onClick={() => exportTablePDF(
                  (salesTrends?.data?.revenue || []).map((d: any) => ({ Date: d.time, Revenue: d.value })),
                  ["Date", "Revenue"],
                  "revenue_by_day.pdf",
                  "Revenue by Day"
                )}>Export PDF</Button>
              </Col>
              <Col>
                <Button type="default" size="small" disabled={!salesTrends?.data?.revenue || salesTrends.data.revenue.length === 0} onClick={() => exportTableCSV(
                  (salesTrends?.data?.revenue || []).map((d: any) => ({ Date: d.time, Revenue: d.value })),
                  ["Date", "Revenue"],
                  "revenue_by_day.csv"
                )}>Export CSV</Button>
              </Col>
            </Row>
          }>
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={salesTrends?.data?.revenue || []}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="time" />
                <YAxis />
                <Tooltip
                  formatter={(value) => [
                    `${value?.toLocaleString?.()} VNĐ`,
                    "Doanh thu",
                  ]}
                />
                <Legend />
                <Bar dataKey="value" fill="#8884d8" name="Doanh thu" />
              </BarChart>
            </ResponsiveContainer>
          </Card>
        </Col>
        <Col span={8}>
          <Card title="Order Volume by Day" loading={loading} extra={
            <Row gutter={8} justify="end">
              <Col>
                <Button type="primary" size="small" disabled={!salesTrends?.data?.orderVolume || salesTrends.data.orderVolume.length === 0} onClick={() => exportTablePDF(
                  (salesTrends?.data?.orderVolume || []).map((d: any) => ({ Date: d.time, "Order Volume": d.value })),
                  ["Date", "Order Volume"],
                  "order_volume_by_day.pdf",
                  "Order Volume by Day"
                )}>Export PDF</Button>
              </Col>
              <Col>
                <Button type="default" size="small" disabled={!salesTrends?.data?.orderVolume || salesTrends.data.orderVolume.length === 0} onClick={() => exportTableCSV(
                  (salesTrends?.data?.orderVolume || []).map((d: any) => ({ Date: d.time, "Order Volume": d.value })),
                  ["Date", "Order Volume"],
                  "order_volume_by_day.csv"
                )}>Export CSV</Button>
              </Col>
            </Row>
          }>
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={salesTrends?.data?.orderVolume || []}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="time" />
                <YAxis />
                <Tooltip formatter={(value) => [`${value}`, "Đơn hàng"]} />
                <Legend />
                <Bar dataKey="value" fill="#00C49F" name="Đơn hàng" />
              </BarChart>
            </ResponsiveContainer>
          </Card>
        </Col>
      </Row>
      <Row gutter={16} className="mb-4">
        <Col span={24}>
          <Card
            title={
              <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
                <span>Pattern Đặt Vé</span>
                <Select
                  value={patternCategory}
                  onChange={setPatternCategory}
                  style={{ width: 120 }}
                >
                  <Option value="all">Tất cả</Option>
                  <Option value="movie">Phim</Option>
                  <Option value="food">Đồ ăn</Option>
                </Select>
                <RangePicker
                  value={patternRange}
                  onChange={(v) => v && setPatternRange(v as [Dayjs, Dayjs])}
                  style={{ marginLeft: 8 }}
                />
              </div>
            }
            loading={loading}
          >
            <ResponsiveContainer width="100%" height={350}>
              <BarChart
                data={orderPatterns || []}
                margin={{ top: 20, right: 30, left: 0, bottom: 5 }}
              >
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="name" />
                <YAxis yAxisId="left" orientation="left" />
                <YAxis yAxisId="right" orientation="right" />
                <Tooltip
                  formatter={(value: any, name: string) =>
                    name === "avgOrderValue"
                      ? [`${value?.toLocaleString?.()} VNĐ`, "Giá trị TB"]
                      : [value, "Tổng đơn"]
                  }
                />
                <Legend />
                <Bar
                  yAxisId="left"
                  dataKey="totalOrders"
                  fill="#FFBB28"
                  name="Đơn hàng"
                />
                <Line
                  yAxisId="right"
                  type="monotone"
                  dataKey="avgOrderValue"
                  stroke="#FF8042"
                  name="Giá trị TB"
                />
              </BarChart>
            </ResponsiveContainer>
          </Card>
        </Col>
      </Row>
    </div>
  );
};
export default AnalyticsModule;
