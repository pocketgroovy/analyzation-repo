package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferModel;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


/**
 * offerModel テーブルリポジトリ
 */
public interface OfferModelRepository extends JpaRepository<OfferModel, Long>, JpaSpecificationExecutor<OfferModel> {
	/* オファー作成者IDが一致しているものすべてのオファータレント取得 */
	@Query("SELECT om FROM OfferModel om WHERE om.offer.userBySubmitterId.id = :userId ORDER BY om.offer.id DESC")
	Page<OfferModel> findOfferModelsBySubmitterId(@Param("userId") long userId, Pageable pageRequest);
	
}
