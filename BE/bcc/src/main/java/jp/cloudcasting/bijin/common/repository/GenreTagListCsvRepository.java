package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Genre;
import jp.cloudcasting.bijin.common.entity.GenreTagListCsv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * Genre Tag List Csv Repository
 */
public interface GenreTagListCsvRepository extends JpaRepository<GenreTagListCsv, Long>, JpaSpecificationExecutor<GenreTagListCsv> {
}
