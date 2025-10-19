package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferTalent;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * offerTalent テーブルリポジトリ
 */
public interface OfferTalentRepository extends JpaRepository<OfferTalent, Long>, JpaSpecificationExecutor<OfferTalent> {
	
	/* オファー作成者IDが一致しているものすべてのオファータレント取得 */
	@Query("SELECT ot FROM OfferTalent ot WHERE ot.offer.userBySubmitterId.id = :userId ORDER BY ot.offer.id DESC")
	Page<OfferTalent> findOfferTalentsBySubmitterId(@Param("userId") long userId, Pageable pageRequest);

	/* オファー作成者IDが一致しているものすべてのオファータレント取得 */
	@Query("SELECT ot FROM OfferTalent ot WHERE ot.offer.userBySubmitterId.id = :userId AND ot.offer.userByReceiverId.typeId != 5 ORDER BY ot.offer.id DESC")
	Page<OfferTalent> findOfferMessageTalentsBySubmitterId(@Param("userId") long userId, Pageable pageRequest);
	
	/* オファー作成者IDが一致しているものすべてのオファータレント取得 */
	@Query("SELECT ot FROM OfferTalent ot WHERE ot.offer.userBySubmitterId.id = :userId AND ot.offer.userByReceiverId.typeId = 5 ORDER BY ot.offer.id DESC")
	Page<OfferTalent> findOfferMessageInfluencersBySubmitterId(@Param("userId") long userId, Pageable pageRequest);
	
	/* オーガナイザーIDが一致しているものすべてのオファータレント取得 */
	@Query("SELECT ot FROM OfferTalent ot WHERE  ot.offer.userByReceiverId.typeId >= 4 AND ot.offer.status >= 2 AND EXISTS (SELECT t FROM Model t WHERE t.userByOrganizerId.id = :organizerId AND t.userId = ot.offer.userByReceiverId.id) ORDER BY ot.offerId DESC")
	Page<OfferTalent> findOfferTalentsByOrganizerId(@Param("organizerId") long organizerId, Pageable pageRequest);
	
	/* オーガナイザーIDが一致しているものすべてのオファータレント取得(オファー作成者名ソート) */
	@Query("SELECT ot FROM OfferTalent ot WHERE  ot.offer.userByReceiverId.typeId >= 4 AND ot.offer.status >= 6 AND EXISTS (SELECT t FROM Model t WHERE t.userByOrganizerId.id = :organizerId AND t.userId = ot.offer.userByReceiverId.id) ORDER BY ot.offer.userBySubmitterId.name DESC")
	Page<OfferTalent> findOfferTalentsByOrganizerIdSortSubmitter(@Param("organizerId") long organizerId, Pageable pageRequest);
	
	@Query("SELECT ot FROM OfferTalent ot WHERE  ot.offer.userByReceiverId.typeId >= 4 AND ot.offer.status >= 6 AND EXISTS (SELECT t FROM Model t WHERE t.userByOrganizerId.id = :organizerId AND t.userId = ot.offer.userByReceiverId.id) ORDER BY ot.offer.userBySubmitterId.name ASC")
	Page<OfferTalent> findOfferTalentsByOrganizerIdSortSubmitterAsc(@Param("organizerId") long organizerId, Pageable pageRequest);
	
	/* オーガナイザーIDが一致しているものすべてのオファータレント取得(タレント名ソート) */
	@Query("SELECT ot FROM OfferTalent ot WHERE  ot.offer.userByReceiverId.typeId >= 4 AND ot.offer.status >= 6 AND EXISTS (SELECT t FROM Model t WHERE t.userByOrganizerId.id = :organizerId AND t.userId = ot.offer.userByReceiverId.id) ORDER BY ot.offer.userByReceiverId.name DESC")
	Page<OfferTalent> findOfferTalentsByOrganizerIdSortTalent(@Param("organizerId") long organizerId, Pageable pageRequest);
	
	@Query("SELECT ot FROM OfferTalent ot WHERE  ot.offer.userByReceiverId.typeId >= 4 AND ot.offer.status >= 6 AND EXISTS (SELECT t FROM Model t WHERE t.userByOrganizerId.id = :organizerId AND t.userId = ot.offer.userByReceiverId.id) ORDER BY ot.offer.userByReceiverId.name ASC")
	Page<OfferTalent> findOfferTalentsByOrganizerIdSortTalentAsc(@Param("organizerId") long organizerId, Pageable pageRequest);
	
	/* オーガナイザーIDとオファーステータスが一致しているオファータレント取得 */
	@Query("SELECT ot FROM OfferTalent ot WHERE  ot.offer.userByReceiverId.typeId >= 4 AND ot.offer.status = :status AND EXISTS (SELECT t FROM Model t WHERE t.userByOrganizerId.id = :organizerId AND t.userId = ot.offer.userByReceiverId.id) ORDER BY ot.offerId DESC")
	Page<OfferTalent> findOfferTalentsByStatus(@Param("organizerId") long organizerId,@Param("status") byte status, Pageable pageRequest);
	
	/* オーガナイザーIDが一致している検討中オファータレント取得 */
	@Query("SELECT ot FROM OfferTalent ot WHERE  ot.offer.userByReceiverId.typeId >= 4 AND ot.offer.status >= 7 AND ot.offer.status <= 9 AND EXISTS (SELECT t FROM Model t WHERE t.userByOrganizerId.id = :organizerId AND t.userId = ot.offer.userByReceiverId.id) ORDER BY ot.offerId DESC")
	Page<OfferTalent> reviewOfferTalentsByOrganizerId(@Param("organizerId") long organizerId, Pageable pageRequest);
	
	/* オーガナイザーIDが一致している不成立オファータレント取得 */
	@Query("SELECT ot FROM OfferTalent ot WHERE  ot.offer.userByReceiverId.typeId >= 4 AND ot.offer.status >= 2 AND ot.offer.status <= 4 AND EXISTS (SELECT t FROM Model t WHERE t.userByOrganizerId.id = :organizerId AND t.userId = ot.offer.userByReceiverId.id) ORDER BY ot.offerId DESC")
	Page<OfferTalent> failureOfferTalentsByOrganizerId(@Param("organizerId") long organizerId, Pageable pageRequest);
}
