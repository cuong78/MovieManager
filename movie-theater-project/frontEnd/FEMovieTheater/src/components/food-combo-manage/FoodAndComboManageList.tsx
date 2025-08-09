import React, { useEffect } from "react";
import { Tabs } from "antd";
import FoodTab from "./FoodTab.tsx";
import ComboTab from "./ComboTab.tsx";
import { useFood, useFoodCombo } from "../../hooks/index.ts";

const { TabPane } = Tabs;

const FoodAndComboManageContainer: React.FC = () => {
  const foodHook = useFood();
  const comboHook = useFoodCombo();

  useEffect(() => {
    foodHook.fetchAllFoods();
  }, []);
  useEffect(() => {
    comboHook.fetchAllCombo();
  }, []);

  return (
    <Tabs defaultActiveKey="food" type="card">
      <TabPane tab="Món Ăn" key="food">
        <FoodTab hook={foodHook} />
      </TabPane>
      <TabPane tab="Combo Đồ Ăn" key="combo">
        <ComboTab hook={comboHook} />
      </TabPane>
    </Tabs>
  );
};

export default FoodAndComboManageContainer;
