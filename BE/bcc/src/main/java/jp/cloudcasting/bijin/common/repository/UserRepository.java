package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.entity.AdminRole;
import jp.cloudcasting.bijin.common.entity.UserForLogin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * user テーブルリポジトリ
 */
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
	
    List<User> findByEmail(String email);

    default Optional<User> findLoginUser(String email) {
      return findByEmail(email).stream().findFirst();
    }

//    @Query("SELECT u FROM User u WHERE u.email = :email AND u.typeId = :typeId AND u.allianceId IS NULL")
//    Optional<User> mailCheckForLogin(@Param("email") String email,@Param("typeId") byte typeId);

    @Query("SELECT u FROM UserForLogin u WHERE u.email = :email AND u.typeId = :typeId AND u.allianceId IS NULL")
    Optional<UserForLogin> mailCheckForLogin(@Param("email") String email,@Param("typeId") byte typeId);
    
    @Query("SELECT u FROM User u WHERE u.email = :email AND u.typeId = :typeId")
    Optional<User> mailCheck(@Param("email") String email,@Param("typeId") byte typeId);

    @Query("SELECT u FROM User u WHERE u.email = :email AND u.typeId = :typeId AND u.allianceId = :allianceId")
    Optional<User> mailCheck(@Param("email") String email,@Param("typeId") byte typeId, @Param("allianceId") Long allianceId);

    @Query("SELECT u FROM User u WHERE u.email = :email AND u.typeId = :typeId AND u.userStatus = :userStatus ")
    Optional<User> mailCheck(@Param("email") String email,@Param("typeId") byte typeId, @Param("userStatus") byte userStatus);

    @Query("SELECT u FROM UserForLogin u WHERE u.email = :email AND u.typeId = :typeId AND u.allianceId = :allianceId")
    Optional<UserForLogin> mailCheckForLogin(@Param("email") String email, @Param("typeId") byte typeId, @Param("allianceId") Long allianceId);

    @Query("SELECT u FROM User u WHERE u.email = :email AND u.userStatus = 1 AND (u.typeId = 2 OR u.typeId = 4 OR u.typeId = 5 OR u.typeId = 6 OR u.typeId = 7)")
    Optional<User> activeCastEmailCheck(@Param("email") String email);
    
    @Query("SELECT u FROM User u WHERE u.email = :email")
    User findByUser(@Param("email") String email);
    
    @Query("SELECT u FROM User u WHERE u.typeId = 1")
	List<User> findAllClientList();	
	
	/* 有効なモデル、インフルエンサー全て */
	@Query("SELECT u.id FROM User u WHERE u.userStatus = 1 AND (u.typeId = 2 OR u.typeId = 5) ORDER BY u.id DESC")
	List<Long> getModelsId();

    /* 有効なモデル、タレント、インフルエンサータイプ分け */
    @Query("SELECT u.id FROM User u WHERE u.userStatus = 1 AND u.typeId = :typeId ORDER BY u.id DESC")
    List<Long> getModelsId(@Param("typeId") byte typeId);
	
	/* 有効なモデル、タレント、インフルエンサー全て */
	@Query("SELECT u.id FROM User u WHERE u.userStatus = 1 AND (u.typeId = 2 OR u.typeId = 4 OR u.typeId = 5) ORDER BY u.id DESC")
	List<Long> getAllPage();
	
	/*今月のログインクライアントアカウント数*/
	@Query(value = "SELECT IFNULL(COUNT(u.id), 0) as count FROM user u WHERE u.type_id = 1 AND (DATE_FORMAT(u.last_login,'%Y%m') = DATE_FORMAT(CurDate(),'%Y%m')) AND u.user_status = 1 ", nativeQuery = true)
	int getmonthlyLoginClientCount();

    /*今月のログインクライアントアカウント数*/
    @Query(value = "SELECT IFNULL(COUNT(u.id), 0) FROM user u WHERE u.type_id = 1 AND u.user_status = 1 AND u.last_login IS NOT NULL ", nativeQuery = true)
    int getAllLoginClientCount();
