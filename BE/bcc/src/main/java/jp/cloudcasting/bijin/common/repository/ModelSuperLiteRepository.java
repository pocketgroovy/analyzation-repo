package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ModelSuperLite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * Created 2020/07/17.
 * 超軽量Modelテーブルリポジトリ
 */
public interface ModelSuperLiteRepository extends JpaRepository<ModelSuperLite, Long>, JpaSpecificationExecutor<ModelSuperLite> {
    /* 指定プロダクションに所属するキャスト一覧の取得 */
    @Query("SELECT m FROM ModelSuperLite m WHERE m.organizerId = :organizerId")
    List<ModelSuperLite> getOrganizerModelList(@Param("organizerId") long organizerId);
}