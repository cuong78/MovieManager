import AdminLayout from "../../../layouts/AdminLayout/AdminLayout";
import React, { useEffect, useState } from "react";
import {
  DatePicker,
  Table,
  Modal,
  Button,
  Spin,
  Typography,
  Tooltip,
  message,
} from "antd";
import dayjs, { Dayjs } from "dayjs";
import isSameOrBefore from "dayjs/plugin/isSameOrBefore";
import {
  UserOutlined,
  ClockCircleOutlined,
  CalendarOutlined,
  FrownOutlined,
  ThunderboltOutlined,
} from "@ant-design/icons";
import { useAllSchedules, useAutoGenerateWeeklySchedule } from "../../../hooks";

dayjs.extend(isSameOrBefore);

const { RangePicker } = DatePicker;
const { Title } = Typography;

const shiftList = [
  { shift: 1, label: "Ca 1", time: "07:00 - 11:00" },
  { shift: 2, label: "Ca 2", time: "11:00 - 15:00" },
  { shift: 3, label: "Ca 3", time: "15:00 - 19:00" },
  { shift: 4, label: "Ca 4", time: "19:00 - 23:00" },
];

const ShiftManagementPage: React.FC = () => {
  const [dateRange, setDateRange] = useState<[Dayjs, Dayjs]>([
    dayjs().startOf("week"),
    dayjs().endOf("week"),
  ]);
  const [selectedCell, setSelectedCell] = useState<{
    date: string;
    shift: number;
    employees: any[];
  } | null>(null);
  const { fetch, loading, schedules } = useAllSchedules();
  const { generate, loading: loadingAuto } = useAutoGenerateWeeklySchedule();
  const [tableData, setTableData] = useState<any[]>([]);
  const [columns, setColumns] = useState<any[]>([]);

  useEffect(() => {
    fetch(dateRange[0].format("YYYY-MM-DD"), dateRange[1].format("YYYY-MM-DD"));
  }, [dateRange]);

  useEffect(() => {
    if (!schedules) return;
    // Lấy danh sách ngày trong range
    const days: string[] = [];
    let d = dateRange[0];
    while (d.isSameOrBefore(dateRange[1], "day")) {
      days.push(d.format("YYYY-MM-DD"));
      d = d.add(1, "day");
    }
    // Tạo cột cho từng ngày
    const cols = [
      {
        title: (
          <span style={{ fontWeight: 600, fontSize: 16 }}>
            <ClockCircleOutlined style={{ color: "#1890ff", marginRight: 6 }} />
            Ca
          </span>
        ),
        dataIndex: "shiftLabel",
        fixed: "left",
        width: 140,
        render: (text: string) => (
          <span style={{ fontWeight: 500 }}>{text}</span>
        ),
      },
      ...days.map((date) => ({
        title: (
          <span style={{ fontWeight: 600 }}>
            <CalendarOutlined style={{ color: "#52c41a", marginRight: 4 }} />
            {dayjs(date).format("DD/MM")}
          </span>
        ),
        dataIndex: date,
        align: "center",
        render: (value: any, row: any) => (
          <Button
            type="text"
            style={{
              background: value && value.length > 0 ? "#e6f7ff" : "#fafafa",
              borderRadius: 8,
              minWidth: 90,
              color: value && value.length > 0 ? "#1890ff" : "#aaa",
              fontWeight: 500,
              boxShadow:
                value && value.length > 0 ? "0 2px 8px #e6f7ff" : undefined,
              border:
                value && value.length > 0
                  ? "1px solid #91d5ff"
                  : "1px solid #f0f0f0",
              padding: 4,
            }}
            onClick={() =>
              setSelectedCell({ date, shift: row.shift, employees: value })
            }
            disabled={!value || value.length === 0}
          >
            {value && value.length > 0 ? (
              <Tooltip title={value.map((e: any) => e.fullName).join(", ")}>
                <UserOutlined style={{ marginRight: 4 }} />
                {value.length} nhân viên
              </Tooltip>
            ) : (
              <span style={{ fontStyle: "italic" }}>—</span>
            )}
          </Button>
        ),
      })),
    ];
    setColumns(cols);
    // Tạo data cho từng ca
    const data = shiftList.map((shift) => {
      const row: any = {
        key: shift.shift,
        shiftLabel: `${shift.label} (${shift.time})`,
        shift: shift.shift,
      };
      days.forEach((date) => {
        row[date] = (schedules || []).filter(
          (sch) =>
            sch.workDate === date &&
            getShiftNumber(sch.startTime) === shift.shift
        );
      });
      return row;
    });
    setTableData(data);
  }, [schedules, dateRange]);

  function getShiftNumber(startTime: string) {
    const hour = dayjs(startTime).hour();
    if (hour >= 7 && hour < 11) return 1;
    if (hour >= 11 && hour < 15) return 2;
    if (hour >= 15 && hour < 19) return 3;
    if (hour >= 19 && hour < 23) return 4;
    return 0;
  }

  const handleAutoAssign = async () => {
    const hide = message.loading("Đang phân ca tự động cho tuần tới...", 0);
    const ok = await generate();
    hide();
    if (ok) {
      message.success("Phân ca tự động thành công!");
      // Reload lại data cho tuần mới
      fetch(
        dateRange[0].format("YYYY-MM-DD"),
        dateRange[1].format("YYYY-MM-DD")
      );
    } else {
      message.error("Phân ca tự động thất bại!");
    }
  };

  return (
    <AdminLayout>
      <div style={{ padding: 32, maxWidth: 1200, margin: "0 auto" }}>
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
            <UserOutlined style={{ color: "#1890ff", fontSize: 32 }} />
            Quản lý ca làm nhân viên
          </Title>
          <div style={{ display: "flex", gap: 12, alignItems: "center" }}>
            <RangePicker
              value={dateRange}
              onChange={(val) => val && setDateRange(val as [Dayjs, Dayjs])}
              allowClear={false}
              format="DD/MM/YYYY"
              style={{
                borderRadius: 8,
                boxShadow: "0 2px 8px #f0f1f2",
                padding: 8,
              }}
              popupClassName="custom-range-picker"
            />
            <Button
              type="primary"
              icon={<ThunderboltOutlined />}
              loading={loadingAuto}
              onClick={handleAutoAssign}
              style={{
                borderRadius: 8,
                fontWeight: 600,
                boxShadow: "0 2px 8px #ffe58f",
              }}
            >
              Phân ca tự động 7 ngày tới
            </Button>
          </div>
        </div>
        <Spin spinning={loading} tip="Đang tải dữ liệu...">
          <div
            style={{
              background: "#fff",
              borderRadius: 16,
              boxShadow: "0 2px 16px #f0f1f2",
              padding: 16,
              overflowX: "auto",
            }}
          >
            <Table
              columns={columns}
              dataSource={tableData}
              bordered
              scroll={{ x: true }}
              pagination={false}
              size="middle"
              style={{ minWidth: 700 }}
            />
          </div>
        </Spin>
        <Modal
          open={!!selectedCell}
          onCancel={() => setSelectedCell(null)}
          title={
            selectedCell ? (
              <span>
                <UserOutlined style={{ color: "#1890ff", marginRight: 8 }} />
                Nhân viên làm{" "}
                {
                  shiftList.find((s) => s.shift === selectedCell.shift)?.label
                }{" "}
                ngày {dayjs(selectedCell.date).format("DD/MM/YYYY")}
              </span>
            ) : (
              ""
            )
          }
          footer={
            <Button type="primary" onClick={() => setSelectedCell(null)}>
              Đóng
            </Button>
          }
          bodyStyle={{ padding: "24px 16px" }}
          style={{ borderRadius: 16 }}
        >
          {selectedCell && selectedCell.employees.length > 0 ? (
            <ul style={{ paddingLeft: 20, margin: 0 }}>
              {selectedCell.employees.map((e: any) => (
                <li
                  key={e.username}
                  style={{
                    marginBottom: 8,
                    fontSize: 16,
                    display: "flex",
                    alignItems: "center",
                    gap: 8,
                  }}
                >
                  <UserOutlined style={{ color: "#1890ff" }} />{" "}
                  <span style={{ fontWeight: 500 }}>{e.fullName}</span>{" "}
                  <span style={{ color: "#888", fontSize: 13 }}>
                    ({e.username})
                  </span>
                </li>
              ))}
            </ul>
          ) : (
            <div
              style={{
                textAlign: "center",
                color: "#aaa",
                fontSize: 18,
                padding: 24,
              }}
            >
              <FrownOutlined style={{ fontSize: 32, marginBottom: 8 }} />
              <div>Không có nhân viên nào trong ca này.</div>
            </div>
          )}
        </Modal>
      </div>
    </AdminLayout>
  );
};

export default ShiftManagementPage;