//    本番環境
//    @Query("SELECT u FROM User u WHERE u.id != 1 AND u.id != 29919 AND u.typeId = 0")
    @Query("SELECT u FROM User u WHERE u.adminRole.adminType = 2")
    Optional<User> findSuperAdmin();
    
    //@Query("SELECT u FROM User u WHERE u.id != 1 AND u.id != 28713 AND u.typeId = 0")
    //Optional<User> findManageAdmin();
    @Query("SELECT u FROM User u WHERE u.adminRole.adminType = 1")
    List<User> findManageAdmin();

//    @Query("SELECT u FROM User u WHERE u.id = :userId")
//    Optional<User> findByAgencyUser(@Param("userId") Long userId);

    @Query("SELECT u FROM UserForLogin u WHERE u.id = :userId")
    Optional<UserForLogin> findByAgencyUser(@Param("userId") Long userId);

    @Query("SELECT u.allianceId FROM User u WHERE u.id = :userId")
    Long findAllianceIdByUserId(@Param("userId") Long userId);

    @Query("SELECT u.email FROM User u WHERE u.id = :userId")
    String findEmailById(@Param("userId") Long userId);

    @Query("SELECT u.name FROM User u WHERE u.id = :userId")
    String findCastNameById(@Param("userId") Long userId);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = "Update user u set u.unsubscribing_date = CURRENT_TIMESTAMP  where u.id = (select a.user_id from agency a where a.id = :agencyId)", nativeQuery = true)
    void updateUnsubscribingDateToClients(@Param("agencyId") Long agencyId);

    @Query("SELECT u.token FROM User u WHERE u.id = :userId")
    String getTokenByUserId(@Param("userId") Long userId);

    @Query(value = "select u.* from user u  join  job j on j.client_id = u.id where j.id = :jobId", nativeQuery = true)
    User getUserClientByJobId(Long jobId);

    Optional<User> findByAllianceIdAndAllianceIndificationCode(Long allianceId, String allianceIndificationCode);

    @Query("SELECT u FROM User u WHERE u.id <> :id and u.allianceIndificationCode = :allianceIndificationCode ")
    User checkAllianceIndificationCodeExist(Long id, String allianceIndificationCode);

    @Query("SELECT u FROM User u WHERE u.id = :userId and u.allianceId = :allianceId")
    Optional<User> checkByUserIdAndAllianceId(Long userId, Long allianceId);

    @Query(value = "SELECT u.* FROM subscriber s JOIN job j ON s.job_id = j.id JOIN user u ON j.client_id = u.id WHERE s.id = :subscriberId", nativeQuery = true)
    User findClientBySubscriberId (Long subscriberId);

    @Query(value = "SELECT u.alliance_id FROM subscriber s JOIN job j ON s.job_id = j.id JOIN user u ON j.client_id = u.id WHERE s.id = :subscriberId", nativeQuery = true)
    Long findAllianceIdBySubscriberId (Long subscriberId);

    @Query(value = "SELECT u.* FROM subscriber s JOIN model m ON s.profile_code = m.profile_code JOIN user u ON m.user_id = u.id WHERE s.id = :subscriberId", nativeQuery = true)
    User findCastBySubscriberId (Long subscriberId);

    @Query(value = "SELECT u.* FROM offer o JOIN job j ON o.job_id = j.id JOIN user u ON j.client_id = u.id WHERE o.id = :offerId", nativeQuery = true)
    User findClientByOfferId(Long offerId);

    @Query(value ="SELECT u.name FROM user u WHERE u.id = :id", nativeQuery = true)
    String findNameById(Long id);

    @Query(value = "SELECT u.email FROM user u JOIN model m ON u.id = m.organizer_id WHERE m.user_id = :modelId", nativeQuery = true)
    String findProductionEmailByModelId(Long modelId);

    @Query(value = "SELECT u.name FROM user u JOIN model m ON u.id = m.organizer_id WHERE m.user_id = :modelId", nativeQuery = true)
    String findProductionNameByModelId(Long modelId);

    @Query(value = "SELECT a.subdomain  FROM user u JOIN job j ON j.client_id = u.id JOIN alliance a ON a.id = u.alliance_id WHERE j.id = :jobId", nativeQuery = true)
    String findSubdomainAllianceByJobId(Long jobId);

    Boolean existsUserByEmailAndTypeIdAndUserStatus(String email, byte typeId, byte userStatus);
}
