package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.SearchData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * SearchDataRepository created by locnd
 */

@Repository
public interface SearchDataRepository extends JpaRepository<SearchData, Long> {
}
