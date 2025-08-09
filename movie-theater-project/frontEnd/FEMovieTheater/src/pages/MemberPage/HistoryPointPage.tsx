import React, { useEffect, useState } from "react";
import { Table, Typography } from "antd";
import { ColumnsType } from "antd/es/table";
import { useNavigate } from "react-router-dom";
import Navbar from "../../components/common/Navbar";
import { apiGetPointHistoryForAuthUser } from "../../apis/modules/apiLoyalty";
import {
  PointHistoryEntry,
  PointHistoryResponse,
} from "../../interfaces/modules/loyalty.ts";

const { Title } = Typography;

const HistoryPointPage: React.FC = () => {
  const [data, setData] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(1);
  const [total, setTotal] = useState(0);
  const pageSize = 10;
  const navigate = useNavigate();

  const fetchData = async (pageNum: number) => {
    setLoading(true);
    try {
      const res = await apiGetPointHistoryForAuthUser(pageNum - 1, pageSize);
      if (res && res.content) {
        setData(res.content);
        const total =
          (res as any).totalItems !== undefined
            ? (res as any).totalItems
            : res.totalElements !== undefined
            ? res.totalElements
            : 0;
        setTotal(total);
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData(page);
    // eslint-disable-next-line
  }, [page]);

  const columns: ColumnsType<any> = [
    {
      title: "ID",
      dataIndex: "scoreHistoryId",
      key: "scoreHistoryId",
      width: 80,
    },
    { title: "Type", dataIndex: "type", key: "type", width: 100 },
    { title: "Amount", dataIndex: "amount", key: "amount", width: 100 },
    {
      title: "Date/Time",
      dataIndex: "dateTime",
      key: "dateTime",
      width: 180,
      render: (v: string) => (v ? new Date(v).toLocaleString() : ""),
    },
  ];

  return (
    <div>
      <Navbar />
      <div
        style={{
          maxWidth: 800,
          margin: "40px auto",
          background: "#fff",
          padding: 24,
          borderRadius: 8,
          boxShadow: "0 2px 8px #eee",
        }}
      >
        <Title level={3}>Lịch sử điểm thưởng</Title>
        <Table
          columns={columns}
          dataSource={data}
          loading={loading}
          rowKey="id"
          pagination={{
            current: page,
            pageSize,
            total,
            onChange: setPage,
            showSizeChanger: false,
          }}
        />
      </div>
    </div>
  );
};

export default HistoryPointPage;
