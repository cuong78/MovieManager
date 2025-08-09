import React, { useEffect, useState } from "react";
import ProgramTable from "./ProgramTable.tsx";
import TierListModal from "./TierListModal.tsx";
import EditTierModal from "./EditTierModal.tsx";
import { useLoyaltyList } from "../../hooks/index.ts";

const LoyaltyManageContainer: React.FC = () => {
  const { loyalties, isLoading, fetchAllLoyalties, pageSize } =
    useLoyaltyList();
  const [selectedProgram, setSelectedProgram] = useState(null);
  const [tierModalVisible, setTierModalVisible] = useState(false);
  const [editTierId, setEditTierId] = useState<number | null>(null);

  useEffect(() => {
    fetchAllLoyalties();
  }, []);

  const showTiers = (program: any) => {
    setSelectedProgram(program);
    setTierModalVisible(true);
  };
  const closeTiers = () => {
    setTierModalVisible(false);
    setSelectedProgram(null);
  };
  const startEditTier = (tierId: any) => {
    setEditTierId(tierId);
  };
  const closeEditTier = () => {
    setEditTierId(null);
  };

  return (
    <>
      <ProgramTable
        data={loyalties}
        loading={isLoading}
        pageSize={pageSize}
        onViewTiers={showTiers}
      />

      <TierListModal
        visible={tierModalVisible}
        program={selectedProgram}
        onClose={closeTiers}
        onEditTier={startEditTier}
      />

      <EditTierModal
        visible={editTierId !== null}
        tierId={editTierId}
        onClose={closeEditTier}
      />
    </>
  );
};
export default LoyaltyManageContainer;
