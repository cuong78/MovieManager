import React from "react";
import { Button, Calendar, Badge, List } from "antd";
import { Dayjs } from "dayjs";
import dayjs from "dayjs";
import { ShowTimeDetailResponse } from "../../interfaces";

interface Props {
  date: string; // ngày đang chọn
  data: ShowTimeDetailResponse[];
  loading: boolean;
  onDateSelect: (date: string) => void;
  onGenerate: () => void;
  onEdit: (id: string) => void;
  onDelete: (id: string) => void;
}

const CalendarTab: React.FC<Props> = ({
  date,
  data,
  loading,
  onDateSelect,
  onGenerate,
  onEdit,
  onDelete,
}) => {
  // nhóm data theo ngày
  const getListDataByDate = (value: dayjs.Dayjs) => {
    const key = value.format("YYYY-MM-DD");
    return data
      .filter((item) => dayjs(item.startTime).format("YYYY-MM-DD") === key)
      .map((item) => ({
        id: item.showtimeDetailId,
        movieTitle: item.movieTitle,
        roomName: item.roomName,
      }));
  };

  // render mỗi ô ngày trong calendar
  const dateCellRender = (value: Dayjs) => {
    const list = getListDataByDate(value);
    if (list.length === 0) return null;
    return (
      <div style={{ textAlign: "center" }}>
        <Badge count={list.length} style={{ backgroundColor: "#52c41a" }} />
      </div>
    );
  };

  // render danh sách bên dưới calendar (chỉ show cho ngày đang chọn)
  const selectedDateList = data.filter(
    (item) => dayjs(item.startTime).format("YYYY-MM-DD") === date
  );

  return (
    <>
      <div style={{ marginBottom: 16, textAlign: "right" }}>
        <Button type="primary" onClick={onGenerate} loading={loading}>
          Tạo lịch tự động
        </Button>
      </div>
      <Calendar
        fullscreen={false}
        value={dayjs(date)}
        onSelect={(d) => onDateSelect(d.format("YYYY-MM-DD"))}
        dateCellRender={dateCellRender}
      />

      <div style={{ marginTop: 24 }}>
        <h4>
          Danh sách suất chiếu ngày{" "}
          <strong>{dayjs(date).format("DD/MM/YYYY")}</strong>
        </h4>
        <List
          dataSource={selectedDateList}
          renderItem={(item) => (
            <List.Item
              actions={[
                <Button
                  size="small"
                  onClick={() => onEdit(item.showtimeDetailId.toString())}
                >
                  Sửa
                </Button>,
                <Button
                  size="small"
                  danger
                  onClick={() => onDelete(item.showtimeDetailId)}
                >
                  Xoá
                </Button>,
              ]}
            >
              🎬 {item.movieTitle} - 🏢 {item.roomName}
            </List.Item>
          )}
          locale={{ emptyText: "Không có suất chiếu trong ngày." }}
          bordered
        />
      </div>
    </>
  );
};

export default CalendarTab;
