package jp.cloudcasting.bijin.v2.service.impl;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.persistence.EntityManager;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.v2.client.bankcode.BankcodeClient;
import jp.cloudcasting.bijin.v2.client.bankcode.model.BcBranch;
import jp.cloudcasting.bijin.v2.entity.BankEntity;
import jp.cloudcasting.bijin.v2.entity.BranchEntity;
import jp.cloudcasting.bijin.v2.model.dto.AdminBranchDto;
import jp.cloudcasting.bijin.v2.model.dto.BranchDto;
import jp.cloudcasting.bijin.v2.model.dto.PageDto;
import jp.cloudcasting.bijin.v2.model.query.SearchBranchQuery;
import jp.cloudcasting.bijin.v2.repository.BankRepository;
import jp.cloudcasting.bijin.v2.repository.BranchRepository;
import jp.cloudcasting.bijin.v2.service.BranchService;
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
public class BranchServiceImpl implements BranchService {

    private static final Duration CACHE_TIME = Duration.ofHours(1);

    private final EntityManager em;
    private final BankRepository bankRepository;
    private final BranchRepository branchRepository;
    private final BankcodeClient bankcodeClient;

    @Override
    @Transactional
    public PageDto<BranchDto> searchBranch(SearchBranchQuery query) {
        BankEntity bank = bankRepository
            .findById(query.getBankCode())
            .orElseThrow(() -> new BCCEntityNotFoundException("Not found bank by code = " + query.getBankCode()));

        Page<BranchEntity> page = getBranchEntityPage(query);

        return PageUtils.toPageDto(page.map(branch -> toBranchDto(bank, branch)));
    }

    @Override
    @Transactional
    public PageDto<AdminBranchDto> searchAdminBranch(SearchBranchQuery query) {
        BankEntity bank = bankRepository
            .findById(query.getBankCode())
            .orElseThrow(() -> new BCCEntityNotFoundException("Not found bank by code = " + query.getBankCode()));
        Page<BranchEntity> page = getBranchEntityPage(query);

        return PageUtils.toPageDto(page.map(branch -> toAdminBranchDto(bank, branch)));
    }

    private Page<BranchEntity> getBranchEntityPage(SearchBranchQuery query) {
        cacheBranchesIfNeed(query.getBankCode());

        Pageable pageable = PageUtils.toDataPageable(query);
        Page<BranchEntity> page;
        if (StringUtils.isBlank(query.getFullWidthKana())) {
            page = branchRepository.findAllByBankCodeOrderByFullWidthKana(query.getBankCode(), pageable);
        } else {
            page =
                branchRepository.findAllByBankCodeAndFullWidthKanaContainsOrderByFullWidthKana(
                    query.getBankCode(),
                    query.getFullWidthKana(),
                    pageable
                );
        }

        return page;
    }

    private void cacheBranchesIfNeed(String bankCode) {
        LocalDateTime createdAt = DbUtils.findFirst(
            em
                .createQuery("SELECT createdAt FROM BranchEntity WHERE bankCode = :bankCode", LocalDateTime.class)
                .setParameter("bankCode", bankCode)
        );
        LocalDateTime now = LocalDateTime.now();
        if (createdAt != null && createdAt.plus(CACHE_TIME).isAfter(LocalDateTime.now())) {
            return;
        }
        log.info("START cache branches by bankCode {}", bankCode);

        List<BranchEntity> entities = new ArrayList<>();
        bankcodeClient
            .getAllBranches(bankCode)
            .stream()
            .filter(BranchServiceImpl::isValid)
            .collect(Collectors.groupingBy(BcBranch::getCode))
            .values()
            .forEach(list -> {
                for (int i = 0; i < list.size(); i++) {
                    entities.add(toEntity(bankCode, list.get(i), i, now));
                }
            });

        int deletedRows = branchRepository.deleteAllRowsByBankCode(bankCode);
        DbUtils.insertAll(em, entities);
        em.flush();

        log.info(
            "END cache branches by bankCode {}, delete {} rows, insert {} rows, process time {} ms",
            bankCode,
            deletedRows,
            entities.size(),
            ChronoUnit.MILLIS.between(now, LocalDateTime.now())
        );
    }

    private static boolean isValid(BcBranch branch) {
        return StringUtils.isNotBlank(branch.getName()) && StringUtils.isNotBlank(branch.getFullWidthKana());
    }

    private static BranchEntity toEntity(String bankCode, BcBranch bcBranch, int i, LocalDateTime now) {
        BranchEntity branchEntity = new BranchEntity();
        branchEntity.setId(Integer.parseInt(bankCode) * 1000 * 100 + Integer.parseInt(bcBranch.getCode()) * 100 + i);
        branchEntity.setBankCode(bankCode);
        branchEntity.setBranchCode(bcBranch.getCode());
        branchEntity.setName(bcBranch.getName());
        branchEntity.setHalfWidthKana(bcBranch.getHalfWidthKana());
        branchEntity.setFullWidthKana(bcBranch.getFullWidthKana());
        branchEntity.setHiragana(bcBranch.getHiragana());
        branchEntity.setCreatedAt(now);
        return branchEntity;
    }

    private static BranchDto toBranchDto(BankEntity bank, BranchEntity branch) {
        BranchDto dto = new BranchDto();
        dto.setBankCode(bank.getCode());
        dto.setBankName(bank.getName());
        dto.setBranchCode(branch.getBranchCode());
        dto.setBranchName(branch.getName());
        return dto;
    }

    private static AdminBranchDto toAdminBranchDto(BankEntity bank, BranchEntity branch) {
        AdminBranchDto dto = new AdminBranchDto();
        dto.setBankCode(bank.getCode());
        dto.setBankName(bank.getName());
        dto.setBranchCode(branch.getBranchCode());
        dto.setBranchName(branch.getName());
        dto.setFullWidthKana(branch.getFullWidthKana());
        return dto;
    }
}
