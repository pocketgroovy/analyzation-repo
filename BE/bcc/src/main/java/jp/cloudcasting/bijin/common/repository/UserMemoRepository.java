package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.UserMemo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface UserMemoRepository extends JpaRepository<UserMemo, Long>, JpaSpecificationExecutor<UserMemo> {
    UserMemo getUserMemoByUserId(Long userId);

    @Transactional
    @Modifying
    @Query(value = "update user_memo set memo = :memo, updated_date = curdate() where id = :userMemoId", nativeQuery = true)
    void updateMemoById(@Param("userMemoId") Long userMemoId, @Param("memo") String memo);
}
