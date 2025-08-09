import React, { useEffect, useState } from "react";
import EmployeeTable from "./EmployeeTable";
import EmployeeDetailModal from "./EmployeeDetailModal";
import EmployeeDeleteModal from "./EmployeeDeleteModal";
import AddEmployeeModal from "./AddEmployeeModal";
import UpdateEmployeeModal from "./UpdateEmployeeModal";
import SchedulePanel from "./SchedulePanel";
import {
  useEmployeeList,
  useEmployeeCRUD,
  useAllSchedules,
} from "../../hooks/index";
import dayjs, { Dayjs } from "dayjs";
import { Tabs } from "antd";
const { TabPane } = Tabs;

const EmployeeManageList: React.FC = () => {
  const {
    fetchAllEmployees,
    isLoading: loadEmployees,
    employees,
  } = useEmployeeList();
  const {
    fetchEmployeeDetail,
    fetchDeleteEmployee,
    isLoading: loadingDetail,
    employeeDetail,
  } = useEmployeeCRUD();
  const {
    fetch: fetchSchedules,
    loading: loadingSchedules,
    schedules,
  } = useAllSchedules();

  const [page] = useState(0);
  const [searchKeyword, setSearchKeyword] = useState("");
  const [filteredEmployees, setFilteredEmployees] = useState(employees);
  const [detailVisible, setDetailVisible] = useState(false);
  const [deleteVisible, setDeleteVisible] = useState(false);
  const [addVisible, setAddVisible] = useState(false);
  const [updateVisible, setUpdateVisible] = useState(false);
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [scheduleDate, setScheduleDate] = useState<Dayjs>(dayjs());

  useEffect(() => {
    fetchAllEmployees(page);
  }, []);
  useEffect(() => {
    setFilteredEmployees(
      !searchKeyword
        ? employees
        : employees.filter(
            (e) =>
              e.fullName.toLowerCase().includes(searchKeyword.toLowerCase()) ||
              e.email.toLowerCase().includes(searchKeyword.toLowerCase())
          )
    );
  }, [employees, searchKeyword]);
  useEffect(() => {
    const date = scheduleDate.format("YYYY-MM-DD");
    fetchSchedules(date, date);
  }, [scheduleDate]);

  const onShowDetail = async (id: string) => {
    await fetchEmployeeDetail(id);
    setDetailVisible(true);
  };
  const onDelete = (id: string) => {
    setSelectedId(id);
    setDeleteVisible(true);
  };
  const onConfirmDelete = async () => {
    selectedId && (await fetchDeleteEmployee(selectedId));
    setDeleteVisible(false);
    fetchAllEmployees(page);
  };

  return (
    <>
      <Tabs defaultActiveKey="manage">
        <TabPane tab="Manage" key="manage">
          <EmployeeTable
            data={filteredEmployees}
            loading={loadEmployees}
            onSearch={setSearchKeyword}
            onAdd={() => setAddVisible(true)}
            onEdit={(id) => {
              setSelectedId(id);
              setUpdateVisible(true);
            }}
            onDetail={onShowDetail}
            onDelete={onDelete}
          />

          <AddEmployeeModal
            visible={addVisible}
            onCancel={() => setAddVisible(false)}
            onSuccess={() => fetchAllEmployees(page)}
          />
          <UpdateEmployeeModal
            visible={updateVisible}
            employeeId={selectedId}
            onCancel={() => setUpdateVisible(false)}
            onSuccess={() => fetchAllEmployees(page)}
          />
          <EmployeeDetailModal
            visible={detailVisible}
            detail={employeeDetail}
            loading={loadingDetail}
            onClose={() => setDetailVisible(false)}
          />
          <EmployeeDeleteModal
            visible={deleteVisible}
            onConfirm={onConfirmDelete}
            onCancel={() => setDeleteVisible(false)}
          />
        </TabPane>

        <TabPane tab="Schedule" key="schedule">
          <SchedulePanel
            date={scheduleDate}
            onDateChange={setScheduleDate}
            schedules={schedules || []}
            loading={loadingSchedules}
          />
        </TabPane>
      </Tabs>
    </>
  );
};

export default EmployeeManageList;
