package jp.cloudcasting.bijin.v2.service.impl;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;

import jp.cloudcasting.bijin.v2.client.bankcode.BankcodeClient;
import jp.cloudcasting.bijin.v2.client.bankcode.model.BcBank;
import jp.cloudcasting.bijin.v2.entity.BankEntity;
import jp.cloudcasting.bijin.v2.model.dto.AdminBankDto;
import jp.cloudcasting.bijin.v2.model.dto.BankDto;
import jp.cloudcasting.bijin.v2.model.dto.PageDto;
import jp.cloudcasting.bijin.v2.model.query.SearchBankQuery;
import jp.cloudcasting.bijin.v2.repository.BankRepository;
import jp.cloudcasting.bijin.v2.service.BankService;
import jp.cloudcasting.bijin.v2.util.DbUtils;
import jp.cloudcasting.bijin.v2.util.PageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BankServiceImpl implements BankService {

    private static final Duration CACHE_TIME = Duration.ofHours(1);

    private static final List<String> CAST_SEARCH_BANK_CODE = Arrays.asList("00200", "00300", "00700", "00800", "00900", "01100", "01300", "01400", "01500", "01600", "01800", "01900", "02000", "02100", "02200", "02300", "02400", "03100", "03400");

    private final EntityManager em;
    private final BankRepository bankRepository;
    private final BankcodeClient bankcodeClient;

    @Override
    @Transactional
    public PageDto<BankDto> searchBankForCast(SearchBankQuery query) {
        cacheBanksIfNeed();

        Pageable pageable = PageUtils.toDataPageable(query);
        Page<BankEntity> page;

        if (StringUtils.isBlank(query.getFullWidthKana())) {
            page = bankRepository.findAllByOrderByFullWidthKanaForCast(pageable, CAST_SEARCH_BANK_CODE);
        } else {
            page =
                    bankRepository.findAllByFullWidthKanaContainsOrderByFullWidthKanaForCast(pageable, CAST_SEARCH_BANK_CODE, query.getFullWidthKana());
        }

        return PageUtils.toPageDto(page.map(BankServiceImpl::toBankDto));
    }

    @Override
    @Transactional
    public PageDto<AdminBankDto> searchAdminBank(SearchBankQuery query) {
        cacheBanksIfNeed();
        Page<BankEntity> page = getBankEntityPage(query);
        return PageUtils.toPageDto(page.map(BankServiceImpl::toAdminBankDto));
    }

    private void cacheBanksIfNeed() {
        LocalDateTime createdAt = DbUtils.findFirst(
                em.createQuery("SELECT createdAt FROM BankEntity", LocalDateTime.class)
        );
        LocalDateTime now = LocalDateTime.now();
        if (createdAt != null && createdAt.plus(CACHE_TIME).isAfter(LocalDateTime.now())) {
            return;
        }
        log.info("START cache banks");

        List<BankEntity> entities = bankcodeClient
                .getAllBanks()
                .stream()
                .filter(BankServiceImpl::isValid)
                .map(bank -> toEntity(bank, now))
                .collect(Collectors.toList());

        int deletedRows = bankRepository.deleteAllRows();
        DbUtils.insertAll(em, entities);
        em.flush();

        log.info(
                "END cache banks, delete {} rows, insert {} rows, process time {} ms",
                deletedRows,
                entities.size(),
                ChronoUnit.MILLIS.between(now, LocalDateTime.now())
        );
    }

    private static boolean isValid(BcBank bank) {
        return StringUtils.isNotBlank(bank.getName()) && StringUtils.isNotBlank(bank.getFullWidthKana());
    }

    private static BankEntity toEntity(BcBank bcBank, LocalDateTime now) {
        BankEntity bankEntity = new BankEntity();
        bankEntity.setCode(bcBank.getCode());
        bankEntity.setName(bcBank.getName());
        bankEntity.setHalfWidthKana(bcBank.getHalfWidthKana());
        bankEntity.setFullWidthKana(bcBank.getFullWidthKana());
        bankEntity.setHiragana(bcBank.getHiragana());
        bankEntity.setBusinessTypeCode(bcBank.getBusinessTypeCode());
        bankEntity.setBusinessType(bcBank.getBusinessType());
        bankEntity.setCreatedAt(now);
        return bankEntity;
    }

    private static BankDto toBankDto(BankEntity bankEntity) {
        BankDto bankDto = new BankDto();
        bankDto.setCode(bankEntity.getCode());
        bankDto.setName(bankEntity.getName());
        return bankDto;
    }

    private static AdminBankDto toAdminBankDto(BankEntity bankEntity) {
        AdminBankDto adminBankDto = new AdminBankDto();
        adminBankDto.setCode(bankEntity.getCode());
        adminBankDto.setName(bankEntity.getName());
        adminBankDto.setFullWidthKana(bankEntity.getFullWidthKana());
        return adminBankDto;
    }

    private Page<BankEntity> getBankEntityPage(SearchBankQuery query) {
        cacheBanksIfNeed();

        Pageable pageable = PageUtils.toDataPageable(query);
        Page<BankEntity> page;

        if (StringUtils.isBlank(query.getFullWidthKana())) {
            page = bankRepository.findAllByOrderByFullWidthKana(pageable);
        } else {
            page =
                    bankRepository.findAllByFullWidthKanaContainsOrderByFullWidthKana(query.getFullWidthKana(), pageable);
        }
        return page;
    }
}
