package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.AdminPaymentRecord;
import jp.cloudcasting.bijin.common.entity.AdminRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * user テーブルリポジトリ
 */
public interface AdminPaymentRecordRepository extends JpaRepository<AdminPaymentRecord, Long>, JpaSpecificationExecutor<AdminPaymentRecord> {
	public AdminPaymentRecord findOneByProfileCodeAndEraNameAndPaymentYear(String profileCode, String eraName, String paymentYear);

	@Query(value = "select * from admin_payment_record where profile_code = :profileCode and status = 1 order by created desc limit 1", nativeQuery = true)
	public AdminPaymentRecord findOneByProfileCode(String profileCode);

	/* 指定profile-codeの件数を取得 */
    @Query(value = "select COUNT(id) from admin_payment_record where profile_code = :profileCode and status = 1 order by created desc limit 1", nativeQuery = true)
    Integer countPaymentRecord(@Param("profileCode") String profileCode);

    @Query(value = "update admin_payment_record set status = :status where id in (:recordIdList)", nativeQuery = true)
    @Modifying
    void updateStatus(@Param("status") Byte status, @Param("recordIdList") List<Long> recordIdList);
}
