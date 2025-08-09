import React from 'react';
import { Card, Button, Row, Col, InputNumber, Tag, Tabs } from 'antd';
import { PlusOutlined, MinusOutlined, ShoppingCartOutlined } from '@ant-design/icons';
import {FoodResponse, ComboResponse, SelectedFoodItems, SelectedFoodCombos} from '../../interfaces/modules/food.ts';
import styles from './FoodSelection.module.css';

interface FoodSelectionProps {
  selectedFoodItems: SelectedFoodItems[];
  onFoodItemSelection: (foods: SelectedFoodItems[]) => void;
  selectedFoodCombos: SelectedFoodCombos[];
  onFoodComboSelection: (foods: SelectedFoodCombos[]) => void;
  foodItems: FoodResponse[];
  comboItems: ComboResponse[];
}

const FoodSelection: React.FC<FoodSelectionProps> = ({selectedFoodItems,
                                                       onFoodItemSelection,
                                                       selectedFoodCombos,
                                                       onFoodComboSelection,
                                                       foodItems, comboItems
}) => {

  const getSelectedQuantity = (id: number, type: 'food' | 'combo') => {
    if (type === 'food') {
      const item = selectedFoodItems.find(food => food.foodItem.foodItemId === id);
      return item ? item.quantity : 0;
    }else {
        const item = selectedFoodCombos.find(combo => combo.foodCombo.comboId === id);
        return item ? item.quantity : 0;
    }
  };

  const updateFoodQuantity = (id: number, name: string, price: number, type: 'food' | 'combo', quantity: number) => {
    if (type === 'food') {
      let updated = [...selectedFoodItems];
      const index = updated.findIndex(item => item.foodItem.foodItemId === id);

      if (quantity === 0) {
        if (index !== -1) updated.splice(index, 1);
      } else {
        const newItem: SelectedFoodItems = {
          foodItem: { foodItemId: id, name, price, quantityAvailable: 0, imageUrl: '' },
          quantity,
        };

        if (index !== -1) {
          updated[index] = newItem;
        } else {
          updated.push(newItem);
        }
      }

      onFoodItemSelection(updated);
    } else {
      let updated = [...selectedFoodCombos];
      const index = updated.findIndex(item => item.foodCombo.comboId === id);

      if (quantity === 0) {
        if (index !== -1) updated.splice(index, 1);
      } else {
        const newItem: SelectedFoodCombos = {
          foodCombo: {
            comboId: id,
            name,
            price,
            limitedQuantity: false,
            quantityAvailable: 0,
            description: null,
            imageUrl: '',
          },
          quantity,
        };

        if (index !== -1) {
          updated[index] = newItem;
        } else {
          updated.push(newItem);
        }
      }

      onFoodComboSelection(updated);
    }
  };


  const handleQuantityChange = (id: number, name: string, price: number, type: 'food' | 'combo', change: number) => {
    const currentQuantity = getSelectedQuantity(id, type);
    const newQuantity = Math.max(0, currentQuantity + change);
    updateFoodQuantity(id, name, price, type, newQuantity);
  };

  const renderFoodItem = (item: FoodResponse) => {
    const quantity = getSelectedQuantity(item.foodItemId, 'food');
    const isOut = item.quantityAvailable === 0;
    return (
        <Col xs={24} sm={12} md={8} lg={6} xl={6} key={item.foodItemId}>
          <Card className={`${styles.foodCard} ${isOut ? styles.outOfStock : ''}`}>
            <div className={styles.foodInfo}>
              <img style={{width: '100%', objectFit: 'cover'}}
                   src={item.imageUrl} alt={"image"}/>
              <h4 className={styles.foodName}>{item.name}</h4>
              <div className={styles.foodPrice}>{item.price.toLocaleString('vi-VN')} đ</div>
              {/*<div className={styles.stockInfo}>Available: {item.quantityAvailable}</div>*/}
              <div className={styles.quantityControls}>
                <Button
                    type="text"
                    icon={<MinusOutlined />}
                    onClick={() => handleQuantityChange(item.foodItemId, item.name, item.price, 'food', -1)}
                    disabled={quantity === 0 || isOut}
                />
                <InputNumber
                    min={0}
                    max={item.quantityAvailable}
                    value={quantity}
                    onChange={v => updateFoodQuantity(item.foodItemId, item.name, item.price, 'food', v || 0)}
                    disabled={isOut}
                />
                <Button
                    type="text"
                    icon={<PlusOutlined />}
                    onClick={() => handleQuantityChange(item.foodItemId, item.name, item.price, 'food', 1)}
                    disabled={quantity >= item.quantityAvailable || isOut}
                />
              </div>
            </div>
          </Card>
        </Col>
    );
  };

  const renderComboItem = (item: ComboResponse) => {
    const quantity = getSelectedQuantity(item.comboId, 'combo');
    const isOut = item.quantityAvailable === 0;
    return (
        <Col xs={24} sm={12} md={8} lg={6} xl={6} key={item.comboId}>
          <Card className={`${styles.foodCard} ${styles.comboCard} ${isOut ? styles.outOfStock : ''}`}>
            <div className={styles.foodImage}>
              <img style={{width: '100%', objectFit: 'cover'}}
                  src={item.imageUrl}
                  alt={item.name}
              />
              {item.limitedQuantity && <Tag className={styles.limitedTag} color="orange">Limited</Tag>}
              {isOut && (
                  <div className={styles.outOfStockOverlay}><span>Out of Stock</span></div>
              )}
            </div>
            <div className={styles.foodInfo}>
              <h4 className={styles.foodName}>{item.name}</h4>
              <div className={styles.foodPrice}>{item.price.toLocaleString('vi-VN')} đ</div>
              {item.description && <div className={styles.comboDescription}>{item.description}</div>}
              {/*<div className={styles.stockInfo}>Available: {item.quantityAvailable}</div>*/}
              <div className={styles.quantityControls}>
                <Button
                    type="text"
                    icon={<MinusOutlined />}
                    onClick={() => handleQuantityChange(item.comboId, item.name, item.price, 'combo', -1)}
                    disabled={quantity === 0 || isOut}
                />
                <InputNumber
                    min={0}
                    max={item.quantityAvailable}
                    value={quantity}
                    onChange={v => updateFoodQuantity(item.comboId, item.name, item.price, 'combo', v || 0)}
                    disabled={isOut}
                />
                <Button
                    type="text"
                    icon={<PlusOutlined />}
                    onClick={() => handleQuantityChange(item.comboId, item.name, item.price, 'combo', 1)}
                    disabled={quantity >= item.quantityAvailable || isOut}
                />
              </div>
            </div>
          </Card>
        </Col>
    );
  };

  const tabItems = [
    {
      key: 'individual',
      label: (<span><ShoppingCartOutlined /> Individual Items ({foodItems.length})</span>),
      children: <Row gutter={[16, 16]}>{foodItems.map(renderFoodItem)}</Row>
    },
    {
      key: 'combos',
      label: (<span><ShoppingCartOutlined /> Combo Deals ({comboItems.length})</span>),
      children: <Row gutter={[16, 16]}>{comboItems.map(renderComboItem)}</Row>
    }
  ];

  return (
      <div className={styles.foodSelection}>
        <Card className={styles.foodMenu}>
          <Tabs items={tabItems} className={styles.foodTabs} />
        </Card>
      </div>
  );
};

export default FoodSelection;