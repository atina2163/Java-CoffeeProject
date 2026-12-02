//提供新增、查詢、更新及刪除資料的方法
//CoffeeOrderRepository.java 負責透過 CoffeeOrderEntity，操作 coffee_orders 資料表
/*
 * 操作 coffee_orders 資料表的介面。
 * 目前 CoffeeController 未使用；
 * 現行訂單流程使用 OrderRepository 與 OrderItemRepository。
 * 先保留，待確認專案其他地方沒有使用後，再考慮移除。
 */
package com.coffeeorder;

import org.springframework.data.jpa.repository.JpaRepository;


//interface定義Java介面

public interface CoffeeOrderRepository
        extends JpaRepository<CoffeeOrderEntity, Long> {
				//JpaRepository:Spring Data JPA 提供的資料庫操作介面
				//CoffeeOrderEntity:指定要操作的資料庫實體
				//Long:指定主鍵 id 的資料型別
}

/*Spring Data JPA 已經提供的方法，不需要自己寫 SQL

repository.save(order);     // 儲存訂單
repository.findAll();       // 查詢所有資料
repository.findById(1L);    // 查詢指定 ID
repository.deleteById(1L);  // 刪除指定 ID
*/