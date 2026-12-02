//用來傳遞點餐資料
//用來傳遞訂單中「一個咖啡品項」的資料，並計算該品項的小計
/*
 * 咖啡品項資料傳遞類別：
 * 1. 接收前台傳來的咖啡名稱、單價與數量。
 * 2. 將查詢到的訂單品項資料回傳給店員後台。
 * 3. 保存訂單編號與明細編號，供辨識所屬訂單及品項。
 * 4. 計算單一品項的小計：單價 × 數量。
 * 本類別本身不負責操作資料庫。
 */
package com.coffeeorder;

public class CoffeeOrder {
	// 建立五個欄位，保存一個咖啡品項的資料
	//定義訂單資料的類別
	//private 限制欄位只能由這個類別內部直接存取
	private int orderId;	//訂單編號
    private String coffeeName; //咖啡名稱
    private int price;	//單價
    private int quantity;	//數量
    private Long itemId; // 訂單明細編號
    
    // 無參數建構子：讓 Spring Boot 可以建立訂單物件
    public CoffeeOrder() {
    }
    
    //建立建構子(需與類別名稱相同),分別放入四個參數
    public CoffeeOrder(int orderId, String coffeeName, int price, int quantity) {
        this.orderId = orderId; //this表示目前物件的欄位
        						//未來建立訂單時，傳入編號 1001，建構子就會把 1001 存進this的欄位裡
        this.coffeeName = coffeeName;
        this.price = price;
        this.quantity = quantity;
    }
    // 計算單筆咖啡訂單的總金額
    public int getTotalPrice() {
        return price * quantity;
    //這個方法未來可以用在我們的咖啡訂單網頁，讓 Java 後端負責計算金額
    }
    // 取得咖啡名稱
    public String getCoffeeName() {
        return coffeeName;
    }

    // 取得咖啡單價
    public int getPrice() {
        return price;
    }

    // 取得購買數量
    public int getQuantity() {
        return quantity;
    }
    public int getOrderId() {
        return orderId;
    }
    //*加入Setter方法
    //Spring Boot就能透過Jackson將JSON轉換成Java物件
    // 設定訂單編號
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    // 設定咖啡名稱
    public void setCoffeeName(String coffeeName) {
        this.coffeeName = coffeeName;
    }

    // 設定單價
    public void setPrice(int price) {
        this.price = price;
    }

    // 設定數量
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
 // 取得訂單明細編號
    public Long getItemId() {
        return itemId;
    }

    // 設定訂單明細編號
    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }
}