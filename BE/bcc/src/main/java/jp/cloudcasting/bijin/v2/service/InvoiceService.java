package jp.cloudcasting.bijin.v2.service;

import java.util.List;
import java.util.Map;
import jp.cloudcasting.bijin.v2.model.command.AdminSaveBankAccountCommand;
import jp.cloudcasting.bijin.v2.model.command.SaveBankAccountCommand;
import jp.cloudcasting.bijin.v2.model.command.SaveTaxCodeCommand;
import jp.cloudcasting.bijin.v2.model.dto.BankAccountCsvDto;
import jp.cloudcasting.bijin.v2.model.dto.BankAccountDto;
import jp.cloudcasting.bijin.v2.model.dto.CastInfoDto;
import jp.cloudcasting.bijin.v2.model.dto.SettlementForCsv;
import org.springframework.lang.Nullable;

public interface InvoiceService {
    @Nullable
    BankAccountDto getBankAccount(long modelId);

    void saveBankAccount(long modelId, SaveBankAccountCommand command);

    void saveTaxCode(long modelId, SaveTaxCodeCommand command);

    void saveOrganizerBankAccount(long clientId, AdminSaveBankAccountCommand command);

    @Nullable
    BankAccountDto getOrganizerBankAccount(Long clientId);

    List<BankAccountCsvDto> findBankAccountCsvByProfileList(List<String> profileList);

    @Nullable
    CastInfoDto getCastInfo(Long userId);

    boolean checkTaxCode(Long userId);

    boolean hasEnterpriseTaxCode(Long userId);

    // key is profileCode
    Map<String, SettlementForCsv> getSettlementForCsvMap(List<String> profileCodeList);
}
