/*
 * 會員請求資料類別：
 * 接收網頁送來的帳號與密碼，供註冊及登入使用。
 * 本類別不對應資料庫資料表。
 */
package com.coffeeorder;

public class MemberRequest {

    private String username; // 使用者輸入的帳號

    private String password; // 使用者輸入的原始密碼

    public MemberRequest() {
    }

    // 取得帳號
    public String getUsername() {
        return username;
    }

    // 設定帳號
    public void setUsername(String username) {
        this.username = username;
    }

    // 取得密碼
    public String getPassword() {
        return password;
    }

    // 設定密碼
    public void setPassword(String password) {
        this.password = password;
    }
}