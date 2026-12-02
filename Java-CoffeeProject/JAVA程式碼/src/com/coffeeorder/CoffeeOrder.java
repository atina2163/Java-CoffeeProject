package com.coffeeorder;

public class CoffeeOrder {
	//建立四個欄位
	//定義訂單資料的類別
	//private 限制欄位只能由這個類別內部直接存取
	private int orderId;	//訂單編號
    private String coffeeName; //咖啡名稱
    private int price;	//單價
    private int quantity;	//數量
    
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
}