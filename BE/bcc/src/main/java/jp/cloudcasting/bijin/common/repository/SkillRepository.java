package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Skill;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface SkillRepository extends JpaRepository<Skill, Long>, JpaSpecificationExecutor<Skill> {

    //アクティブなSkillを取得
    @Query("SELECT s FROM Skill s WHERE s.profileCode=:profileCode AND s.deleteFlag=0 ORDER BY pin DESC, updatedAt DESC")
    List<Skill> findByProfileCodeActive(@Param("profileCode") String profileCode);

    //Pin=ONのアクティブなSkillを取得
    @Query("SELECT s FROM Skill s WHERE s.profileCode=:profileCode AND s.deleteFlag=0 AND s.pin=1 ORDER BY updatedAt DESC")
    List<Skill> findByProfileCodePin(@Param("profileCode") String profileCode);

    //Pin=ONの登録済み件数を取得
    @Query(value="select count(*) cnt from skill where profile_code=:profileCode and delete_flag=0 and pin=1", nativeQuery=true)
    int numPinOn(@Param("profileCode") String profileCode);
}
