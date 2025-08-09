import React from "react";
import { Table } from "antd";
import { ColumnsType } from "antd/es/table";
import { LoadingComponent } from "./common/Loading";

interface Props {
  columns: ColumnsType<any>;
  filteredList?: any[] | null | undefined;
  loading: boolean;
  currentPage?: number;
  total?: number;
  scroll?: number;
  handlePageChange?: (page: number) => void;
}

const ManageTable: React.FC<Props> = ({
  columns,
  filteredList,
  loading,
  currentPage = 1,
  total = 0,
  handlePageChange,
}) => {
  const paginationConfig = {
    current: currentPage,
    pageSize: 10,
    total: total,
    showSizeChanger: false,
    showQuickJumper: true,
    onChange: handlePageChange,
  };

  if (loading) {
    return (
      <div
        style={{
          height: "84vh",
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
        }}
      >
        <LoadingComponent type="Component" />
      </div>
    );
  }

  return (
    <div
      style={{
        minHeight: "90vh",
        padding: "0",
        margin: "0",
        overflow: "hidden",
        display: "flex",
        flexDirection: "column",
      }}
    >
      <Table
        columns={columns}
        dataSource={filteredList || []}
        rowKey={(record, index) => `${record.id}-${index}`}
        loading={loading}
        style={{
          flex: 1,
          height: "100%",
          overflow: "hidden",
        }}
        pagination={paginationConfig}
        components={{
          header: {
            cell: (props) => (
              <th
                {...props}
                style={{
                  backgroundColor: "#fafafa",
                  fontWeight: 500,
                  color: "rgba(0, 0, 0, 0.85)",
                  whiteSpace: "nowrap",
                }}
              />
            ),
          },
        }}
        onRow={() => ({
          onMouseEnter: (event) => {
            const row = event.currentTarget;
            const deleteButton = row.querySelector(".delete-button");
            if (deleteButton) {
              deleteButton.style.visibility = "visible";
            }
          },
          onMouseLeave: (event) => {
            const row = event.currentTarget;
            const deleteButton = row.querySelector(".delete-button");
            if (deleteButton) {
              deleteButton.style.visibility = "hidden";
            }
          },
        })}
      />
    </div>
  );
};

export default ManageTable;
