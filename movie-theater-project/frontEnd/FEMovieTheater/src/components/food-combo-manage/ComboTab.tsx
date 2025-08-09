import React, { useState } from "react";
import { Button, Space, Input } from "antd";
import { DeleteOutlined, PlusOutlined } from "@ant-design/icons";
import { CiEdit } from "react-icons/ci";
import ManageTable from "../ManageTable";
import AddComboModal from "./AddComboModal.tsx";
import EditComboModal from "./EditComboModal.tsx";
import { ComboResponse } from "../../interfaces/index.ts";

const { Search } = Input;

type ComboHook = ReturnType<typeof import("../../hooks/index.ts").useFoodCombo>;

interface Props {
  hook: ComboHook;
}

const ComboTab: React.FC<Props> = ({ hook }) => {
  const { isLoading, combos, deleteCombo, fetchAllCombo } = hook;
  const [search, setSearch] = useState("");
  const filtered = combos?.filter((c) =>
    c.name?.toLowerCase().includes(search.toLowerCase())
  );

  const [addVisible, setAddVisible] = useState(false);
  const [editVisible, setEditVisible] = useState(false);
  const [editId, setEditId] = useState<string | null>(null);

  const reload = () => fetchAllCombo();

  const columns = [
    {
      title: "",
      key: "delete",
      width: 50,
      fixed: "left",
      render: (record: ComboResponse) => (
        <Button
          type="text"
          icon={<DeleteOutlined style={{ color: "#ff4d4f" }} />}
          className="delete-button"
          style={{ visibility: "hidden" }}
          onClick={() => deleteCombo(record.comboId.toString())}
        />
      ),
    },
    { title: "ID", dataIndex: "comboId", key: "comboId", width: 80 },
    { title: "Tên combo", dataIndex: "name", key: "name", width: 180 },
    {
      title: "Giá",
      dataIndex: "price",
      key: "price",
      width: 100,
      render: (price: number) => price.toLocaleString("vi-VN") + "đ",
    },
    {
      title: "Số lượng",
      dataIndex: "quantityAvailable",
      key: "quantityAvailable",
      width: 120,
    },
    {
      title: "Mô tả",
      dataIndex: "description",
      key: "description",
      width: 200,
    },
    {
      title: "Action",
      key: "action",
      width: 120,
      render: (_: any, record: ComboResponse) => (
        <Space>
          <Button
            type="text"
            icon={<CiEdit style={{ color: "#ffcd4d" }} />}
            className="edit-button"
            onClick={() => {
              setEditId(String(record.comboId));
              setEditVisible(true);
            }}
          >
            Edit
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <>
      <div
        style={{
          marginBottom: 16,
          display: "flex",
          justifyContent: "space-between",
        }}
      >
        <Search
          placeholder="Tìm combo..."
          onSearch={setSearch}
          style={{ width: 300 }}
          allowClear
        />
        <Button
          icon={<PlusOutlined />}
          type="primary"
          onClick={() => setAddVisible(true)}
        >
          Thêm Combo
        </Button>
      </div>
      <ManageTable
        columns={columns as any}
        filteredList={filtered}
        loading={isLoading}
      />

      <AddComboModal
        onClose={() => {
          setAddVisible(false);
          reload();
        }}
        visible={addVisible}
      />
      {editId && (
        <EditComboModal
          comboId={editId}
          onClose={() => {
            setEditVisible(false);
            reload();
          }}
          visible={editVisible}
        />
      )}
    </>
  );
};

export default ComboTab;
