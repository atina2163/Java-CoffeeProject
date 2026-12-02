//OrderItemRepository 負責操作 order_items 訂單明細資料表，目前 CoffeeController 有使用它
/*
 * 訂單明細資料的存取介面：
 * 1. 透過 OrderItemEntity 操作 order_items 資料表。
 * 2. 繼承 JpaRepository 提供的儲存、查詢與刪除等方法。
 * 3. findByOrderId：查詢指定訂單的所有明細。
 * 4. deleteByOrderId：刪除指定訂單的所有明細。
 * 目前 CoffeeController 使用此介面處理訂單明細。
 */
package com.coffeeorder;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository
        extends JpaRepository<OrderItemEntity, Long> {

    List<OrderItemEntity> findByOrderId(Long orderId);//根據訂單 ID，找出這張訂單包含的所有咖啡商品
    
 // 根據訂單 ID，刪除這張訂單的所有咖啡明細
    void deleteByOrderId(Long orderId);
    
}
