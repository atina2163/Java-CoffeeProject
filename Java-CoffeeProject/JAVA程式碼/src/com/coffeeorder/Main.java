package com.coffeeorder; //套件宣告
						//告訴 Java，這個程式屬於 com.coffeeorder 套件，方便管理專案中的類別。
import java.util.ArrayList;
public class Main {	
                     
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		System.out.println("歡迎使用咖啡預訂與訂單管理系統！");
		
		//建立訂單清單
		//指定清單存放 CoffeeOrder 物件,然後建立一個新的空清單
		 ArrayList<CoffeeOrder> orders = new ArrayList<>();
		
		CoffeeOrder order1 = new CoffeeOrder(1001, "拿鐵", 120, 2); //CoffeeOrder(...)呼叫建構子，傳入訂單資料
		//當Java執行 new CoffeeOrder(...) 時,就會呼叫之前建立的 Constructor，將四個值存入新物件的欄位
		
		CoffeeOrder order2 = new CoffeeOrder(1002, "美式咖啡", 90, 1); //建立第二筆訂單
        CoffeeOrder order3 = new CoffeeOrder(1003, "卡布奇諾", 130, 3); //建立第三筆訂單
		
        //把每筆訂單都加入清單
		orders.add(order1);//把 order1 參照的咖啡訂單物件加入 orders 清單。
		orders.add(order2);
        orders.add(order3);//每呼叫一次 add()，就會將一筆訂單加入清單的尾端
        //order1、order2、order3 是三個變數，而 orders 是集中管理這三筆訂單的清單
		//**之後我們會讓使用者自行輸入訂單資料，而不是每次都在程式碼中手動建立訂單
        
        System.out.println("目前訂單總筆數：" + orders.size());
        //size() 是 ArrayList 提供的方法，可以回傳清單目前有多少個元素
        //這裡的orders.size()是取得清單中的訂單筆數
        //*使用 orders.size() 時，數字是程式從清單中取得的，不是我們手動填入
        
       // 顯示第一筆訂單的總金額
       //getTotalPrice()：呼叫我們剛剛寫的金額計算方法
       System.out.println("第一筆訂單金額：" + order1.getTotalPrice() + " 元");
       
       // 使用 for-each 迴圈計算每筆訂單金額
       for (CoffeeOrder order : orders) { //orders存放三筆訂單的 ArrayList
           System.out.println("訂單金額：" + order.getTotalPrice() + " 元");
       }
	}

}
