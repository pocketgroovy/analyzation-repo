package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.common.entity.CastPaymentStatementMonth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

public interface CastPaymentStatementMonthRepository extends JpaRepository<CastPaymentStatementMonth, Long>, JpaSpecificationExecutor<CastPaymentStatementMonth> {
	public CastPaymentStatementMonth findOneByProfileCode(String profileCode);
	public CastPaymentStatementMonth findOneById(Long id);
	@Query(value = "SELECT * FROM cast_payment_statement_month Where profile_code = :profileCode AND payment_date = :paymentDate AND version = :version", nativeQuery = true)
	CastPaymentStatementMonth findPaymentMonthDetailByProfileCodeAndPaymentMonthAndVersion(
			@Param("profileCode") String profileCode,
			@Param("paymentDate") Date paymentDate,
			@Param("version") Byte version
	);
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "DELETE FROM cast_payment_statement_month WHERE id = :id", nativeQuery=true)
	void deleteById(@Param("id") long id);

}
