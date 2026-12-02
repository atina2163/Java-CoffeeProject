
async function loadOrders() {

    // 找到網頁上顯示訂單的區域
    let orderList = document.getElementById("admin-order-list");

    orderList.innerHTML = "<p>正在載入訂單...</p>";

    try {
        // 向 Java 後端取得所有訂單
        let response = await fetch("http://localhost:8080/admin/orders");

        if (!response.ok) {
            throw new Error("伺服器回應錯誤：" + response.status);
        }

        // 將 Java 回傳的 JSON 轉換成 JavaScript 陣列
        let allOrders = await response.json();
		
		// 向 Java 後端取得每張訂單的狀態
		let statusResponse = await fetch("http://localhost:8080/admin/statuses");

		if (!statusResponse.ok) {
		    throw new Error("讀取訂單狀態失敗：" + statusResponse.status);
		}

		let statuses = await statusResponse.json();

        orderList.innerHTML = "";

        if (allOrders.length === 0) {
            orderList.innerHTML = "<p>目前沒有顧客訂單。</p>";
            return;
        }

        // 逐筆顯示顧客訂單
        allOrders.forEach((orders, index) => {

            let orderBox = document.createElement("div");
            orderBox.className = "admin-order";

            let title = document.createElement("h3");
            title.textContent = "訂單 #" + orders[0].orderId;
            orderBox.appendChild(title);

            let total = 0;

            orders.forEach(order => {

                let item = document.createElement("p");
                item.textContent =
                    order.coffeeName + " × " + order.quantity +
                    " — NT$" + (order.price * order.quantity);

                orderBox.appendChild(item);
				// 為這個咖啡品項建立修改數量按鈕
				let editButton = document.createElement("button");
				editButton.textContent = "修改數量";

				editButton.onclick = () => updateQuantity(
				    order.orderId,
				    order.itemId,
				    order.quantity
				);

				orderBox.appendChild(editButton);
				
                total += order.price * order.quantity;
            });

            let totalText = document.createElement("strong");
            totalText.textContent = "訂單總金額：NT$" + total;

			orderBox.appendChild(totalText);

			// 顯示目前的訂單狀態
			let status = statuses[index] || "待製作";

			let statusText = document.createElement("p");
			statusText.textContent = "製作狀態：" + status;
			orderBox.appendChild(statusText);

			// 建立更新狀態的按鈕
			if (status !== "已完成") {

			    let button = document.createElement("button");

			    if (status === "待製作") {
			        button.textContent = "開始製作";
			        button.onclick = () => updateStatus(orders[0].orderId, "製作中");
			    } else if (status === "製作中") {
			        button.textContent = "標記完成";
			        button.onclick = () => updateStatus(orders[0].orderId, "已完成");
			    }

			    orderBox.appendChild(button);
			}
			// 建立刪除訂單按鈕
			let deleteButton = document.createElement("button");
			deleteButton.textContent = "刪除訂單";

			// 點擊時，傳入這張訂單的真正 ID
			deleteButton.onclick = () => deleteOrder(orders[0].orderId);

			orderBox.appendChild(deleteButton);
			orderList.appendChild(orderBox);
        });

    } catch (error) {
        orderList.textContent = "讀取訂單失敗：" + error.message;
    }
}

// 開啟店員後台時，自動載入訂單
loadOrders();

// 將店員選擇的新狀態傳送給 Java
async function updateStatus(index, newStatus) {

    try {
        let response = await fetch(
            "http://localhost:8080/admin/orders/" + index + "/status",
            {
                method: "PUT",
                headers: {
                    "Content-Type": "text/plain; charset=utf-8"
                },
                body: newStatus
            }
        );

        if (!response.ok) {
            throw new Error("更新失敗：" + response.status);
        }

        let result = await response.text();

        if (result.includes("找不到這筆訂單") ||
            result.includes("不允許這個狀態變更")) {
            alert(result);
            return;
        }

        // 更新成功後，重新讀取 Java 的訂單資料
        await loadOrders();

    } catch (error) {
        alert("訂單狀態更新失敗：" + error.message);
    }
}
// 將刪除訂單的請求傳送給 Java 後端
async function deleteOrder(orderId) {

    // 使用者按「取消」就停止
    let confirmed = confirm(
        "確定要刪除訂單 #" + orderId + " 嗎？刪除後無法從網頁復原。"
    );

    if (!confirmed) {
        return;
    }

    try {
        let response = await fetch(
            "http://localhost:8080/admin/orders/" + orderId,
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            throw new Error("伺服器回應錯誤：" + response.status);
        }

        let result = await response.text();
        alert(result);

        // 重新載入訂單列表
        await loadOrders();

    } catch (error) {
        alert("刪除訂單失敗：" + error.message);
    }
}
// 輸入新數量，並傳送給 Java 後端
async function updateQuantity(orderId, itemId, currentQuantity) {

    let input = prompt("請輸入新的數量：", currentQuantity);

    // 按取消就停止
    if (input === null) {
        return;
    }

    let quantity = Number(input);

    // 必須是 Java int 範圍內的正整數
    if (!Number.isInteger(quantity) ||
        quantity <= 0 ||
        quantity > 2147483647) {

        alert("請輸入 1～2147483647 之間的整數");
        return;
    }

    try {
        let response = await fetch(
            "http://localhost:8080/admin/orders/" + orderId +
            "/items/" + itemId + "/quantity",
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(quantity)
            }
        );

        if (!response.ok) {
            throw new Error("伺服器回應錯誤：" + response.status);
        }

        let result = await response.text();
        alert(result);

        // 重新讀取數量與總金額
        await loadOrders();

    } catch (error) {
        alert("修改數量失敗：" + error.message);
    }
}