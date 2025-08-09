import React from "react";
import { ColumnsType } from "antd/es/table";
import ManageTable from "../ManageTable";
import dayjs from "dayjs";
import { TransactionSearchResponse } from "../../interfaces/index.ts";

interface Props {
  data: TransactionSearchResponse[];
  loading: boolean;
  page: number;
  pageCount: number;
  onPageChange: (p: number) => void;
}

const TransactionTable: React.FC<Props> = ({
  data,
  loading,
  page,
  pageCount,
  onPageChange,
}) => {
  const columns: ColumnsType<TransactionSearchResponse> = [
    {
      title: "Mã giao dịch",
      dataIndex: "transactionId",
      key: "transactionId",
    },
    {
      title: "Mã booking",
      dataIndex: "bookingId",
      key: "bookingId",
    },
    {
      title: "Khách hàng",
      dataIndex: "customerName",
      key: "customerName",
    },
    {
      title: "Phương thức",
      dataIndex: "paymentMethod",
      key: "paymentMethod",
    },
    {
      title: "Số tiền",
      dataIndex: "amountPaid",
      key: "amountPaid",
      render: (amt) =>
        amt.toLocaleString("vi-VN", {
          style: "currency",
          currency: "VND",
        }),
    },
    {
      title: "Ngày thanh toán",
      dataIndex: "paymentDate",
      key: "paymentDate",
      render: (d) => dayjs(d).format("DD/MM/YYYY HH:mm"),
    },
    {
      title: "Trạng thái",
      dataIndex: "status",
      key: "status",
    },
    {
      title: "Lỗi",
      dataIndex: "errorMessage",
      key: "errorMessage",
      render: (msg) =>
        msg ? <span style={{ color: "red" }}>{msg}</span> : null,
    },
  ];

  return (
    <ManageTable
      columns={columns}
      filteredList={data}
      loading={loading}
      currentPage={page}
      total={pageCount * 10}
      handlePageChange={onPageChange}
    />
  );
};

export default TransactionTable;
