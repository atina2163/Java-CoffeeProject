//建立訂單明細表
//OrderItemEntity 代表訂單中的一個咖啡品項，對應 MySQL 的 order_items 資料表
/*
 * 訂單明細資料類別：代表訂單中的一個咖啡品項。
 * 1. 對應 MySQL 的 order_items 資料表。
 * 2. 保存明細編號、咖啡名稱、單價與數量。
 * 3. 透過 order_id 連結 orders 資料表的訂單編號。
 * 4. 多筆明細可以屬於同一張訂單。
 * 目前 CoffeeController 透過 OrderItemRepository 存取此資料。
 */
package com.coffeeorder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_items")
public class OrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String coffeeName;

    private int price;

    private int quantity;

    @ManyToOne	//@ManyToOne：多筆咖啡明細可以屬於同一張訂單
    @JoinColumn(name = "order_id", nullable = false) 
    // @JoinColumn：指定以 order_items 的 order_id 欄位，連結 orders 的主鍵 id
    //nullable=false：每筆咖啡明細都必須有所屬的訂單
    
    private OrderEntity order;

    public OrderItemEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getCoffeeName() {
        return coffeeName;
    }

    public void setCoffeeName(String coffeeName) {
        this.coffeeName = coffeeName;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public OrderEntity getOrder() {
        return order;
    }

    public void setOrder(OrderEntity order) {
        this.order = order;
    }
}