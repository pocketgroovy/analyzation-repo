package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.AllianceListDto;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public interface AlliancePagingRepository {

    Page<AllianceListDto> getAlliancePage(Pageable pageable);

}
