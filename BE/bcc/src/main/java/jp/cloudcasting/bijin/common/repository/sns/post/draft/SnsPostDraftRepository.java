package jp.cloudcasting.bijin.common.repository.sns.post.draft;

import jp.cloudcasting.bijin.common.entity.SnsPostDraft;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface SnsPostDraftRepository extends JpaRepository<SnsPostDraft, Long>, SnsPostDraftCustomRepository {

    List<SnsPostDraft> findAllByJobIdAndModelId(Long jobId, Long modelId);

    List<SnsPostDraft> findAllByJobIdAndModelIdAndStatusNot(Long jobId, Long modelId, int status);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "update sns_post_draft set is_view = :isView where id = :id", nativeQuery = true)
    void updateView(@Param("id") Long id, @Param("isView") byte isView);

    @Query(value = "select u.email\n" +
            "from sns_post_draft spd\n" +
            "         join job j on j.id = spd.job_id\n" +
            "         join client c on c.user_id = j.client_id\n" +
            "         join user u on c.user_id = u.id\n" +
            "where spd.job_id = :jobId\n" +
            "group by spd.job_id", nativeQuery = true)
    String getClientEmailByJobId(@Param("jobId") Long jobId);

    @Query(value = "select COUNT(id) from sns_post_draft where  status != 0", nativeQuery = true)
    Integer getDraftCountForAdmin();

}
