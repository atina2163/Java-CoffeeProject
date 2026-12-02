//接收網頁送來的 API 請求
//負責接收前台與店員後台的請求，並透過 Repository 查詢、儲存及更新訂單資料。
/*
 * 訂單 API 控制器：
 * 1. 提供後端連線與訂單金額的測試功能。
 * 2. 接收前台購物車，將訂單與品項明細存入 MySQL。
 * 3. 提供店員後台查詢訂單與製作狀態。
 * 4. 處理更新製作狀態、修改品項數量及刪除訂單。
 * 5. 透過 Repository 存取資料庫。
 */
package com.coffeeorder;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.ArrayList;
import java.util.List; //表示一組資料的介面,這裡用它接收多筆CoffeeOrder物件
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.transaction.annotation.Transactional;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController //告訴 Spring Boot 這個類別負責處理網頁請求
@CrossOrigin(origins = "*") // 暫時供本機開發測試使用
public class CoffeeController {

    // 操作 MySQL 的訂單主表
    private final OrderRepository orderRepository;

    // 操作 MySQL 的訂單明細表
    private final OrderItemRepository orderItemRepository;

    // Spring Boot 啟動時自動提供 Repository
    public CoffeeController(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

	
	// 儲存顧客送出的訂單
	private final List<List<CoffeeOrder>> savedOrders = new ArrayList<>();
	//外層 List：儲存不同次送出的訂單
	//內層 List<CoffeeOrder>：每次訂單包含的咖啡品項
	//例如，第一位顧客購買拿鐵和美式，第二位顧客購買卡布奇諾，就會分成兩組資料
	
	// 儲存每張訂單的製作狀態
	private final List<String> orderStatuses = new ArrayList<>();
	
    @GetMapping("/hello") //當有人開啟 /hello 網址時，執行下面的方法
    public String hello() { //宣告一個回傳文字的方法
        return "咖啡訂單系統後端啟動成功！"; //把文字回傳給瀏覽器
    }
    @GetMapping("/order") //建立一筆拿鐵訂單
    public String getOrder() {

        CoffeeOrder order = new CoffeeOrder(1001, "拿鐵", 120, 2);
        //呼叫 CoffeeOrder 的方法取得資料與計算金額
        
        return order.getCoffeeName() //將結果回傳給瀏覽器
            + "，數量：" + order.getQuantity()
            + "，總金額：" + order.getTotalPrice() + " 元";
    }
    //讓Spring Boot嘗試將收到的JSON資料轉換成CoffeeOrder物件
    @PostMapping("/orders") 
    public String createOrder(@RequestBody CoffeeOrder order) {

        return "訂單總金額：" + order.getTotalPrice() + " 元";
    }

    // 接收顧客購物車並儲存到 MySQL
    @PostMapping("/checkout")
    @org.springframework.transaction.annotation.Transactional
    public String checkout(
            @RequestBody List<CoffeeOrder> orders,
            HttpSession session) {

        // 從後端 Session 取得登入會員編號
        Long memberId = (Long) session.getAttribute("memberId");

        // 尚未登入就停止結帳，不儲存訂單
        if (memberId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "請先登入會員再結帳"
            );
        }

        if (orders == null || orders.isEmpty()) {
            return "購物車是空的，無法結帳";
        }

        int total = 0;

        // 計算訂單總金額
        for (CoffeeOrder order : orders) {
            total += order.getTotalPrice();
        }

        // 1. 建立訂單主表資料
        OrderEntity newOrder = new OrderEntity(); //new OrderEntity()建立一張新訂單
        newOrder.setTotalAmount(total);
        newOrder.setStatus("待製作");
        newOrder.setMemberId(memberId);

        // 先儲存主表，讓 MySQL 產生訂單 ID
        newOrder = orderRepository.save(newOrder);//orderRepository.save(newOrder)將訂單存進 orders

        // 2. 建立訂單明細
        for (CoffeeOrder order : orders) {

            OrderItemEntity item = new OrderItemEntity();//new OrderItemEntity()建立咖啡商品明細

            item.setCoffeeName(order.getCoffeeName());
            item.setPrice(order.getPrice());
            item.setQuantity(order.getQuantity());

            // 將咖啡明細連結到所屬訂單
            item.setOrder(newOrder);//

            orderItemRepository.save(item);
        }

        // 3. 暫時保留原本的店員後台資料
        savedOrders.add(new ArrayList<>(orders));
        orderStatuses.add("待製作");

        return "訂單總金額：" + total + " 元";
    }

 // 會員查詢自己的歷史訂單
    @GetMapping("/my/orders")
    public List<java.util.Map<String, Object>> getMyOrders(
            HttpSession session) {

        // 1. 從 Session 取得登入會員編號
        Long memberId = (Long) session.getAttribute("memberId");

        if (memberId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "請先登入會員"
            );
        }

        // 2. 只查詢這位會員的訂單
        List<OrderEntity> orders =
                orderRepository.findByMemberIdOrderByIdDesc(memberId);

        List<java.util.Map<String, Object>> result = new ArrayList<>();

        // 3. 整理每張訂單與品項明細
        for (OrderEntity order : orders) {

            List<OrderItemEntity> items =
                    orderItemRepository.findByOrderId(order.getId());

            List<java.util.Map<String, Object>> itemList =
                    new ArrayList<>();

            for (OrderItemEntity item : items) {

                java.util.Map<String, Object> itemData =
                        new java.util.LinkedHashMap<>();

                itemData.put("coffeeName", item.getCoffeeName());
                itemData.put("price", item.getPrice());
                itemData.put("quantity", item.getQuantity());

                itemList.add(itemData);
            }

            java.util.Map<String, Object> orderData =
                    new java.util.LinkedHashMap<>();

            orderData.put("id", order.getId());
            orderData.put("totalAmount", order.getTotalAmount());
            orderData.put("status", order.getStatus());
            orderData.put("items", itemList);

            result.add(orderData);
        }

