package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.common.entity.CastPaymentStatement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

public interface CastPaymentStatementRepository extends JpaRepository<CastPaymentStatement, Long>, JpaSpecificationExecutor<CastPaymentStatement> {
	public CastPaymentStatement findOneByProfileCode(String profileCode);
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "DELETE FROM cast_payment_statement WHERE profile_code = :profileCode AND payment_date = :paymentDate AND version = :version", nativeQuery=true)
	void deleteByProfileCodeAndPaymentDate(
			@Param("profileCode") String profileCode,
			@Param("paymentDate") Date paymentDate,
			@Param("version") Byte version
	);

	@Query(value = "SELECT * FROM cast_payment_statement Where profile_code = :profileCode AND payment_date = :paymentDate AND settlement_id =:settlementId AND version = :version", nativeQuery = true)
	CastPaymentStatement findPaymentDetailByProfileCodeAndPaymentDateAndVersion(
			@Param("profileCode") String profileCode,
			@Param("paymentDate") Date paymentDate,
			@Param("settlementId") Long settlementId,
			@Param("version") Byte version
	);
}
