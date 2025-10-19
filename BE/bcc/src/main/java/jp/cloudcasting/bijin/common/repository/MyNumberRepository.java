package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.MyNumber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;

/**
 * my_number テーブルリポジトリ
 */
public interface MyNumberRepository extends JpaRepository<MyNumber, Long>, JpaSpecificationExecutor<MyNumber> {

    // 対象IDをもつmy_numberレコードを取得
    @Query(value = "SELECT id, name, profile_code, image1, image2, image3, image4, created FROM my_number WHERE id = :id", nativeQuery = true)
    MyNumber findOneById(@Param("id") long id);

    // 対象IDのmy_numberレコードを削除
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "DELETE FROM my_number WHERE id = :id", nativeQuery=true)
    void deleteById(@Param("id") long id);

}
