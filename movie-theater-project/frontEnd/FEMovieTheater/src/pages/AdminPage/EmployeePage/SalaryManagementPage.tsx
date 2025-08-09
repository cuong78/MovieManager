import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";
import React, { useEffect, useState } from "react";
import { Typography, DatePicker, Table, Spin, Empty } from "antd";
import { DollarOutlined } from "@ant-design/icons";
import dayjs, { Dayjs } from "dayjs";
import { useSalaryByMonth } from "../../../hooks";

const { Title } = Typography;
const { MonthPicker } = DatePicker;

const SalaryManagementPage: React.FC = () => {
  const [selectedMonth, setSelectedMonth] = useState<Dayjs>(dayjs());
  const { loading, salaryList, fetch } = useSalaryByMonth();

  useEffect(() => {
    fetch(selectedMonth.year(), selectedMonth.month() + 1);
  }, [selectedMonth]);

  const columns = [
    {
      title: "Tên nhân viên",
      dataIndex: "fullName",
      key: "fullName",
      render: (text: string) => <b>{text}</b>,
    },
    {
      title: "Số ca",
      dataIndex: "totalShifts",
      key: "totalShifts",
      align: "center" as const,
    },
    {
      title: "Số giờ",
      dataIndex: "totalHours",
      key: "totalHours",
      align: "center" as const,
    },
    {
      title: "Tổng lương",
      dataIndex: "salary",
      key: "salary",
      align: "right" as const,
      render: (value: number) =>
        value ? value.toLocaleString("vi-VN") + " ₫" : "0 ₫",
    },
  ];

  return (
    <AdminLayout>
      <div style={{ padding: 32, maxWidth: 900, margin: "0 auto" }}>
        <div
          style={{
            display: "flex",
            alignItems: "center",
            justifyContent: "space-between",
            marginBottom: 24,
            flexWrap: "wrap",
            gap: 16,
          }}
        >
          <Title
            level={2}
            style={{ margin: 0, display: "flex", alignItems: "center", gap: 8 }}
          >
            <DollarOutlined style={{ color: "#52c41a", fontSize: 32 }} />
            Quản lý lương nhân viên
          </Title>
          <MonthPicker
            value={selectedMonth}
            onChange={(val) => val && setSelectedMonth(val)}
            format="MM/YYYY"
            allowClear={false}
            style={{
              borderRadius: 8,
              boxShadow: "0 2px 8px #f0f1f2",
              padding: 8,
            }}
            placeholder="Chọn tháng/năm"
          />
        </div>
        <Spin spinning={loading} tip="Đang tải dữ liệu...">
          <div
            style={{
              background: "#fff",
              borderRadius: 16,
              boxShadow: "0 2px 16px #f0f1f2",
              padding: 16,
              minHeight: 300,
            }}
          >
            <Table
              columns={columns}
              dataSource={salaryList || []}
              rowKey={(r) => r.employeeId}
              bordered
              pagination={false}
              locale={{
                emptyText: <Empty description="Không có dữ liệu lương" />,
              }}
            />
          </div>
        </Spin>
      </div>
    </AdminLayout>
  );
};

export default SalaryManagementPage;
