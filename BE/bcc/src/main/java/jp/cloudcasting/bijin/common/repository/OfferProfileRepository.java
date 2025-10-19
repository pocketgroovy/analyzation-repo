package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * offer テーブルリポジトリ
 */
public interface OfferProfileRepository extends JpaRepository<OfferProfile, Long>, JpaSpecificationExecutor<OfferProfile> {

    @Query(value = "select o.id as id, j.job_name as name, r.evaluation as evaluation from offer o inner join job j on o.job_id = j.id inner join report r on o.id = r.offer_id "
            + "where o.receiver_id = :userId and r.reporter_type = 1 and (j.open_flag = 1 or j.open_flag is null) and r.evaluation >= :evaluation limit :limit", nativeQuery = true)
    List<OfferProfile> findOfferProfile(@Param("userId") long userId, @Param("evaluation") byte evaluation, @Param("limit") byte limit);

    @Query(value = "select r.id as id, j.job_name as name, r.evaluation as evaluation from report r inner join subscriber s on r.subscriber_id = s.id inner join job j on s.job_id = j.id inner join model m on s.model_id = m.user_id inner join user u on m.user_id = u.id "
            + " where s.model_id = :userId and r.reporter_type = 1 and (j.open_flag = 1 or j.open_flag is null) and r.evaluation >= :evaluation limit :limit", nativeQuery = true)
    List<OfferProfile> findSubscriberProfile(@Param("userId") long userId, @Param("evaluation") byte evaluation, @Param("limit") byte limit);
}
