
let orders = []; //這代表建立一個空的陣列，用來保存目前新增的訂單

function addOrder(coffeeName, price) { //這是一個函式,每次點擊咖啡按鈕，都會執行它

	let order = {
	    coffeeName: coffeeName,
	    price: price,
	    quantity: 1
	};

    orders.push(order);//會將新的訂單加入陣列

    showOrders();
}

function showOrders() {

    let orderList = document.getElementById("order-list");
    let totalPrice = document.getElementById("total-price");

    orderList.innerHTML = "";

    let total = 0;

    orders.forEach((order, index) => {

        let item = document.createElement("p");

        item.textContent =
            order.coffeeName + " × " + order.quantity +
            " — NT$" + (order.price * order.quantity);

			// 建立修改數量按鈕
			let editButton = document.createElement("button");
			editButton.textContent = "修改數量";

			editButton.onclick = () => {
			    let input = prompt("請輸入新的數量：", order.quantity);

			    // 按取消就停止
			    if (input === null) {
			        return;
			    }

			    let quantity = Number(input);

			    if (!Number.isInteger(quantity) ||
			        quantity <= 0 ||
			        quantity > 2147483647) {

			        alert("請輸入 1～2147483647 之間的整數");
			        return;
			    }

			    order.quantity = quantity;
			    showOrders();
			};

			item.appendChild(editButton);
			
        let removeButton = document.createElement("button");
        removeButton.textContent = "移除";

        removeButton.onclick = () => {
            orders.splice(index, 1);
            showOrders();
        };

        item.appendChild(removeButton);
        orderList.appendChild(item);

        total += order.price * order.quantity;
    });

    if (orders.length === 0) {
        orderList.textContent = "目前尚無訂單。";
    }

    totalPrice.textContent = total;
}
// 將訂單送給 Java 後端

async function submitOrder() {

    // 1. 檢查購物車是否有商品
    if (orders.length === 0) {
        alert("請先選擇咖啡！");
        return;
    }

    // 2. 將整個購物車轉換成 Java 可以接收的資料
    let orderData = orders.map((order, index) => {
        return {
            orderId: 1001 + index,
            coffeeName: order.coffeeName,
            price: order.price,
            quantity: order.quantity
        };
    });

    // 3. 將訂單傳送給 Java 後端
    try {
        let response = await fetch("http://localhost:8080/checkout", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(orderData)
        });

        // 4. 檢查伺服器回應
        if (!response.ok) {
            throw new Error("伺服器回應錯誤：" + response.status);
        }

        // 5. 顯示 Java 計算的結果
        let result = await response.text();

        document.getElementById("order-result").textContent = result;

    } catch (error) {
        document.getElementById("order-result").textContent =
            "訂單傳送失敗：" + error.message;
    }
}
