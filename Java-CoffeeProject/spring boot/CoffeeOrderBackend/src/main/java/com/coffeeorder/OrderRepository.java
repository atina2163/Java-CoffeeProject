/*
 * 訂單主資料的存取介面：
 * 1. 透過 OrderEntity 操作 MySQL 的 orders 資料表。
 * 2. 提供儲存、查詢、更新與刪除訂單的方法。
 * 3. 訂單主鍵 id 的 Java 型別為 Long。
 * 目前 CoffeeController 使用此介面處理訂單主資料。
 */
package com.coffeeorder;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface OrderRepository
        extends JpaRepository<OrderEntity, Long> {
	
	// 查詢指定會員的訂單，依訂單編號由新到舊排列
	List<OrderEntity> findByMemberIdOrderByIdDesc(Long memberId);
	
    // 以下方法由 JpaRepository 提供，不需要在這裡另外撰寫：
    // save(order)：新增訂單，或更新既有訂單
    // findAll()：查詢所有訂單
    // findById(id)：依訂單編號查詢
    // existsById(id)：檢查訂單是否存在
    // deleteById(id)：依訂單編號刪除
}