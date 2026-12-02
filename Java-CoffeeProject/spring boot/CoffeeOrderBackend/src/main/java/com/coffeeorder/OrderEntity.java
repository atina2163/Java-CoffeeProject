//OrderEntity 代表的是一整張訂單，不是一杯咖啡
/*
 * 訂單主資料類別：代表一整張訂單。
 * 1. 對應 MySQL 的 orders 資料表。
 * 2. 保存訂單編號、整張訂單總金額與製作狀態。
 * 3. 訂單編號由資料庫自動產生。
 * 4. 目前 CoffeeController 透過 OrderRepository 存取此資料。
 * 各咖啡品項的明細由 OrderItemEntity 表示。
 */
package com.coffeeorder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //id：由 MySQL 自動產生的訂單主鍵

    private int totalAmount; //totalAmount：這張訂單的總金額

    private String status; //status：訂單目前的製作狀態
    
    @Column(name = "member_id")
    private Long memberId; //這張訂單所屬的會員編號，舊訂單可以沒有會員
    
    public OrderEntity() {
    }

    public Long getId() {
        return id;
    }

    public int getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(int totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }
}