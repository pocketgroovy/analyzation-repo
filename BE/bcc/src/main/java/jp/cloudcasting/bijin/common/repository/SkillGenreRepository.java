package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.SkillGenre;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface SkillGenreRepository extends JpaRepository<SkillGenre, Long>, JpaSpecificationExecutor<SkillGenre> {

    @Query("SELECT sg FROM SkillGenre sg WHERE sg.status=1 ORDER BY sg.sort")
    List<SkillGenre> findActiveGenre();

}
