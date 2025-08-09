import React, { useCallback, useEffect, useState } from "react";
import AutoLayout from "../../layouts/Layout.tsx";
import { ConfigProvider } from "antd";
import styles from "./module-css/SeatAndFoodPage.module.css";
import {
  SelectedFoodCombos,
  SelectedFoodItems,
} from "../../interfaces/modules/food.ts";
import { useFood } from "../../hooks/modules/useFood.ts";
import { useFoodCombo } from "../../hooks/modules/useFoodCombo.ts";
import FoodSelection from "../../components/Food/FoodSelection.tsx";
import { FoodBookingSection } from "../../components/Booking/BookingSummary.tsx";

const OnlyFoodBookingPage: React.FC = () => {
  const { foods, fetchAllFoods } = useFood();
  const { combos, fetchAllCombo } = useFoodCombo();

  const [selectedFoodItems, setSelectedFoodItems] = useState<
    SelectedFoodItems[]
  >([]);
  const [selectedFoodCombos, setSelectedFoodCombos] = useState<
    SelectedFoodCombos[]
  >([]);

  useEffect(() => {
    fetchAllFoods().then();
    fetchAllCombo().then();
  }, []);

  const handleFoodItemSelection = useCallback((items: SelectedFoodItems[]) => {
    setSelectedFoodItems(items);
  }, []);

  const handleFoodComboSelection = useCallback(
    (combos: SelectedFoodCombos[]) => {
      setSelectedFoodCombos(combos);
    },
    []
  );

  return (
    <AutoLayout
      child={
        <ConfigProvider
          theme={{ token: { colorPrimary: "#1890ff", borderRadius: 8 } }}
        >
          <div className={styles.app}>
            <div className={styles.container}>
              <div className={styles.mainContent}>
                <div className={styles.leftColumn}>
                  <FoodSelection
                    foodItems={foods}
                    comboItems={combos}
                    selectedFoodItems={selectedFoodItems}
                    onFoodItemSelection={handleFoodItemSelection}
                    selectedFoodCombos={selectedFoodCombos}
                    onFoodComboSelection={handleFoodComboSelection}
                  />
                </div>
                <div className={styles.rightColumn}>
                  <FoodBookingSection
                    selectedFoodItems={selectedFoodItems}
                    selectedFoodCombos={selectedFoodCombos}
                  />
                </div>
              </div>
            </div>
          </div>
        </ConfigProvider>
      }
    />
  );
};

export default OnlyFoodBookingPage;
