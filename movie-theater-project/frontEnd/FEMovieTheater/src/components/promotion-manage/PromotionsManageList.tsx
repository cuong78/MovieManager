import React, { useEffect, useState } from "react";
import PromotionTable from "./PromotionTable.tsx";
import AddPromotionModal from "./AddPromotionModal.tsx";
import UpdatePromotionModal from "./UpdatePromotionModal.tsx";
import PromotionDetailModal from "./PromotionDetailModal.tsx";
import { usePromotionList, usePromotionCRUD } from "../../hooks/index.ts";

const PromotionsManageContainer: React.FC = () => {
  const {
    fetchAllPromotions,
    togglePromotionStatus,
    fetchAvailablePromotions,
    fetchUnavailablePromotions,
    fetchSearchPromotions,
    isLoading,
    promotions,
    total,
  } = usePromotionList();
  const {
    fetchPromotionDetail,
    promotionDetail,
    isLoading: loadingDetail,
  } = usePromotionCRUD();

  const [currentPage, setCurrentPage] = useState(1);
  const [activeTab, setActiveTab] = useState<
    "all" | "available" | "unavailable"
  >("all");
  const [addVisible, setAddVisible] = useState(false);
  const [editVisible, setEditVisible] = useState(false);
  const [detailVisible, setDetailVisible] = useState(false);
  const [selectedId, setSelectedId] = useState<string | null>(null);

  useEffect(() => {
    fetchAllPromotions(0);
  }, []);

  // Tab change
  const fetchByTab = async (tab: typeof activeTab) => {
    setActiveTab(tab);
    setCurrentPage(1);
    switch (tab) {
      case "available":
        await fetchAvailablePromotions();
        break;
      case "unavailable":
        await fetchUnavailablePromotions();
        break;
      default:
        await fetchAllPromotions(0);
    }
  };

  const handleTabChange = (key: string) => {
    if (key === "all" || key === "available" || key === "unavailable") {
      fetchByTab(key);
    } else {
      console.warn("Invalid tab key:", key);
    }
  };

  const handleSearch = async (keyword: string) => {
    if (keyword) {
      fetchSearchPromotions(keyword, 0, 10);
    } else {
      fetchAllPromotions(0, 10);
    }
  };

  // Page change
  const handlePageChange = (page: number) => {
    setCurrentPage(page);
    fetchAllPromotions(page - 1);
  };

  // Refresh
  const reload = () => fetchAllPromotions(currentPage - 1);

  return (
    <>
      <PromotionTable
        promotions={promotions}
        loading={isLoading}
        total={total}
        currentPage={currentPage}
        activeTab={activeTab}
        onTabChange={handleTabChange}
        onSearch={handleSearch}
        onPageChange={handlePageChange}
        onAdd={() => setAddVisible(true)}
        onEdit={(id: any) => {
          setSelectedId(id);
          setEditVisible(true);
        }}
        onDetail={async (id: any) => {
          await fetchPromotionDetail(id);
          setDetailVisible(true);
        }}
        onToggleStatus={async (id: any) => {
          await togglePromotionStatus(id);
          reload();
        }}
      />

      <AddPromotionModal
        visible={addVisible}
        onClose={() => {
          setAddVisible(false);
          reload();
        }}
      />
      <UpdatePromotionModal
        visible={editVisible}
        promotionId={selectedId}
        onClose={() => {
          setEditVisible(false);
          reload();
        }}
      />
      <PromotionDetailModal
        visible={detailVisible}
        detail={promotionDetail}
        loading={loadingDetail}
        onClose={() => setDetailVisible(false)}
      />
    </>
  );
};
export default PromotionsManageContainer;
