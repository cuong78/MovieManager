import React from "react";
import { Calendar, Badge, Spin } from "antd";
import dayjs, { Dayjs } from "dayjs";
import { EmployeeScheduleResponse } from "../../interfaces";

type Props = {
  date: Dayjs;
  onDateChange: (d: Dayjs) => void;
  schedules: EmployeeScheduleResponse[];
  loading: boolean;
};

const SchedulePanel: React.FC<Props> = ({
  date,
  onDateChange,
  schedules,
  loading,
}) => {
  const getListData = (value: dayjs.Dayjs) => {
    const dateStr = value.format("YYYY-MM-DD");
    return schedules
      .filter((sch) => sch.workDate === dateStr)
      .map((sch) => ({
        type: "success",
        content: `${sch.shiftName}: ${sch.fullName}`,
      }));
  };

  const dateCellRender = (value: dayjs.Dayjs) => {
    const listData = getListData(value);
    return (
      <ul style={{ margin: 0, padding: 0, listStyle: "none" }}>
        {listData.map((item, idx) => (
          <li key={idx}>
            <Badge status={item.type as any} text={item.content} />
          </li>
        ))}
      </ul>
    );
  };

  return (
    <>
      <Spin spinning={loading}>
        <Calendar
          value={date}
          onSelect={onDateChange}
          dateCellRender={dateCellRender}
        />
      </Spin>
    </>
  );
};

export default SchedulePanel;
