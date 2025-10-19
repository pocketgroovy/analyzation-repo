package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.ClientLight;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.repository.client.ClientCustomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * client テーブルリポジトリ
 */
public interface ClientRepository extends JpaRepository<Client, Long>, JpaSpecificationExecutor<Client>, ClientCustomRepository {

	//Optional<User> findByEmail(String email);

	List<Client> findByAgency(Agency agency);

	List<User> findByUser(User user);

	@Query("SELECT c FROM ClientLight c WHERE c.user.id = :id")
	ClientLight findClientLightByUserId(@Param("id") long id);

	@Modifying(clearAutomatically = true)
	@Query("UPDATE Client c SET c.agency.id = NULL WHERE c.agency.id = :agencyId")
	@Transactional
	void resetAgencys(@Param("agencyId") long agencyId);

	//半角・全角判定実装途中のためコメントアウト
	//@Query(value = "SELECT * FROM client WHERE convert(client_name using utf8) COLLATE 'utf8_unicode_ci' LIKE %:clientName%",nativeQuery = true)
//	@Query("SELECT c FROM Client c WHERE c.user.name LIKE %:clientName% AND c.user.typeId = 1 AND c.user.userStatus <= 1 ORDER BY c.id DESC")
//	Page<Client> findByClientName(@Param("clientName") String clientName, Pageable pageRequest);

//	@Query("SELECT c FROM Client c WHERE c.user.kana LIKE %:clientKana% AND c.user.typeId = 1  AND c.user.userStatus <= 1  ORDER BY c.id DESC")
//	Page<Client> findByClientKana(@Param("clientKana") String clientKana, Pageable pageRequest);

	// find by like
	@Query("SELECT c FROM Client c WHERE c.user.name LIKE %:clientName%  AND c.user.userStatus <= 1 ORDER BY c.userId DESC")
    Page<Client> findBySearchedName(@Param("clientName") String name, Pageable pageRequest);

	/* クライアントCSV出力にすべてのオーガナイザー取得　 */
	@Query("SELECT c FROM Client c WHERE c.user.typeId = 3 AND c.user.userStatus = 1")
	List<Client> findAllOrganizerList();

	/* プロダクションのcodeと名前を登録順に取得　 */
	@Query("SELECT c.agencyCode, c.user.name FROM Client c WHERE c.user.typeId = 3 AND c.user.userStatus = 1 ORDER BY c.user.created DESC")
	List<Client> findAllProduction();

	/* タイプIDが一致しているものすべてのクライアント取得　 */
//	@Query("SELECT c FROM Client c WHERE c.user.typeId = 1 AND c.user.userStatus <= 1 ORDER BY c.userId DESC")
//    Page<Client> findAllClientsByTypeId(Pageable pageRequest);

	/* タイプIDが一致しているものすべてのオーガナイザー取得　 */
	@Query("SELECT c FROM Client c WHERE c.user.typeId = 3 ORDER BY c.userId DESC")
    Page<Client> findAllOrganizersByTypeId(Pageable pageRequest);

	/* 登録有効オーガナイザーの件数を取得 */
	@Query("SELECT COUNT(c) FROM Client c WHERE c.user.typeId = 3 AND c.user.userStatus = 1")
	int numAllOrganizerCount();

	/* 管理下のクライアント件数を取得　*/
	@Query("SELECT COUNT(c) FROM Client c WHERE c.agency.id = :agencyId")
	int numAgencyClientCount(@Param("agencyId") long agencyId);
	
	/* agencyCodeからオーガナイザーを取得 */
    @Query("SELECT c FROM Client c WHERE c.user.typeId = 3 AND c.user.userStatus = 1 AND c.agencyCode = :agencyCode")
    Optional<Client> findByAgencyCode(@Param("agencyCode") String agencyCode);

	/* お知らせ用のクライアント数取得　 */
	@Query("SELECT COUNT(c) FROM Client c WHERE c.user.typeId = 1 AND c.user.userStatus = 1")
	Long ActiveClientCount();
    
    /* 全クライアント件数を取得　*/
	@Query(value = "SELECT IFNULL(COUNT(c.user_id), 0) as count FROM client c JOIN user u on c.user_id =  u.id WHERE u.user_status = 1 ", nativeQuery = true)
	int numAllAgencyClientCount();
	
	/* 年月でオファー実績アカウントを絞り込み */
	@Query(value = "SELECT IFNULL(COUNT(c.user_id), 0) FROM client c LEFT JOIN user u ON c.user_id=u.id WHERE u.user_status=1 AND ( (SELECT COUNT(j.id) FROM job j WHERE j.job_type=0 AND j.approval_status >= 1 AND DATE_FORMAT(j.work_end_datetime, '%Y%m') = :date AND j.client_id = c.user_id ) > 0 OR (SELECT COUNT(j.id) FROM job j WHERE j.job_type=1 AND j.approval_status >= 1 AND DATE_FORMAT(j.work_end_datetime, '%Y%m') = :date AND j.client_id = c.user_id ) > 0) " ,nativeQuery = true)
	int numSearchMonthlyOfferClientCount(@Param("date") String dateNum);
	
	/*全クライアントの当月までのオファー実績アカウント数*/
    @Query(value = "SELECT IFNULL(COUNT(DISTINCT c.user_id), 0) FROM client c INNER JOIN user u ON u.id = c.user_id WHERE ((SELECT COUNT(j.id) FROM job j WHERE j.job_type=0 AND j.approval_status >= 1 AND j.client_id = c.user_id) > 0 OR (SELECT COUNT(j.id) FROM job j WHERE j.job_type=1 AND j.approval_status >= 1 AND j.client_id = c.user_id) > 0) AND u.user_status=1 "
            ,nativeQuery = true)
    int offerClientCount();
    
    /* 指定コードのプロダクションを取得 */
	@Query("SELECT c FROM Client c WHERE c.agencyCode IN (:codes) AND c.user.typeId = 3 AND c.user.userStatus = 1 ORDER BY c.user.created DESC")
	List<Client> findProductionByCodes(@Param("codes") List<String> codes);

	/* 指定agency_idのクライアントを取得 */
	@Query(value = "SELECT * FROM client c inner join user u WHERE c.agency_id = :agencyId AND u.type_id = 1 AND u.user_status = 1", nativeQuery = true)
	Client findClientByAgencyId(@Param("agencyId") long agencyId);

	@Query(value = "SELECT c.cast_list_img FROM client c WHERE user_id = :userId", nativeQuery = true)
	String findCastListImgByUserId(@Param("userId") long userId);

	@Query(value = "SELECT c.cast_fee_ratio FROM client c WHERE user_id = :userId", nativeQuery = true)
	int findCastFeeRatioByUserId(@Param("userId") long userId);

	@Query(value = "SELECT u.name FROM client c INNER JOIN user u ON c.user_id = u.id WHERE c.user_id = :userId", nativeQuery = true)
	String findUserNameByUserId(@Param("userId") long userId);

	boolean existsByAgencyCode(String agencyCode);

	@Query(value = "SELECT cast(c.usage_corporate_abbreviation as signed) FROM client c INNER JOIN job j ON c.user_id = j.client_id WHERE j.id = :jobId", nativeQuery = true)
	Byte findUsageCorporateAbbreviationByJobId(Long jobId);

	@Query(value = "SELECT c.corporate_abbreviation FROM client c INNER JOIN job j ON c.user_id = j.client_id WHERE j.id = :jobId", nativeQuery = true)
	String findCorporateAbbreviationByJobId(Long jobId);

	@Query(value = "SELECT testFlg FROM Client WHERE userId = :userId")
	Byte findTestFlgById(Long userId);
}
