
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
        orderList.textContent = "購物車目前沒有商品。";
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

		// 4. 檢查是否尚未登入
		if (response.status === 401) {
		    document.getElementById("order-result").textContent =
		        "請先登入會員，再送出訂單。";

		    await checkMemberStatus();
		    return;
		}

		// 檢查其他伺服器錯誤
		if (!response.ok) {
		    throw new Error("伺服器回應錯誤：" + response.status);
		}

        // 5. 顯示 Java 計算的結果
        let result = await response.text();

		document.getElementById("order-result").textContent =
		"送出成功！本次" + result;
		
		// 結帳成功後清空購物車
		orders = [];
		showOrders();

		// 重新查詢，顯示剛送出的訂單
		await loadMyOrders();
		
    } catch (error) {
        document.getElementById("order-result").textContent =
            "訂單傳送失敗：" + error.message;
    }
}
// ===== 會員功能 =====

// 查詢後端，更新畫面上的登入狀態
async function checkMemberStatus() {
    const status = document.getElementById("member-status");
    const fields = document.getElementById("member-fields");
    const logoutButton = document.getElementById("logout-button");

    const response = await fetch("/members/me");
    const message = await response.text();

    if (response.ok) {
        status.textContent = message;
        fields.hidden = true;
        logoutButton.hidden = false;
    } else if (response.status === 401) {
        status.textContent = "尚未登入";
        fields.hidden = false;
        logoutButton.hidden = true;
		
		// 未登入或登出後，清除上一位會員的歷史訂單畫面
		document.getElementById("my-orders-list").replaceChildren();
		document.getElementById("my-orders-message").textContent =
		    "請先登入會員，再查詢歷史訂單。";
    } else {
        throw new Error("無法查詢登入狀態");
    }
}

// 共用的註冊與登入處理
async function sendMemberRequest(action) {
    const usernameInput = document.getElementById("member-username");
    const passwordInput = document.getElementById("member-password");
    const result = document.getElementById("member-result");
    const registerButton = document.getElementById("register-button");
    const loginButton = document.getElementById("login-button");

    const username = usernameInput.value.trim();
    const password = passwordInput.value;

    if (!username || !password) {
        result.textContent = "請填寫帳號與密碼";
        return;
    }

    registerButton.disabled = true;
    loginButton.disabled = true;
    result.textContent = "處理中…";

    try {
        const response = await fetch("/members/" + action, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                username: username,
                password: password
            })
        });

        result.textContent = await response.text();

        if (response.ok) {
            passwordInput.value = "";
            await checkMemberStatus();
        }
    } catch (error) {
        result.textContent = "連線或狀態確認失敗，請確認後端並重新整理頁面";
    } finally {
        registerButton.disabled = false;
        loginButton.disabled = false;
    }
}

// 點擊註冊按鈕
document.getElementById("register-button")
    .addEventListener("click", function () {
        sendMemberRequest("register");
    });

// 點擊登入按鈕
document.getElementById("login-button")
    .addEventListener("click", function () {
        sendMemberRequest("login");
    });

// 點擊登出按鈕
document.getElementById("logout-button")
    .addEventListener("click", async function () {
        const button = document.getElementById("logout-button");
        const result = document.getElementById("member-result");

        button.disabled = true;

        try {
            const response = await fetch("/members/logout", {
                method: "POST"
            });

            result.textContent = await response.text();

            if (response.ok) {
                document.getElementById("member-password").value = "";
                await checkMemberStatus();
            }
        } catch (error) {
            result.textContent = "連線或狀態確認失敗，請重新整理頁面確認";
        } finally {
            button.disabled = false;
        }
    });

// 開啟網頁時，自動查詢登入狀態
checkMemberStatus().catch(function () {
    document.getElementById("member-result").textContent =
        "無法確認登入狀態，請確認後端並重新整理頁面";
});

// ===== 會員歷史訂單 =====

async function loadMyOrders() {
    const button = document.getElementById("load-my-orders-button");
    const message = document.getElementById("my-orders-message");
    const list = document.getElementById("my-orders-list");

    button.disabled = true;
    list.replaceChildren();
    message.textContent = "查詢中…";

    try {
        const response = await fetch("/my/orders");

        if (response.status === 401) {
            message.textContent = "請先登入會員，再查詢歷史訂單。";
            await checkMemberStatus();
            return;
        }

        if (!response.ok) {
            throw new Error("查詢失敗");
        }

        const myOrders = await response.json();

        if (myOrders.length === 0) {
            message.textContent = "目前沒有歷史訂單。";
            return;
        }

        message.textContent = "共查到 " + myOrders.length + " 筆訂單。";

        for (const order of myOrders) {
            const card = document.createElement("article");

            const title = document.createElement("h3");
            title.textContent = "訂單 #" + order.id;
            card.appendChild(title);

            const status = document.createElement("p");
            status.textContent = "製作狀態：" + order.status;
            card.appendChild(status);

            const items = document.createElement("ul");

            for (const item of order.items) {
                const itemRow = document.createElement("li");

                itemRow.textContent =
                    item.coffeeName +
                    " × " + item.quantity +
                    "｜單價 NT$" + item.price +
                    "｜小計 NT$" + (item.price * item.quantity);

                items.appendChild(itemRow);
            }

            card.appendChild(items);

            const total = document.createElement("p");
            total.textContent = "總金額：NT$" + order.totalAmount;
            card.appendChild(total);

            list.appendChild(card);
        }
    } catch (error) {
        list.replaceChildren();
        message.textContent = "無法取得歷史訂單，請稍後再試。";
    } finally {
        button.disabled = false;
    }
}

// 點擊按鈕時，向後端查詢自己的訂單
document.getElementById("load-my-orders-button")
    .addEventListener("click", loadMyOrders);