package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.JobTemplateLightDto;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * Created by k-kato on 2017/02/10.
 */
public interface JobTemplatePagingRepository {

    Page<JobTemplateLightDto> getJobTemplatesPage(
            Pageable pageable);

}
