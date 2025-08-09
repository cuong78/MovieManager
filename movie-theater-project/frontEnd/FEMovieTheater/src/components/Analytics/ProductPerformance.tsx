import {
  Button,
  Card,
  Col,
  DatePicker,
  Input,
  message,
  Row,
  Select,
  Table,
} from "antd";
import { DownloadOutlined, SearchOutlined } from "@ant-design/icons";
import React, { useEffect, useState } from "react";
import dayjs, { Dayjs } from "dayjs";
import Papa from "papaparse";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";
import {apiGetProductPerformance} from "../../apis/apiDashboard.ts";

const { Option } = Select;
const { RangePicker } = DatePicker;

// const hourOptions = Array.from({ length: 24 }, (_, i) => ({
//   label: `${i.toString().padStart(2, "0")}:00`,
//   value: i,
// }));

const ProductPerformance: React.FC = () => {
  const [analyticsRange, setAnalyticsRange] = useState<[Dayjs, Dayjs]>([
    dayjs().subtract(6, "day"),
    dayjs(),
  ]);
  const [analyticsType, setAnalyticsType] = useState<"all" | "movie" | "food">(
    "all"
  );
  // const [analyticsFilter, setAnalyticsFilter] = useState<'day'|'month'|'hour'>('day');
  const [productPerformance, setProductPerformance] = useState<any>({ products: [], period: '' });
  const [productName, setProductName] = useState<string>("");
  const [productLoading, setProductLoading] = useState(false);
  const [loading, setLoading] = useState(false);

  const [hourDay, setHourDay] = useState<Dayjs>(dayjs());
  const [hourRange, setHourRange] = useState<[number, number]>([0, 23]);
  const [monthRange, setMonthRange] = useState<[Dayjs, Dayjs]>([
    dayjs().startOf("month"),
    dayjs().startOf("month"),
  ]);

  useEffect(() => {
    setLoading(true);
    apiGetProductPerformance({
      dateRange: {
        startDate: analyticsRange[0].format("YYYY-MM-DD"),
        endDate: analyticsRange[1].format("YYYY-MM-DD"),
      },
    })
      .then((res) => {
        setProductPerformance(res && typeof res === 'object' ? {
          ...res,
          products: Array.isArray(res.products) ? res.products : [],
        } : { products: [], period: '' });
      })
      .finally(() => setLoading(false));
  }, [analyticsRange, analyticsType, hourDay, hourRange, monthRange]);

  const handleProductSearch = async () => {
    setProductLoading(true);
    try {
      const res = await apiGetProductPerformance({
        productName,
        dateRange: {
          startDate: analyticsRange[0].format("YYYY-MM-DD"),
          endDate: analyticsRange[1].format("YYYY-MM-DD"),
        },
      });
      setProductPerformance(res && typeof res === 'object' ? {
        ...res,
        products: Array.isArray(res.products) ? res.products : [],
      } : { products: [], period: '' });
    } catch (e) {
      message.error("Không thể tìm kiếm hiệu suất sản phẩm");
    } finally {
      setProductLoading(false);
    }
  };

  // Export handlers
  const handleExport = (type: "csv" | "pdf") => {
    const exportData = Array.isArray(productPerformance.products) ? productPerformance.products : [];
    if (exportData.length === 0) {
      message.warning("No data to export!");
      return;
    }
    if (type === "csv") {
      const csvData = exportData.map((item: any) => ({
        "Product Name": item.productName,
        "Type": item.productType,
        "Units Sold": item.unitsSold,
        "Revenue": item.revenue,
        "Return Rate (%)": item.returnRate,
        "Score": item.score,
      }));
      const csv = Papa.unparse(csvData);
      const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", "product_performance.csv");
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      URL.revokeObjectURL(url);
      message.success("Export CSV successfully!");
    } else if (type === "pdf") {
      const doc = new jsPDF();
      doc.text("Product Performance Report", 10, 10);
      autoTable(doc, {
        startY: 20,
        head: [[
          "Product Name",
          "Type",
          "Units Sold",
          "Revenue",
          "Return Rate (%)",
          "Score",
        ]],
        body: exportData.map((item: any) => [
          item.productName,
          item.productType,
          item.unitsSold,
          item.revenue,
          item.returnRate,
          item.score,
        ]),
        styles: { font: 'helvetica', fontSize: 10 },
        headStyles: { fillColor: [41, 128, 185], textColor: 255 },
        theme: 'striped',
      });
      doc.save("product_performance.pdf");
      message.success("Export PDF successfully!");
    }
  };

  return (
    <>
      <div style={{ marginBottom: 16 }}>
        {/* Date/Month/Hour Picker logic */}
        <RangePicker
          value={analyticsRange}
          onChange={(v) => v && setAnalyticsRange(v as [Dayjs, Dayjs])}
          style={{ marginRight: 8 }}
        />
        {/* {analyticsFilter === "day" && (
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
        )} */}
        <Select
          value={analyticsType}
          onChange={setAnalyticsType}
          style={{ width: 120, marginRight: 8 }}
        >
          <Option value="all">Tất cả</Option>
          <Option value="movie">Phim</Option>
          <Option value="food">Đồ ăn</Option>
        </Select>
        {/* <Select
          value={analyticsFilter}
          onChange={setAnalyticsFilter}
          style={{ width: 120 }}
        >
          <Option value="day">Ngày</Option>
          <Option value="month">Tháng</Option>
          <Option value="hour">Giờ</Option>
        </Select> */}
      </div>
      <Row gutter={16} className="mb-4">
        <Col span={24}>
          <Card title="Hiệu Suất Sản Phẩm" loading={loading}>
            <div
              style={{
                marginBottom: 16,
                display: "flex",
                gap: 8,
                alignItems: "center",
              }}
            >
              <Input
                placeholder="Tìm kiếm theo tên sản phẩm (để trống để xem tất cả)"
                value={productName}
                onChange={(e) => setProductName(e.target.value)}
                style={{ width: 260 }}
                onPressEnter={handleProductSearch}
              />
              <Button
                icon={<SearchOutlined />}
                onClick={handleProductSearch}
                loading={productLoading}
              >
                Tìm kiếm
              </Button>
              <Button
                icon={<DownloadOutlined />}
                onClick={() => handleExport("csv")}
              >
                Xuất CSV
              </Button>
              <Button
                icon={<DownloadOutlined />}
                onClick={() => handleExport("pdf")}
              >
                Xuất PDF
              </Button>
            </div>
            <div style={{ marginBottom: 16 }}>
              <b>Period:</b> {productPerformance?.period || ""}
            </div>
            <Table
              dataSource={productPerformance?.products || []}
              columns={[
                {
                  title: "Product Name",
                  dataIndex: "productName",
                  key: "productName",
                },
                { title: "Type", dataIndex: "productType", key: "productType" },
                {
                  title: "Units Sold",
                  dataIndex: "unitsSold",
                  key: "unitsSold",
                },
                {
                  title: "Revenue",
                  dataIndex: "revenue",
                  key: "revenue",
                },
                {
                  title: "Return Rate (%)",
                  dataIndex: "returnRate",
                  key: "returnRate",
                },
                {
                  title: "Score",
                  dataIndex: "score",
                  key: "score",
                },
              ]}
              rowKey={(r) => r.productName + r.productType}
              pagination={false}
            />
            <Table
              dataSource={productPerformance?.topPerformers || []}
              columns={[
                {
                  title: "Tên Sản Phẩm",
                  dataIndex: "productName",
                  key: "productName",
                },
                { title: "Loại", dataIndex: "productType", key: "productType" },
                {
                  title: "Số Lượng Bán",
                  dataIndex: "unitsSold",
                  key: "unitsSold",
                },
                {
                  title: "Tổng Doanh Thu",
                  dataIndex: "revenue",
                  key: "revenue",
                  render: (v: any) => v?.toLocaleString?.() + " VNĐ",
                },
                {
                  title: "Tỉ Lệ Hoàn Trả (%)",
                  dataIndex: "returnRate",
                  key: "returnRate",
                  render: (v: any) => v?.toLocaleString?.(),
                },
              ]}
              rowKey={(r: any) =>
                typeof r === "object" &&
                r !== null &&
                "productName" in r &&
                "productType" in r
                  ? r.productName + r.productType
                  : String(r)
              }
              pagination={false}
              style={{ marginTop: 24 }}
              title={() => "Top sản phẩm bán chạy"}
            />
            <Table
              dataSource={productPerformance?.bottomPerformers || []}
              columns={[
                {
                  title: "Tên Sản Phẩm",
                  dataIndex: "productName",
                  key: "productName",
                },
                { title: "Loại", dataIndex: "productType", key: "productType" },
                {
                  title: "Số Lượng Bán",
                  dataIndex: "unitsSold",
                  key: "unitsSold",
                },
                {
                  title: "Tổng Doanh Thu",
                  dataIndex: "revenue",
                  key: "revenue",
                  render: (v: any) => v?.toLocaleString?.() + " VNĐ",
                },
                {
                  title: "Tỉ Lệ Hoàn Trả (%)",
                  dataIndex: "returnRate",
                  key: "returnRate",
                  render: (v: any) => v?.toLocaleString?.(),
                },
              ]}
              rowKey={(r: any) =>
                typeof r === "object" &&
                r !== null &&
                "productName" in r &&
                "productType" in r
                  ? r.productName + r.productType
                  : String(r)
              }
              pagination={false}
              style={{ marginTop: 24 }}
              title={() => "Sản phẩm bán chậm nhất"}
            />
          </Card>
        </Col>
      </Row>
    </>
  );
};
export default ProductPerformance;
