package jp.cloudcasting.bijin.v2.repository;

import java.util.List;
import jp.cloudcasting.bijin.v2.entity.BranchEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface BranchRepository extends JpaRepository<BranchEntity, Integer> {
    Page<BranchEntity> findAllByBankCodeOrderByFullWidthKana(String bankCode, Pageable pageable);

    Page<BranchEntity> findAllByBankCodeAndFullWidthKanaContainsOrderByFullWidthKana(
        String bankCode,
        String fullWidthKana,
        Pageable pageable
    );

    List<BranchEntity> findAllByBankCodeAndBranchCode(String bankCode, String branchCode);

    @Modifying
    @Query(value = "DELETE FROM branch WHERE bank_code = :bankCode", nativeQuery = true)
    int deleteAllRowsByBankCode(String bankCode);
}
