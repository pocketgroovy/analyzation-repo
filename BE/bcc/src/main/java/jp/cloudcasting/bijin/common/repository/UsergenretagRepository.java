package jp.cloudcasting.bijin.common.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import jp.cloudcasting.bijin.common.entity.Usergenretag;

/**
 * usergenretag テーブルリポジトリ
 */
public interface UsergenretagRepository extends JpaRepository<Usergenretag, Long>, JpaSpecificationExecutor<Usergenretag> {

	@Query("SELECT u FROM Usergenretag u WHERE u.user.id = :userId AND u.genretag.id = :tagId")
	Optional<Usergenretag> findOne(@Param("userId") long userId,@Param("tagId") long tagId);
	
	@Query("SELECT u FROM Usergenretag u WHERE u.user.id = :userId")
	List<Usergenretag> findByUserId(@Param("userId") long userId);

	@Query(value="SELECT * FROM user_genre_tag u WHERE u.user_id = :userId AND u.tag_id = :tagId", nativeQuery=true)
	Usergenretag findByUserIdAndTagId(@Param("userId") long userId,@Param("tagId") long tagId);
	
	@Query(value="SELECT * FROM user_genre_tag u WHERE u.tag_id = :tagId", nativeQuery=true)
	List<Usergenretag> findByTagId(@Param("tagId") long tagId);

	@Query(value="SELECT * FROM user_genre_tag ug INNER JOIN user u ON ug.user_id = u.id INNER JOIN model m ON m.user_id = u.id WHERE u.user_status = 1 AND m.is_open_profile = 1 AND ug.status = 1 AND ug.tag_id = :tagId", nativeQuery=true)
	List<Usergenretag> findByTagIdOnlyEnable(@Param("tagId") long tagId);

	@Query(value="SELECT user_id FROM user_genre_tag ug WHERE ug.status = 1 AND ug.tag_id = :tagId", nativeQuery=true)
	List<Long> findByTagIdSelectUserId(@Param("tagId") long tagId);

	@Modifying(clearAutomatically = true)
	@Transactional
	@Query("UPDATE Usergenretag u SET u.status = :status WHERE u.tagId = :tagId")
	void resetStatusByTagId(@Param("status") Byte status, @Param("tagId") long tagId);
	
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "DELETE FROM user_genre_tag  where tag_id in (:ids) ", nativeQuery = true)
	void deletebyTagIds(@Param("ids")List<Long> ids);

	/**
	 *
	 * @param profileCode
	 * @param modelPrice
	 * @param infuencerPrice
	 * @param talentPrice
	 */
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "UPDATE user_genre_tag u SET u.status = :status, u.update_user = :updateUserId WHERE u.user_id = :userId AND u.tag_id = :tagId", nativeQuery = true)
	void activateUserByTag(@Param("userId") long userId, @Param("tagId") long tagId, @Param("status") byte status, @Param("updateUserId") long updateUserId);

	/**
	 * 新規user_genre_tag登録
	 *
	 * @param userId
	 * @param tagId
	 * @param updateUserId
	 */
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "INSERT INTO user_genre_tag (user_id, tag_id, status, update_user) VALUES (:userId, :tagId, 1, :updateUserId)", nativeQuery = true)
	void registerUserByTag(@Param("userId") long userId, @Param("tagId") long tagId, @Param("updateUserId") long updateUserId);

	@Query(value = "SELECT count(*) FROM user_genre_tag u where u.user_id = :userId AND u.tag_id = :tagId", nativeQuery = true)
	int countByUserIdAndTagId(@Param("userId") long userId, @Param("tagId") long tagId);

	@Query(value = "SELECT distinct(tag_id) FROM user_genre_tag", nativeQuery = true)
	List<Integer> getDistinctTagIds();

}
