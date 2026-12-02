//建立MySQL訂單資料表
//對應的是 MySQL 的 coffee_orders 資料表，保存咖啡名稱、單價、數量及製作狀態。
/*
 * 咖啡訂單資料庫對應類別：
 * 1. 對應 MySQL 的 coffee_orders 資料表。
 * 2. 保存編號、咖啡名稱、單價、數量與製作狀態。
 * 3. 編號 id 由資料庫自動產生。
 * 目前 CoffeeController 的訂單流程未使用此類別，先保留。
 */
package com.coffeeorder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity //告訴JPA:這個類別要對應資料庫資料表
@Table(name = "coffee_orders") //指定資料表名稱
public class CoffeeOrderEntity {

    @Id	//指定主鍵
    @GeneratedValue(strategy = GenerationType.IDENTITY)	//@GeneratedValue讓資料庫自動產生 ID
    private Long id;

    private String coffeeName;	//咖啡名稱

    private int price; //單價

    private int quantity; //數量

    private String status;	//製作狀態

    public CoffeeOrderEntity() {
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}