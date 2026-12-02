//用來定義會員編號、帳號及密碼雜湊等資料
/*
 * 會員資料類別：
 * 1. 對應資料庫的 members 資料表。
 * 2. 保存會員編號、帳號及密碼雜湊。
 */
package com.coffeeorder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "members")
public class Member {

    // 會員編號，由資料庫自動產生
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 會員帳號：不可重複，也不可為 NULL
    @Column(unique = true, nullable = false)
    private String username;

    // 密碼雜湊：用來保存密碼經雜湊處理後的結果
    private String passwordHash;

    // 無參數建構子，供 JPA 建立物件使用
    public Member() {
    }

    // 取得會員編號
    public Long getId() {
        return id;
    }

    // 取得會員帳號
    public String getUsername() {
        return username;
    }

    // 設定會員帳號
    public void setUsername(String username) {
        this.username = username;
    }

    // 取得密碼雜湊
    public String getPasswordHash() {
        return passwordHash;
    }

    // 設定密碼雜湊
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}