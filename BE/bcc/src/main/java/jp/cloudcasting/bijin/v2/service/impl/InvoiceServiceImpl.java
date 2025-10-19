package jp.cloudcasting.bijin.v2.service.impl;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.persistence.*;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.exception.BCCBadRequestException;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.repository.ClientRepository;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.v2.entity.AbstractBankAccount;
import jp.cloudcasting.bijin.v2.entity.BankAccountEntity;
import jp.cloudcasting.bijin.v2.entity.BankEntity;
import jp.cloudcasting.bijin.v2.entity.BranchEntity;
import jp.cloudcasting.bijin.v2.entity.OrganizerBankAccountEntity;
import jp.cloudcasting.bijin.v2.error.ErrorCode;
import jp.cloudcasting.bijin.v2.model.command.AdminSaveBankAccountCommand;
import jp.cloudcasting.bijin.v2.model.command.SaveBankAccountCommand;
import jp.cloudcasting.bijin.v2.model.command.SaveTaxCodeCommand;
import jp.cloudcasting.bijin.v2.model.dto.BankAccountCsvDto;
import jp.cloudcasting.bijin.v2.model.dto.BankAccountDto;
import jp.cloudcasting.bijin.v2.model.dto.CastInfoDto;
import jp.cloudcasting.bijin.v2.model.dto.SettlementForCsv;
import jp.cloudcasting.bijin.v2.model.enums.BankAccountNameType;
import jp.cloudcasting.bijin.v2.model.enums.BankAccountType;
import jp.cloudcasting.bijin.v2.repository.BankAccountRepository;
import jp.cloudcasting.bijin.v2.repository.BankRepository;
import jp.cloudcasting.bijin.v2.repository.BranchRepository;
import jp.cloudcasting.bijin.v2.repository.OrganizerBankAccountRepository;
import jp.cloudcasting.bijin.v2.service.InvoiceService;
import jp.cloudcasting.bijin.v2.service.TaxService;
import jp.cloudcasting.bijin.v2.util.CryptoTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceServiceImpl implements InvoiceService {

    private final ModelRepository modelRepository;
    private final BankAccountRepository bankAccountRepository;
    private final ClientRepository clientRepository;
    private final OrganizerBankAccountRepository organizerBankAccountRepository;
    private final BankRepository bankRepository;
    private final BranchRepository branchRepository;
    private final TaxService taxService;

    @PersistenceContext
    EntityManager entityManager;

    private static final String SELECT_BANK_ACCOUNT_CSV_SQL =
        "SELECT new jp.cloudcasting.bijin.v2.model.dto.BankAccountCsvDto" +
        "(u.name, " +
        "u.kana, " +
        "m.profileCode, " +
        "CASE WHEN m.organizerId IS NULL THEN b.accountNumber ELSE oba.accountNumber END AS accountNumber, " +
        "CASE WHEN m.organizerId IS NULL THEN b.accountHolderName ELSE oba.accountHolderName END AS accountHolderName, " +
        "CASE WHEN m.organizerId IS NULL THEN b.accountHolderNameKana ELSE oba.accountHolderNameKana END AS accountHolderNameKana," +
        "m.lastName," +
        "m.firstName," +
        "m.lastNameKana," +
        "m.firstNameKana," +
        "m.zip," +
        "m.currentPrefecturesId," +
        "m.address1," +
        "m.address2," +
        "u.created," +
        "CASE WHEN m.organizerId IS NULL THEN b.encryptionKey ELSE oba.encryptionKey END AS encryptionKey, " +
        "u.lastLogin," +
        "CASE WHEN m.organizerId IS NULL THEN b.remarks ELSE oba.remarks END AS remarks," +
        "m.organizerId," +
        "CASE WHEN m.organizerId IS NULL THEN b.businessCode ELSE oba.businessCode END AS businessCode," +
        "CASE WHEN m.organizerId IS NULL THEN b.accountType ELSE oba.accountType END AS accountType," +
        "CASE WHEN m.organizerId IS NULL THEN b.bankCode ELSE oba.bankCode END AS bankCode," +
        "CASE WHEN m.organizerId IS NULL THEN b.branchCode ELSE oba.branchCode END AS branchCode," +
        "CASE WHEN m.organizerId IS NULL THEN b.taxCode ELSE oba.taxCode END AS taxCode," +
        "u2.kana," +
        "CASE WHEN m.organizerId IS NULL THEN b.accountNameType ELSE oba.accountNameType END AS accountNameType," +
        "CASE WHEN m.organizerId IS NULL THEN b.bankName ELSE oba.bankName END AS bankName," +
        "CASE WHEN m.organizerId IS NULL THEN b.branchName ELSE oba.branchName END AS branchName) " +
        "FROM Model m " +
        "LEFT JOIN User u ON m.userId = u.id " +
        "LEFT JOIN BankAccountEntity b ON m.userId = b.id " +
        "LEFT JOIN User u2 ON m.organizerId = u2.id " +
        "LEFT JOIN OrganizerBankAccountEntity oba ON u2.id = oba.userId ";

    private static final String GET_SETTLEMENT_FOR_CSV_SQL =
        "select m.profile_code                                                    as profileCode, " +
        "       IF(m.organizer_id IS NULL, ba.tax_code, oba.tax_code)             as taxCode, " +
        "       IF(m.organizer_id IS NULL, ba.encryption_key, oba.encryption_key) as encryptionKey, " +
        "       u.name                                                            as productionName " +
        "from model m " +
        "         left join user u on u.id = m.organizer_id " +
        "         left join bank_account ba on m.user_id = ba.model_id " +
        "         left join organizer_bank_account oba on m.organizer_id = oba.user_id " +
        "WHERE m.profile_code IN (:profileCodeList)";

    @Override
    @Transactional(readOnly = true)
    public BankAccountDto getBankAccount(long modelId) {
        Model model = getModelEntity(modelId);
        if (Objects.nonNull(model.getOrganizerId())) {
            return getOrganizerBankAccount(model.getOrganizerId());
        }
        return bankAccountRepository.findById(modelId).map(InvoiceServiceImpl::toBankAccountDto).orElse(null);
    }

    @Override
    @Transactional
    public void saveBankAccount(long modelId, SaveBankAccountCommand command) {
        Model model = getModelEntity(modelId);
        if (Objects.nonNull(model.getOrganizerId())) {
            throw new BCCBadRequestException(
                String.format("Can not save bank account of model is in production. modelId: %s", modelId)
            );
        }
        BankEntity bank = getBankEntity(command.getBankCode());
        BranchEntity branch = getBranchEntity(command.getBankCode(), command.getBranchCode(), command.getBranchName());
        saveBankAccount(model, bank, branch, command);
    }

    @Override
    @Transactional
    public void saveTaxCode(long modelId, SaveTaxCodeCommand command) {
        // get and validate
        BankAccountEntity entity = getBankAccountEntity(modelId);
        taxService.checkTaxCode(command.getTaxCode());

        // save
        CryptoTool crypto = CryptoTool.of(entity.getEncryptionKey());
        entity.setTaxCode(crypto.encrypt(command.getTaxCode()));
        bankAccountRepository.save(entity);
    }

    @Override
    @Transactional
    public void saveOrganizerBankAccount(long clientId, AdminSaveBankAccountCommand command) {
        // get and validate
        Client client = getClientEntity(clientId);
        BankEntity bank = getBankEntity(command.getBankCode());
        BranchEntity branch = getBranchEntity(command.getBankCode(), command.getBranchCode(), command.getBranchName());
        if (StringUtils.isNotBlank(command.getTaxCode())) {
            taxService.checkTaxCode(command.getTaxCode());
        }

        // save organizer bank account
        OrganizerBankAccountEntity entity = organizerBankAccountRepository.findById(client.getUserId()).orElse(null);
        if (entity == null) {
            entity = new OrganizerBankAccountEntity();
            entity.setUserId(clientId);
            entity.setEncryptionKey(CryptoTool.init().getSecretKey());
        }
        setEntity(entity, command, bank, branch);
        entity.setAgencyCode(command.getAgencyCode());
        organizerBankAccountRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public BankAccountDto getOrganizerBankAccount(Long clientId) {
        return organizerBankAccountRepository.findById(clientId).map(InvoiceServiceImpl::toBankAccountDto).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankAccountCsvDto> findBankAccountCsvByProfileList(List<String> profileList) {
        // build sql and params
        String sql = SELECT_BANK_ACCOUNT_CSV_SQL;
        Map<String, Object> params = new HashMap<>();

        List<String> profileCodes = profileList
            .stream()
            .filter(Objects::nonNull)
            .map(String::trim)
            .collect(Collectors.toList());
        if (!profileCodes.isEmpty()) {
            sql += " WHERE m.profileCode IN (:profileCodes) ";
            params.put("profileCodes", profileCodes);
        }

        // create query and get result
        TypedQuery<BankAccountCsvDto> query = entityManager.createQuery(sql, BankAccountCsvDto.class);
        params.forEach(query::setParameter);
        return query.getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public CastInfoDto getCastInfo(Long userId) {
        return modelRepository
            .getCastInfo(userId)
            .orElseThrow(() -> new BCCEntityNotFoundException(String.format("Model not found. modelId %s", userId)));
    }

    private void saveBankAccount(Model model, BankEntity bank, BranchEntity branch, SaveBankAccountCommand command) {
        BankAccountEntity entity = bankAccountRepository.findById(model.getUserId()).orElse(null);
        if (entity == null) {
            entity = new BankAccountEntity();
            entity.setId(model.getUserId());
            entity.setProfileCode(model.getProfileCode());
            entity.setEncryptionKey(CryptoTool.init().getSecretKey());
        }
        setEntity(entity, command, bank, branch);
        bankAccountRepository.save(entity);
    }

    private Model getModelEntity(long modelId) {
        return modelRepository
            .findById(modelId)
            .orElseThrow(() -> new BCCEntityNotFoundException(String.format("Model not found. modelId %s", modelId)));
    }

    private BankAccountEntity getBankAccountEntity(long modelId) {
        return bankAccountRepository
            .findById(modelId)
            .orElseThrow(() ->
                new BCCEntityNotFoundException(String.format("BankAccount not found. modelId %s", modelId))
            );
    }

    private Client getClientEntity(Long clientId) {
        return clientRepository
            .findById(clientId)
            .orElseThrow(() -> new BCCEntityNotFoundException(String.format("Client not found. clientId %s", clientId))
            );
    }

    private BankEntity getBankEntity(String bankCode) {
        return bankRepository
            .findById(bankCode)
            .orElseThrow(() ->
                ErrorCode.BANK_NOT_EXIST.asException(String.format("Bank not found. bankCode %s", bankCode))
            );
    }

    private BranchEntity getBranchEntity(String bankCode, String branchCode, String branchName) {
        List<BranchEntity> branches = branchRepository.findAllByBankCodeAndBranchCode(bankCode, branchCode);
        if (branches.isEmpty()) {
            throw ErrorCode.BRANCH_NOT_EXIST.asException(
                String.format("Branch not found. bankCode %s branchCode %s", bankCode, branchCode)
            );
        }
        for (BranchEntity branch : branches) {
            if (Objects.equals(branch.getName(), branchName)) {
                return branch;
            }
        }
        // TODO throw exception or log error, warn?
        log.warn(
            "invalid branchName, return first. bankCode {}, branchCode {}, branchName {}",
            bankCode,
            branchCode,
            branchName
        );
        return branches.get(0);
    }

    private void setEntity(
        AbstractBankAccount entity,
        SaveBankAccountCommand command,
        BankEntity bank,
        BranchEntity branch
    ) {
        CryptoTool crypto = CryptoTool.of(entity.getEncryptionKey());
        if (command instanceof AdminSaveBankAccountCommand) {
            entity.setTaxCode(crypto.encrypt(((AdminSaveBankAccountCommand) command).getTaxCode()));
        } else {
            command.validateCommandForCast();
        }
        entity.setEncryptionKey(crypto.getSecretKey());
        entity.setBankName(bank.getName());
        entity.setBranchName(branch.getName());
        entity.setAccountNumber(crypto.encrypt(command.getAccountNumber()));
        entity.setAccountHolderName(crypto.encrypt(command.getAccountHolderName()));
        entity.setAccountHolderNameKana(crypto.encrypt(command.getAccountHolderNameKana()));
        entity.setRemarks(crypto.encrypt(command.getRemarks()));
        entity.setAccountType(command.getAccountType().getValue());
        entity.setAccountNameType(command.getAccountNameType().getValue());
        entity.setBusinessCode(crypto.encrypt(command.getBusinessCode()));
        entity.setBankCode(command.getBankCode());
        entity.setBranchCode(command.getBranchCode());
    }

    private static BankAccountDto toBankAccountDto(AbstractBankAccount entity) {
        CryptoTool crypto = CryptoTool.of(entity.getEncryptionKey());
        BankAccountDto dto = new BankAccountDto();
        dto.setAccountType(BankAccountType.getEnum(entity.getAccountType()));
        dto.setAccountNameType(BankAccountNameType.getEnum(entity.getAccountNameType()));
        dto.setAccountNumber(crypto.decrypt(entity.getAccountNumber()));
        dto.setBankCode(entity.getBankCode());
        dto.setBankName(entity.getBankName());
        dto.setBranchCode(entity.getBranchCode());
        dto.setBranchName(entity.getBranchName());
        dto.setAccountHolderName(crypto.decrypt(entity.getAccountHolderName()));
        dto.setAccountHolderNameKana(crypto.decrypt(entity.getAccountHolderNameKana()));
        dto.setRemarks(crypto.decrypt(entity.getRemarks()));
        dto.setTaxCode(crypto.decrypt(entity.getTaxCode()));
        dto.setBusinessCode(crypto.decrypt(entity.getBusinessCode()));
        return dto;
    }

    @Override
    public boolean checkTaxCode(Long userId) {
        Model modelEntity = getModelEntity(userId);
        String taxCode = null;
        if (modelEntity.getOrganizerId() != null) {
            Optional<OrganizerBankAccountEntity> organizerBankAccountEntity = organizerBankAccountRepository.findById(
                modelEntity.getOrganizerId()
            );
            if (organizerBankAccountEntity.isPresent()) {
                taxCode = organizerBankAccountEntity.get().getTaxCode();
            }
        } else {
            Optional<BankAccountEntity> bankAccountEntity = bankAccountRepository.findById(userId);
            if (bankAccountEntity.isPresent()) {
                taxCode = bankAccountEntity.get().getTaxCode();
            }
        }

        return StringUtils.isNotBlank(taxCode);
    }

    @Override
    public boolean hasEnterpriseTaxCode(Long userId) {
        Optional<OrganizerBankAccountEntity> organizerBankAccountEntity = organizerBankAccountRepository.findById(
            userId
        );
        if (organizerBankAccountEntity.isPresent()) {
            return Objects.nonNull(organizerBankAccountEntity.get().getTaxCode());
        }
        return false;
    }

    @Override
    public Map<String, SettlementForCsv> getSettlementForCsvMap(List<String> profileCodeList) {
        if (profileCodeList.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Tuple> tuples = entityManager
            .createNativeQuery(GET_SETTLEMENT_FOR_CSV_SQL, Tuple.class)
            .setParameter("profileCodeList", profileCodeList)
            .getResultList();
        return tuples.stream()
            .collect(Collectors.toMap(t -> t.get("profileCode", String.class), InvoiceServiceImpl::toSettlementForCsv));
    }

    private static SettlementForCsv toSettlementForCsv(Tuple tuple) {
        return new SettlementForCsv(
            Crypto.decrypt(tuple.get("taxCode", String.class), tuple.get("encryptionKey", String.class)),
            tuple.get("productionName", String.class)
        );
    }
}