        return result;
    }
    
    //建立店員查詢訂單 API
    // 讓店員查詢目前儲存的所有訂單
    @GetMapping("/admin/orders")
    public List<List<CoffeeOrder>> getAllOrders() {

        // 1. 從 MySQL 查詢所有訂單
    	List<OrderEntity> orders =
    	        orderRepository.findAll(
    	                org.springframework.data.domain.Sort.by(
    	                        "id"
    	                )
    	        );

        // 2. 準備存放店員後台需要的訂單資料
        List<List<CoffeeOrder>> result = new ArrayList<>();

        // 3. 逐張訂單處理
        for (OrderEntity order : orders) {

            // 根據訂單 ID，查詢這張訂單的咖啡明細
            List<OrderItemEntity> items =
                    orderItemRepository.findByOrderId(order.getId());

            List<CoffeeOrder> coffeeOrders = new ArrayList<>();

            // 4. 將 MySQL 資料轉換成 CoffeeOrder 物件
            for (OrderItemEntity item : items) {

                CoffeeOrder coffee = new CoffeeOrder(
                        Math.toIntExact(order.getId()),
                        item.getCoffeeName(),
                        item.getPrice(),
                        item.getQuantity()
                );
             // 將資料庫的明細編號放入回傳資料
                coffee.setItemId(item.getId());
                
                coffeeOrders.add(coffee);
            }

            // 5. 將整張訂單加入結果
            result.add(coffeeOrders);
        }

        // 6. 回傳給店員後台
        return result;
    }
    // 讓店員查詢所有訂單的製作狀態
    @GetMapping("/admin/statuses")
    public List<String> getOrderStatuses() {

        // 從 MySQL 查詢訂單，依照 ID 排序
        List<OrderEntity> orders = orderRepository.findAll(
                org.springframework.data.domain.Sort.by("id")
        );

        // 建立存放訂單狀態的清單
        List<String> statuses = new ArrayList<>();

        // 將每張訂單的狀態加入清單
        for (OrderEntity order : orders) {
            statuses.add(order.getStatus());
        }

        return statuses;
    }

    @PutMapping("/admin/orders/{orderId}/status")
    public String updateOrderStatus(
            @PathVariable("orderId") Long orderId,
            @RequestBody String newStatus) {

        // 1. 使用訂單 ID，直接從 MySQL 尋找訂單
        OrderEntity order = orderRepository.findById(orderId)
                .orElse(null);

        // 2. 檢查訂單是否存在
        if (order == null) {
            return "找不到這筆訂單";
        }

        // 3. 取得目前的製作狀態
        String currentStatus = order.getStatus();

        // 4. 只允許依照製作流程更新
        if ("待製作".equals(currentStatus)
                && "製作中".equals(newStatus)) {

            order.setStatus("製作中");

        } else if ("製作中".equals(currentStatus)
                && "已完成".equals(newStatus)) {

            order.setStatus("已完成");

        } else {
            return "不允許這個狀態變更";
        }

        // 5. 將新狀態儲存到 MySQL
        orderRepository.save(order);

        return "訂單 #" + order.getId()
                + " 狀態已更新為：" + newStatus;
    }
 // 根據訂單 ID，刪除訂單及其明細
    @DeleteMapping("/admin/orders/{orderId}")
    @Transactional
    public String deleteOrder(
            @PathVariable("orderId") Long orderId) {

        // 1. 檢查訂單是否存在
        if (!orderRepository.existsById(orderId)) {
            return "找不到這筆訂單";
        }

        // 2. 先刪除訂單明細
        orderItemRepository.deleteByOrderId(orderId);

        // 3. 讓明細刪除先同步到資料庫
        orderItemRepository.flush();

        // 4. 再刪除訂單主檔
        orderRepository.deleteById(orderId);

        return "訂單 #" + orderId + " 已刪除";
    }
 // 修改指定訂單明細的數量
    @PutMapping("/admin/orders/{orderId}/items/{itemId}/quantity")
    @Transactional
    public String updateItemQuantity(
            @PathVariable("orderId") Long orderId,
            @PathVariable("itemId") Long itemId,
            @RequestBody int quantity) {

        // 1. 數量必須大於 0
        if (quantity <= 0) {
            return "數量必須大於 0";
        }

        // 2. 找出訂單明細
        OrderItemEntity item = orderItemRepository.findById(itemId)
                .orElse(null);

        if (item == null) {
            return "找不到這筆訂單明細";
        }

        // 3. 確認明細屬於這張訂單
        if (!item.getOrder().getId().equals(orderId)) {
            return "訂單與明細不符";
        }

        // 4. 更新數量
        item.setQuantity(quantity);
        orderItemRepository.save(item);

        // 5. 重新計算整張訂單的總額
        List<OrderItemEntity> items =
                orderItemRepository.findByOrderId(orderId);

        int total = 0;

        for (OrderItemEntity orderItem : items) {
            total = Math.addExact(total,
                    Math.multiplyExact(
                            orderItem.getPrice(),
                            orderItem.getQuantity()
                    ));
        }

        // 6. 更新訂單主檔的總金額
        OrderEntity order = item.getOrder();
        order.setTotalAmount(total);
        orderRepository.save(order);

        return "訂單 #" + orderId + " 數量已更新";
    }
}