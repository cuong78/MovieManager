import React from "react";
import FoodList from "../../components/Food/FoodList";
import { ComponentTitle } from "../../components/common/Text.tsx";
import UserLayout from "../../layouts/UserLayout/UserLayout.tsx";

const FoodComboPage: React.FC = () => (
  <UserLayout>
    <ComponentTitle text="Food & Combos" />
    <div style={{ display: "flex", width: "100%", justifyContent: "center" }}>
      <div style={{ width: "60%" }}>
        <FoodList />
      </div>
    </div>
  </UserLayout>
);

export default FoodComboPage;
