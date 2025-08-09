import React, { useEffect, useState } from "react";
import CouponTable from "./CouponTable.tsx";
import AddCouponModal from "./AddCouponModal.tsx";
import UpdateCouponModal from "./UpdateCouponModal.tsx";
import {
  useCouponList,
  useCouponCRUD,
  useAvailableCoupons,
  useUnavailableCoupons,
} from "../../hooks/index";

const CouponManageList: React.FC = () => {
  const [activeTab, setActiveTab] = useState<
    "all" | "available" | "unavailable"
  >("all");
  const [searchKeyword, setSearchKeyword] = useState("");
  const [addVisible, setAddVisible] = useState(false);
  const [editVisible, setEditVisible] = useState(false);
  const [editId, setEditId] = useState<string | null>(null);

  const allHook = useCouponList();
  const availHook = useAvailableCoupons();
  const unavailHook = useUnavailableCoupons();
  const crud = useCouponCRUD();

  const fetchData = () => {
    switch (activeTab) {
      case "available":
        return availHook.fetchAvailableCoupons(availHook.page);
      case "unavailable":
        return unavailHook.fetchUnavailableCoupons(unavailHook.page);
      default:
        return allHook.fetchAllCoupons(allHook.page, searchKeyword);
    }
  };

  useEffect(() => {
    fetchData();
  }, [
    activeTab,
    allHook.page,
    availHook.page,
    unavailHook.page,
    searchKeyword,
  ]);

  const handleDelete = async (id: string) => {
    await crud.fetchDeleteCoupon(id);
    fetchData();
  };
  const handleToggle = async (id: string) => {
    await crud.fetchToggleCouponStatus(id);
    fetchData();
  };

  const dataHook =
    activeTab === "available"
      ? availHook
      : activeTab === "unavailable"
      ? unavailHook
      : allHook;

  return (
    <>
      <CouponTable
        activeTab={activeTab}
        onTabChange={(key) =>
          setActiveTab(key as "all" | "available" | "unavailable")
        }
        onSearch={setSearchKeyword}
        onAdd={() => setAddVisible(true)}
        onEdit={(id: any) => {
          setEditId(id);
          setEditVisible(true);
        }}
        onDelete={handleDelete}
        onToggle={handleToggle}
        coupons={dataHook.coupons}
        loading={dataHook.isLoading}
        page={dataHook.page}
        pageSize={dataHook.pageSize}
        total={dataHook.total}
        onPageChange={(p: any, s: any) => {
          dataHook.setPage(p);
          dataHook.setPageSize(s);
        }}
      />

      <AddCouponModal
        visible={addVisible}
        onClose={() => {
          setAddVisible(false);
          fetchData();
        }}
      />
      <UpdateCouponModal
        visible={editVisible}
        couponId={editId}
        onClose={() => {
          setEditVisible(false);
          fetchData();
        }}
      />
    </>
  );
};
export default CouponManageList;
