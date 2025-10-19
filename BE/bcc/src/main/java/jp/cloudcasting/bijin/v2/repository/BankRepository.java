package jp.cloudcasting.bijin.v2.repository;

import java.util.List;

import jp.cloudcasting.bijin.v2.entity.BankEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BankRepository extends JpaRepository<BankEntity, String> {
    Page<BankEntity> findAllByOrderByFullWidthKana(Pageable pageable);

    Page<BankEntity> findAllByFullWidthKanaContainsOrderByFullWidthKana(String fullWidthKana, Pageable pageable);
    
    @Query(value = "select * " +
            "from bank b " +
            "where business_type_code in (:codes) " +
            "order by " +
            "case " +
            "WHEN name = 'みずほ銀行' then 1 " +
            "when name = '三菱UFJ銀行' then 2 " +
            "when name = '三井住友銀行' then 3 " +
            "when name = '楽天銀行' then 4 " +
            "when name = '住信SBIネット銀行' then 5 " +
            "when name = 'ゆうちょ銀行' then 6 " +
            "ELSE 7 " +
            "end, " +
            "full_width_kana ASC ", nativeQuery = true)
    Page<BankEntity> findAllByOrderByFullWidthKanaForCast(Pageable pageable, @Param("codes")  List<String> codes);

    @Query(value = "select * " +
            "from bank b " +
            "where business_type_code in (:codes) " +
            "and full_width_kana LIKE %:keyword% " +
            "order by full_width_kana ASC ", nativeQuery = true)
    Page<BankEntity> findAllByFullWidthKanaContainsOrderByFullWidthKanaForCast(Pageable pageable, @Param("codes")  List<String> codes, @Param("keyword") String keyword);

    @Modifying
    @Query(value = "DELETE FROM bank", nativeQuery = true)
    int deleteAllRows();
}
