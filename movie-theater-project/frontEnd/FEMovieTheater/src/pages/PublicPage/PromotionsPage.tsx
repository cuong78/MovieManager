import React, { useEffect } from "react";
import UserLayout from "../../layouts/UserLayout/UserLayout";
import { ComponentTitle } from "../../components/common/Text";
import { usePromotionList } from "../../hooks/modules/usePromotion.ts";
import PromotionList from "../../components/promotion/PromotionCard";

const PromotionsPage: React.FC = () => {
  const {
    total,
    upcomingOrAvailablePromotions,
    fetchUpcomingOrAvailablePromotions,
  } = usePromotionList();

  useEffect(() => {
    fetchUpcomingOrAvailablePromotions().then();
  }, []);

  return (
    <UserLayout
      children={
        <>
          <div
            style={{ justifyContent: "center", display: "flex", width: "100%" }}
          >
            <div style={{ width: "70%" }}>
              <ComponentTitle text="Promotions" />
              <PromotionList
                promotions={upcomingOrAvailablePromotions}
                total={total}
              />
            </div>
          </div>
        </>
      }
    />
  );
};

export default PromotionsPage;
