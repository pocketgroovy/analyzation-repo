package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.ModelSearchedSkillDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import java.util.List;


/**
 * model テーブルリポジトリ
 */
//public interface ModelSearchedSkillRepository extends JpaRepository<ModelSearchedSkill, Long>, JpaSpecificationExecutor<ModelSearchedSkill> {
public interface ModelSearchedSkillRepository {

    /**
     * アクティブで公開プロフィールを持つ指定skillを持つユーザーを取得
     * user.user_status = 1, model.is_open_profile = 1, skill_genre.status = 1
     *
     * @param word 検索語
     * @return
     */
    Page<ModelSearchedSkillDto> findModelsBySkillWord(@Param("word") String word, Pageable pageable, String sort, String order);

    /**
     * アクティブで公開プロフィールを持つ指定skill_idを持つユーザーを取得
     * user.user_status = 1, model.is_open_profile = 1, skill_genre.status = 1
     *
     * @param genreId 検索するジャンルID
     * @return
     */
    Page<ModelSearchedSkillDto> findModelsBySkillId(@Param("genreId") long genreId, Pageable pageable, String sort, String order);
}