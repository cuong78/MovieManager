import React, { useState } from "react";
import { Button, Space, Input } from "antd";
import { DeleteOutlined, PlusOutlined } from "@ant-design/icons";
import { CiEdit } from "react-icons/ci";
import ManageTable from "../ManageTable.tsx";
import AddFoodModal from "./AddFoodModal.tsx";
import EditFoodModal from "./EditFoodModal.tsx";
import { FoodResponse } from "../../interfaces/index.ts";

const { Search } = Input;

type FoodHook = ReturnType<typeof import("../../hooks/index.ts").useFood>;

interface Props {
  hook: FoodHook;
}

const FoodTab: React.FC<Props> = ({ hook }) => {
  const { isLoading, foods, deleteFood, fetchAllFoods } = hook;
  const [search, setSearch] = useState("");
  const filtered = foods?.filter((f) =>
    f.name?.toLowerCase().includes(search.toLowerCase())
  );

  const [addVisible, setAddVisible] = useState(false);
  const [editVisible, setEditVisible] = useState(false);
  const [editId, setEditId] = useState<string | null>(null);

  const reload = () => fetchAllFoods();

  const columns = [
    {
      title: "",
      key: "delete",
      width: 50,
      fixed: "left",
      render: (record: FoodResponse) => (
        <Button
          type="text"
          icon={<DeleteOutlined style={{ color: "#ff4d4f" }} />}
          className="delete-button"
          style={{ visibility: "hidden" }}
          onClick={() => deleteFood(record.foodItemId.toString())}
        />
      ),
    },
    { title: "ID", dataIndex: "foodItemId", key: "foodItemId", width: 80 },
    { title: "Tên món", dataIndex: "name", key: "name", width: 180 },
    {
      title: "Giá bán",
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
      title: "Action",
      key: "action",
      width: 120,
      render: (_: any, record: FoodResponse) => (
        <Space>
          <Button
            type="text"
            icon={<CiEdit style={{ color: "#ffcd4d" }} />}
            className="edit-button"
            onClick={() => {
              setEditId(String(record.foodItemId));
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
          placeholder="Tìm món..."
          onSearch={setSearch}
          style={{ width: 300 }}
          allowClear
        />
        <Button
          icon={<PlusOutlined />}
          type="primary"
          onClick={() => setAddVisible(true)}
        >
          Thêm Món
        </Button>
      </div>
      <ManageTable
        columns={columns as any}
        filteredList={filtered}
        loading={isLoading}
      />

      <AddFoodModal
        visible={addVisible}
        onClose={() => {
          setAddVisible(false);
          reload();
        }}
      />
      {editId && (
        <EditFoodModal
          visible={editVisible}
          foodId={editId}
          onClose={() => {
            setEditVisible(false);
            reload();
          }}
        />
      )}
    </>
  );
};

export default FoodTab;
