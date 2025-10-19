package jp.cloudcasting.bijin.v2.service;

import jp.cloudcasting.bijin.v2.model.dto.AdminBankDto;
import jp.cloudcasting.bijin.v2.model.dto.BankDto;
import jp.cloudcasting.bijin.v2.model.dto.PageDto;
import jp.cloudcasting.bijin.v2.model.query.SearchBankQuery;

public interface BankService {
    PageDto<BankDto> searchBankForCast(SearchBankQuery query);

    PageDto<AdminBankDto> searchAdminBank(SearchBankQuery query);
}
