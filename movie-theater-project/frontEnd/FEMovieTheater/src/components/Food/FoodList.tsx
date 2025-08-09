import React, { useEffect } from "react";
import { useFood } from "../../hooks/modules/useFood.ts";
import { useFoodCombo } from "../../hooks/modules/useFoodCombo.ts";
import { FoodResponse, ComboResponse } from "../../interfaces/modules/food.ts";
import {Card, Spin, Empty, Col, Tag} from "antd";
import styles from "./FoodSelection.module.css";
import {useAuthContext} from "../../context/AuthContext.tsx";
import {useNavigate} from "react-router-dom";

const FoodCard: React.FC<{ food: FoodResponse}> = ({ food }) => (
    <Col xs={24} sm={12} md={8} lg={6} xl={6} key={food.foodItemId}>
        <Card className={`${styles.foodCard} ${food.quantityAvailable <= 0 ? styles.outOfStock : ''}`}>
            <div className={styles.foodInfo}>
                <img style={{width: '100%', objectFit: 'cover'}}
                     src={food.imageUrl} alt={"image"}/>
                <h4 className={styles.foodName}>{food.name}</h4>
                <div className={styles.foodPrice}>{food.price.toLocaleString('vi-VN')} đ</div>
            </div>
        </Card>
    </Col>
);

const ComboCard: React.FC<{ combo: ComboResponse }> = ({ combo }) => (
    <Col xs={24} sm={12} md={8} lg={6} xl={6} key={combo.comboId}>
        <Card className={`${styles.foodCard} ${styles.comboCard} ${combo.quantityAvailable <= 0 ? styles.outOfStock : ''}`}>
            <div className={styles.foodImage}>
                <img style={{width: '100%', objectFit: 'cover'}}
                     src={combo.imageUrl}
                     alt={combo.name}
                />
                {combo.limitedQuantity && <Tag className={styles.limitedTag} color="orange">Limited</Tag>}
            </div>
            <div className={styles.foodInfo}>
                <h4 className={styles.foodName}>{combo.name}</h4>
                <div className={styles.foodPrice}>{combo.price.toLocaleString('vi-VN')} đ</div>
                {combo.description && <div className={styles.comboDescription}>{combo.description}</div>}
                {/*<div className={styles.stockInfo}>Available: {item.quantityAvailable}</div>*/}
            </div>
        </Card>
    </Col>
);


const FoodList: React.FC = () => {
    const { isLoading: foodLoading, foods, fetchAllFoods } = useFood();
    const { isLoading: comboLoading, combos, fetchAllCombo } = useFoodCombo();
    const {user} = useAuthContext();
    const navigate = useNavigate();

    useEffect(() => {
        fetchAllFoods().then();
        fetchAllCombo().then();
    }, []);

    return (
        <div style={{ padding: 24 }}>
            <h2>Food Items</h2>
            {foodLoading ? (
                <Spin />
            ) : foods.length === 0 ? (
                <Empty description="No food items" />
            ) : (
                <div style={{ display: "flex", flexWrap: "wrap" }} onClick={() => {
                    if (user?.roles.includes('ROLE_EMPLOYEE')) {
                        navigate('booking/food-only')
                    }
                }}>
                    {foods.map((food) => (
                        <FoodCard key={food.foodItemId} food={food}/>
                    ))}
                </div>
            )}

            <h2 style={{ marginTop: 32 }}>Combos</h2>
            {comboLoading ? (
                <Spin />
            ) : combos.length === 0 ? (
                <Empty description="No combos" />
            ) : (
                <div style={{ display: "flex", flexWrap: "wrap" }} onClick={() => {
                    if (user?.roles.includes('ROLE_EMPLOYEE')) {
                        navigate('booking/food-only')
                    }
                }}>
                    {combos.map((combo) => (
                        <ComboCard key={combo.comboId} combo={combo}/>
                    ))}
                </div>
            )}
        </div>
    );
};

export default FoodList;