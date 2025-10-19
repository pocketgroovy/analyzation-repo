package jp.cloudcasting.bijin.common.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jp.cloudcasting.bijin.common.entity.OrganizerBankAccount;

/**
 * @deprecated Please use {@link jp.cloudcasting.bijin.v2.repository.OrganizerBankAccountRepository}
 */
@Deprecated
public interface OrganizerBankAccountOldRepository extends JpaRepository<OrganizerBankAccount, Long>, JpaSpecificationExecutor<OrganizerBankAccount> {

    OrganizerBankAccount findByAgencyCode(String agencyCode);

	/*
	 * 現時刻から24時間前以内に更新があったプロダクション口座情報のリストを取得
	 */
    @Query(value="SELECT * FROM organizer_bank_account o WHERE o.register_datetime >= (NOW() - INTERVAL 24 HOUR) AND o.register_datetime < NOW() ", nativeQuery=true)
    List<OrganizerBankAccount> findRegisteredIn24hours();

}
