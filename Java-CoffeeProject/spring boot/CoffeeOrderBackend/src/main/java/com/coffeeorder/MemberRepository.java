/*
 * 會員資料的存取介面：
 * 1. 透過 Member 操作 members 資料表。
 * 2. 繼承 JpaRepository 提供的儲存、查詢等方法。
 * 3. 提供依帳號查詢會員及檢查帳號是否存在的方法。
 */
package com.coffeeorder;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository
        extends JpaRepository<Member, Long> {

    // 根據帳號查詢會員，可能找到，也可能找不到
    Optional<Member> findByUsername(String username);

    // 檢查帳號是否已經存在
    boolean existsByUsername(String username);
}