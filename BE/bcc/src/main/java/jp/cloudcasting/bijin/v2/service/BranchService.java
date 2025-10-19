package jp.cloudcasting.bijin.v2.service;

import jp.cloudcasting.bijin.v2.model.dto.AdminBranchDto;
import jp.cloudcasting.bijin.v2.model.dto.BranchDto;
import jp.cloudcasting.bijin.v2.model.dto.PageDto;
import jp.cloudcasting.bijin.v2.model.query.SearchBranchQuery;

public interface BranchService {
    PageDto<BranchDto> searchBranch(SearchBranchQuery query);

    PageDto<AdminBranchDto> searchAdminBranch(SearchBranchQuery query);
}
