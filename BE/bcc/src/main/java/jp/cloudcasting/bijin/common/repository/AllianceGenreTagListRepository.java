package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.GenreTagForListDto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AllianceGenreTagListRepository {

    List<GenreTagForListDto> findTagnameById(List<Long> userGenretag);

    List<Long> findUserIdByTagId(List<Long> userGenretag);
}
