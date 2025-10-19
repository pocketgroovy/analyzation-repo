package jp.cloudcasting.bijin.v2.service.impl;

import jp.cloudcasting.bijin.common.entity.ProdPaymentStatement;
import jp.cloudcasting.bijin.common.entity.ProdPaymentStatementMonth;
import jp.cloudcasting.bijin.common.entity.ProdPaymentStatementMonthAddName;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.portal.service.ClientService;
import jp.cloudcasting.bijin.v2.error.ErrorCode;
import jp.cloudcasting.bijin.v2.model.dto.DetailLineErrorImportCsvDto;
import jp.cloudcasting.bijin.v2.model.dto.ProductionPaymentStatementCsvDto;
import jp.cloudcasting.bijin.v2.model.dto.ProductionPaymentStatementDetailCsvDto;
import jp.cloudcasting.bijin.v2.model.dto.ResultImportCsvDto;
import jp.cloudcasting.bijin.v2.model.enums.CsvErrorMessages;
import jp.cloudcasting.bijin.v2.repository.ProductionPaymentStatementDetailRepository;
import jp.cloudcasting.bijin.v2.repository.ProductionPaymentStatementAddNameRepository;
import jp.cloudcasting.bijin.v2.repository.ProductionPaymentStatementRepository;
import jp.cloudcasting.bijin.v2.service.ProductionPaymentStatementService;
import jp.cloudcasting.bijin.v2.util.CsvUtil;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import jp.cloudcasting.bijin.v2.util.MapperUtils;
import jp.cloudcasting.bijin.v2.util.ValidationUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Service
@RequiredArgsConstructor
public class ProductionPaymentStatementServiceImpl implements ProductionPaymentStatementService {

    private static final String CSV_EXTENSION = "csv";
    private static final int MAX_LENGTH_7 = 7;
    private static final int MAX_LENGTH_10 = 10;
    private static final int MAX_LENGTH_30 = 30;
    private static final int MAX_LENGTH_50 = 50;

    private static final String[] dateFormats = {
            "yyyy/MM/dd",
            "yyyy/M/dd",
            "yyyy/MM/d",
            "yyyy/M/d"
    };

    private static final String LOCAL_DATE_PATTERN = "yyyy/M/dd";

    @Autowired
    ModelRepository modelRepository;

    @Autowired
    ProductionPaymentStatementAddNameRepository productionPaymentStatementAddNameRepository;

    @Autowired
    ProductionPaymentStatementRepository productionPaymentStatementRepository;

    @Autowired
    ProductionPaymentStatementDetailRepository productionPaymentStatementDetailRepository;

    @Autowired
    ClientService clientService;

    @Override
    public Page<ProdPaymentStatementMonthAddName> getPage(Pageable pageable) {
        Page<ProdPaymentStatementMonthAddName> page;
        page = productionPaymentStatementAddNameRepository.getAll(pageable);
        return page;
    }

    @Override
    public Page<ProdPaymentStatementMonthAddName> searchPage(String searchKey, Pageable pageable) {
        return productionPaymentStatementAddNameRepository.findByProductionCodeContainingIgnoreCase(searchKey.trim(), pageable);
    }

    @Override
    @Transactional(readOnly = false)
    public ResultImportCsvDto importPaymentStatementData(MultipartFile csv) throws ExecutionException, InterruptedException, IOException {
        ResultImportCsvDto result = new ResultImportCsvDto();
        validateImportCsv(
                csv,
                ProductionPaymentStatementCsvDto.PAYMENT_CSV_REQUIRED_HEADERS
        );
        List<ProductionPaymentStatementCsvDto> dataList = CsvUtil.readCsv(csv, ProductionPaymentStatementCsvDto.class);
        LinkedHashMap<String, Object> dataListHandled = handlePaymentStatementImported(dataList);
        List<ProdPaymentStatementMonth> validDataList = MapperUtils.getObjectListFromMap(dataListHandled, "validDataList", ProdPaymentStatementMonth.class);
        List<DetailLineErrorImportCsvDto> detailLineErrorList = MapperUtils.getObjectListFromMap(dataListHandled, "detailLineErrorList", DetailLineErrorImportCsvDto.class);

        result.setTotalSuccessfulLine(validDataList.size());
        result.setTotalFailedLine(detailLineErrorList.size());
        result.setTotalLineImported(dataList.size());
        result.setDetailLineErrorList(detailLineErrorList);

        HashSet<ProdPaymentStatementMonth> set = new HashSet<ProdPaymentStatementMonth>(validDataList);
        validDataList.clear();
        validDataList.addAll(set);

        productionPaymentStatementRepository.saveAll(validDataList);

        return result;
    }

    @Override
    @Transactional(readOnly = false)
    public ResultImportCsvDto importPaymentStatementDetailData(MultipartFile csv) throws ExecutionException, InterruptedException, IOException {
        ResultImportCsvDto result = new ResultImportCsvDto();
        validateImportCsv(
                csv,
                ProductionPaymentStatementDetailCsvDto.PAYMENT_CSV_REQUIRED_HEADERS
        );
        List<ProductionPaymentStatementDetailCsvDto> dataList = CsvUtil.readCsv(csv, ProductionPaymentStatementDetailCsvDto.class);
        LinkedHashMap<String, Object> dataListHandled = handlePaymentStatementDetailImported(dataList);
        List<ProdPaymentStatement> validDataList = MapperUtils.getObjectListFromMap(dataListHandled, "validDataList", ProdPaymentStatement.class);
        List<DetailLineErrorImportCsvDto> detailLineErrorList = MapperUtils.getObjectListFromMap(dataListHandled, "detailLineErrorList", DetailLineErrorImportCsvDto.class);

        result.setTotalSuccessfulLine(validDataList.size());
        result.setTotalFailedLine(detailLineErrorList.size());
        result.setTotalLineImported(dataList.size());
        result.setDetailLineErrorList(detailLineErrorList);

        HashSet<ProdPaymentStatement> set = new HashSet<ProdPaymentStatement>(validDataList);
        validDataList.clear();
        validDataList.addAll(set);

        productionPaymentStatementDetailRepository.saveAll(validDataList);

        return result;
    }

    @Override
    @Transactional(readOnly = false)
    @Modifying(clearAutomatically = true)
    public void delete(long id) {
        ProdPaymentStatementMonth prodPaymentStatementMonth =
                productionPaymentStatementRepository.findById(id).orElse(null);
        if (Objects.nonNull(prodPaymentStatementMonth)) {
            productionPaymentStatementRepository.deleteById(prodPaymentStatementMonth.getId());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
            String formattedString = prodPaymentStatementMonth.getPaymentDate().format(formatter);
            productionPaymentStatementDetailRepository.deleteAllByProductionCodeAndPaymentDate(
                    prodPaymentStatementMonth.getProductionCode(), formattedString);
        }

    }

    private void validateImportCsv(MultipartFile csv,
                                   String[] requiredHeader) throws IOException {
        if (csv.isEmpty()) {
            throw ErrorCode.BAD_REQUEST.asException();
        }

        String csvName = csv.getOriginalFilename();
        if (StringUtils.isBlank(csvName)) {
            throw ErrorCode.BAD_REQUEST.asException();
        }

        String csvExtension = csvName.substring(csvName.lastIndexOf(".") + 1);
        if (!csvExtension.equals(CSV_EXTENSION)) {
            throw ErrorCode.CSV_HAS_WRONG_FILE_FORMAT.asException();
        }

        org.mozilla.universalchardet.UniversalDetector detector =
                new org.mozilla.universalchardet.UniversalDetector(null);
        try {
            detector.handleData(csv.getBytes(), 0, csv.getBytes().length);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        detector.dataEnd();
        String encoding = detector.getDetectedCharset();
        detector.reset();
        if (StringUtils.isBlank(encoding) || !encoding.equals("SHIFT_JIS")) {
            throw ErrorCode.CSV_HAS_WRONG_ENCODING.asException();
        }

        try (InputStream inputStream = csv.getInputStream();
             InputStreamReader inputStreamReader = new InputStreamReader(inputStream, Charset.forName("Shift_JIS"));
             BufferedReader reader = new BufferedReader(inputStreamReader)) {

            String headerLine = reader.readLine();
            String[] headerFields = headerLine.split(",");
            checkRequiredHeaderFieldsExist(headerFields, requiredHeader);
        } catch (IOException e) {
            throw ErrorCode.CSV_HAS_WRONG_ENCODING.asException();
        }
    }

    private void checkRequiredHeaderFieldsExist(String[] headerFields, String[] requiredHeader) {
        if (headerFields.length != requiredHeader.length) {
            throw ErrorCode.CSV_COLUMN_HEADER_HAS_WRONG_NUMBER.asException();
        }
        for (int i = 0; i < requiredHeader.length; i++) {
            final int pos = i;
            boolean fieldExists = Arrays.asList(headerFields).stream().anyMatch(x -> x.equals(requiredHeader[pos]));
            if (!fieldExists) {
                throw ErrorCode.CSV_COLUMN_HEADER_HAS_WRONG_NAME_FORMAT.asException();
            }
        }
    }

    private LinkedHashMap<String, Object> handlePaymentStatementImported(List<ProductionPaymentStatementCsvDto> dataList) throws ExecutionException, InterruptedException {
        if (CollectionUtils.isEmpty(dataList)) {
            throw ErrorCode.CSV_HAS_NO_DATA.asException();
        }

        LinkedHashMap<String, Object> result = processDataAsync(dataList).get();

        List<ProdPaymentStatementMonth> validDataList = ((List<ProdPaymentStatementMonth>) result.get("validDataList"));
        result.put("validDataList", validDataList);

        return result;
    }

    public CompletableFuture<LinkedHashMap<String, Object>> processDataAsync(List<ProductionPaymentStatementCsvDto> dataList) {
        int batchSize = 2500;
        int totalRecords = dataList.size();
        int numBatches = (int) Math.ceil((double) totalRecords / batchSize);

        List<CompletableFuture<LinkedHashMap<String, Object>>> futures = new ArrayList<>();

        for (int i = 0; i < numBatches; i++) {
            final int startIndex = i * batchSize;
            final int endIndex = Math.min((i + 1) * batchSize, totalRecords);

            List<ProductionPaymentStatementCsvDto> subList = dataList.subList(startIndex, endIndex);

            CompletableFuture<LinkedHashMap<String, Object>> future = CompletableFuture.supplyAsync(() -> processBatch(subList));
            futures.add(future);
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApplyAsync((Void) -> {
                    LinkedHashMap<String, Object> result = new LinkedHashMap<>();
                    List<ProdPaymentStatementMonthAddName> validDataList = new ArrayList<>();
                    List<DetailLineErrorImportCsvDto> detailLineErrorList = new ArrayList<>();

                    for (CompletableFuture<LinkedHashMap<String, Object>> future : futures) {
                        try {
                            LinkedHashMap<String, Object> batchResult = future.get();
                            validDataList.addAll((List<ProdPaymentStatementMonthAddName>) batchResult.get("validDataList"));
                            detailLineErrorList.addAll((List<DetailLineErrorImportCsvDto>) batchResult.get("detailLineErrorList"));
                        } catch (InterruptedException | ExecutionException e) {
                            // Handle exception
                        }
                    }

                    result.put("validDataList", validDataList);
                    result.put("detailLineErrorList", detailLineErrorList);
                    return result;
                });
    }

    private LinkedHashMap<String, Object> processBatch(List<ProductionPaymentStatementCsvDto> subList) {
        LinkedHashMap<String, Object> batchResult = new LinkedHashMap<>();
        List<ProdPaymentStatementMonth> validDataList = new ArrayList<>();
        List<DetailLineErrorImportCsvDto> detailLineErrorList = new ArrayList<>();
        for (int i = 0; i < subList.size(); i++) {
            int currentLine = i + 2;
            ProductionPaymentStatementCsvDto dto = subList.get(i);
            DetailLineErrorImportCsvDto errorLine = validateEachLineProductionPaymentStatementCsv(currentLine, dto);

            if (Objects.isNull(errorLine)) {
                validDataList.add(toProdPaymentStatement(dto));
            } else {
                detailLineErrorList.add(errorLine);
            }
        }

        batchResult.put("validDataList", validDataList);
        batchResult.put("detailLineErrorList", detailLineErrorList);

        return batchResult;
    }


    private LinkedHashMap<String, Object> handlePaymentStatementDetailImported(List<ProductionPaymentStatementDetailCsvDto> dataList) throws ExecutionException, InterruptedException {
        if (CollectionUtils.isEmpty(dataList)) {
            throw ErrorCode.CSV_HAS_NO_DATA.asException();

        }
        LinkedHashMap<String, Object> result = processDetailDataAsync(dataList).get();

        List<ProdPaymentStatement> validDataList = ((List<ProdPaymentStatement>) result.get("validDataList"));
        result.put("validDataList", validDataList);

        return result;
    }

    public CompletableFuture<LinkedHashMap<String, Object>> processDetailDataAsync(List<ProductionPaymentStatementDetailCsvDto> dataList) {
        int batchSize = 2500;
        int totalRecords = dataList.size();
        int numBatches = (int) Math.ceil((double) totalRecords / batchSize);

        List<CompletableFuture<LinkedHashMap<String, Object>>> futures = new ArrayList<>();

        for (int i = 0; i < numBatches; i++) {
            final int startIndex = i * batchSize;
            final int endIndex = Math.min((i + 1) * batchSize, totalRecords);

            List<ProductionPaymentStatementDetailCsvDto> subList = dataList.subList(startIndex, endIndex);

            CompletableFuture<LinkedHashMap<String, Object>> future = CompletableFuture.supplyAsync(() -> processBatchDetail(subList));
            futures.add(future);
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApplyAsync((Void) -> {
                    LinkedHashMap<String, Object> result = new LinkedHashMap<>();
                    List<ProdPaymentStatement> validDataList = new ArrayList<>();
                    List<DetailLineErrorImportCsvDto> detailLineErrorList = new ArrayList<>();

                    for (CompletableFuture<LinkedHashMap<String, Object>> future : futures) {
                        try {
                            LinkedHashMap<String, Object> batchResult = future.get();
                            validDataList.addAll((List<ProdPaymentStatement>) batchResult.get("validDataList"));
                            detailLineErrorList.addAll((List<DetailLineErrorImportCsvDto>) batchResult.get("detailLineErrorList"));
                        } catch (InterruptedException | ExecutionException e) {
                            // Handle exception
                        }
                    }

                    result.put("validDataList", validDataList);
                    result.put("detailLineErrorList", detailLineErrorList);
                    return result;
                });
    }

    private LinkedHashMap<String, Object> processBatchDetail(List<ProductionPaymentStatementDetailCsvDto> subList) {
        LinkedHashMap<String, Object> batchResult = new LinkedHashMap<>();
        List<ProdPaymentStatement> validDataList = new ArrayList<>();
        List<DetailLineErrorImportCsvDto> detailLineErrorList = new ArrayList<>();
        for (int i = 0; i < subList.size(); i++) {
            int currentLine = i + 2;
            ProductionPaymentStatementDetailCsvDto dto = subList.get(i);
            DetailLineErrorImportCsvDto errorLine = validateEachLineProductionPaymentStatementDetailCsv(currentLine, dto);

            if (Objects.isNull(errorLine)) {
                validDataList.add(toProdPaymentStatementDetail(dto));
            } else {
                detailLineErrorList.add(errorLine);
            }
        }

        batchResult.put("validDataList", validDataList);
        batchResult.put("detailLineErrorList", detailLineErrorList);

        return batchResult;
    }

    private DetailLineErrorImportCsvDto validateEachLineProductionPaymentStatementCsv(
            int currentLine,
            ProductionPaymentStatementCsvDto dto
    ) {
        DetailLineErrorImportCsvDto detail = new DetailLineErrorImportCsvDto();
        LinkedHashMap<String, String> errorMap = new LinkedHashMap<>();

        if (StringUtils.isBlank(dto.getProductionCode()) &&
                StringUtils.isBlank(dto.getPaymentDate()) &&
                StringUtils.isBlank(dto.getTotalPaymentAmount()) &&
                StringUtils.isBlank(dto.getTotalTaxDeductionAmount()) &&
                StringUtils.isBlank(dto.getTotalServiceFee()) &&
                StringUtils.isBlank(dto.getTransferFee()) &&
                StringUtils.isBlank(dto.getTransactionBank()) &&
                StringUtils.isBlank(dto.getTransactionBranch()) &&
                StringUtils.isBlank(dto.getDepositCategory()) &&
                StringUtils.isBlank(dto.getAccountNumber()) &&
                StringUtils.isBlank(dto.getAccountName())
        ) {
            errorMap.put("commonLineError", CsvErrorMessages.LINE_HAS_WRONG_REQUIRED_NUMBER.name());
        } else {
            if (validateProductionCode(dto.getProductionCode()) != null) {
                errorMap.put("productionCode", validateProductionCode(dto.getProductionCode()));
            }

            if (StringUtils.isNotBlank(dto.getTaxRegistrationNumber()) && validateTaxRegistrationNumber(dto.getTaxRegistrationNumber()) != null) {
                errorMap.put("taxRegistrationNumber", validateTaxRegistrationNumber(dto.getTaxRegistrationNumber()));
            }

            if (StringUtils.isNotBlank(dto.getTransactionDate()) && validateTextField(dto.getTransactionDate(), MAX_LENGTH_50) != null) {
                errorMap.put("transactionDate", validateTextField(dto.getTransactionDate(), MAX_LENGTH_50));
            }

            if (validatePaymentDate(dto.getPaymentDate()) != null) {
                errorMap.put("paymentDate", validatePaymentDate(dto.getPaymentDate()));
            }

            if (validateTextFieldHasNumericValue(dto.getTotalPaymentAmount(), MAX_LENGTH_10) != null) {
                errorMap.put("totalPaymentAmount", validateTextFieldHasNumericValue(dto.getTotalPaymentAmount(), MAX_LENGTH_10));
            }

            if (validateTextFieldHasNumericValue(dto.getTotalTaxDeductionAmount(), MAX_LENGTH_10) != null) {
                errorMap.put("totalTaxDeductionAmount", validateTextFieldHasNumericValue(dto.getTotalTaxDeductionAmount(), MAX_LENGTH_10));
            }

            if (validateTextFieldHasNumericValue(dto.getTotalServiceFee(), MAX_LENGTH_10) != null) {
                errorMap.put("sumCCServiceUsageFee", validateTextFieldHasNumericValue(dto.getTotalServiceFee(), MAX_LENGTH_10));
            }

            if (validateTextFieldHasNumericValue(dto.getTransferFee(), MAX_LENGTH_10) != null) {
                errorMap.put("transferFee", validateTextFieldHasNumericValue(dto.getTransferFee(), MAX_LENGTH_10));
            }

            if (StringUtils.isNotBlank(dto.getWithholdingTaxAmountPayment()) && validateTextFieldHasNumericValue(dto.getWithholdingTaxAmountPayment(), MAX_LENGTH_10) != null) {
                errorMap.put("withholdingTaxAmountPayment", validateTextFieldHasNumericValue(dto.getWithholdingTaxAmountPayment(), MAX_LENGTH_10));
            }

            if (StringUtils.isNotBlank(dto.getWithholdingTaxAmountSettlement()) && validateTextFieldHasNumericValue(dto.getWithholdingTaxAmountSettlement(), MAX_LENGTH_10) != null) {
                errorMap.put("withholdingTaxAmountSettlement", validateTextFieldHasNumericValue(dto.getWithholdingTaxAmountSettlement(), MAX_LENGTH_10));
            }

            if (validateTextField(dto.getTransactionBank(), MAX_LENGTH_30) != null) {
                errorMap.put("transactionBank", validateTextField(dto.getTransactionBank(), MAX_LENGTH_30));
            }

            if (validateTextField(dto.getTransactionBranch(), MAX_LENGTH_30) != null) {
                errorMap.put("transactionBranch", validateTextField(dto.getTransactionBranch(), MAX_LENGTH_30));
            }

            if (validateTextField(dto.getDepositCategory(), MAX_LENGTH_30) != null) {
                errorMap.put("depositCategory", validateTextField(dto.getDepositCategory(), MAX_LENGTH_30));
            }

            if (validateTextFieldHasNumericValue(dto.getAccountNumber(), MAX_LENGTH_7) != null) {
                errorMap.put("accountNumber", validateTextFieldHasNumericValue(dto.getAccountNumber(), MAX_LENGTH_7));
            }

            if (validateTextField(dto.getAccountName(), MAX_LENGTH_50) != null) {
                errorMap.put("accountName", validateTextField(dto.getAccountName(), MAX_LENGTH_50));
            }
        }

        if (errorMap.isEmpty()) {
            return null;
        } else {
            detail.setLineNumber(currentLine);
            detail.setErrorList(errorMap);
        }

        return detail;
    }

    private String validateProductionCode(String agencyCode) {

        if (StringUtils.isBlank(agencyCode)) {
            return CsvErrorMessages.FIELD_IS_BLANK.name();
        }

        if (agencyCode.trim().length() > 4) {
            return CsvErrorMessages.FIELD_HAS_WRONG_FORMAT.name();
        }

        if (!clientService.existsByAgencyCode(agencyCode)) {
            return CsvErrorMessages.PRODUCTION_CODE_IS_NOT_EXIST.name();
        }
        return null;
    }

    private String validateTaxRegistrationNumber(String taxRegistrationNumber) {
        char firstCharacter = taxRegistrationNumber.charAt(0);
        String numberWithoutFirstCharacter = taxRegistrationNumber.substring(1);

        boolean isNotMatchFirstCharacterRequired = firstCharacter != 'T';
        boolean isNotMatchLengthRequired = numberWithoutFirstCharacter.length() != 13;
        boolean isNotMatchInteger = !ValidationUtils.isIntegerNumber(numberWithoutFirstCharacter);

        if (isNotMatchFirstCharacterRequired || isNotMatchLengthRequired || isNotMatchInteger) {
            return CsvErrorMessages.FIELD_HAS_WRONG_FORMAT.name();
        }

        return null;
    }

    private String validateTextField(String text, int maxLength) {
        if (StringUtils.isBlank(text)) {
            return CsvErrorMessages.FIELD_IS_BLANK.name();
        }

        if (text.length() > maxLength) {
            return CsvErrorMessages.FIELD_HAS_WRONG_REQUIRED_LENGTH.name();
        }

        return null;
    }

    private String validatePaymentDate(String paymentDate) {

        if (StringUtils.isBlank(paymentDate)) {
            return CsvErrorMessages.FIELD_IS_BLANK.name();
        }

        // parse to check pattern
        if (ValidationUtils.validateDateWithPatterns(paymentDate)) {
            return CsvErrorMessages.FIELD_HAS_WRONG_FORMAT.name();
        }

        return null;
    }

    private String validateTextFieldHasNumericValue(String amount, int maxLength) {
        if (StringUtils.isBlank(amount)) {
            return CsvErrorMessages.FIELD_IS_BLANK.name();
        }

        if (!ValidationUtils.isIntegerNumber(amount)) {
            return CsvErrorMessages.FIELD_IS_NOT_INTEGER.name();
        }

        if (amount.length() > maxLength) {
            return CsvErrorMessages.FIELD_HAS_WRONG_REQUIRED_LENGTH.name();
        }

        return null;
    }

    private ProdPaymentStatementMonth toProdPaymentStatement(ProductionPaymentStatementCsvDto dto) {
        ProdPaymentStatementMonth newEntity = new ProdPaymentStatementMonth();
        LocalDate localDate = null;
        for (String format : dateFormats) {
            try {
                localDate = LocalDate.parse(dto.getPaymentDate(), DateTimeFormatter.ofPattern(format));
                break;
            } catch (DateTimeParseException e) {

            }
        }
        Long id =
                productionPaymentStatementRepository.getIdByProductionCodeAndPaymentDateUpdate(
                        dto.getProductionCode()
                        , dto.getPaymentDate());

        if (Objects.nonNull(id)) {
            newEntity.setId(id);
        }
        newEntity.setProductionCode(dto.getProductionCode());
        newEntity.setPaymentDate(localDate);
        newEntity.setTaxRegistrationNumber(
                dto.getTaxRegistrationNumber() != null && dto.getTaxRegistrationNumber().length() > 0 ?
                        Long.parseLong(dto.getTaxRegistrationNumber().substring(1))
                        : null
                );
        newEntity.setTransactionDate(dto.getTransactionDate());
        newEntity.setSumPaymentAmount(Long.parseLong(dto.getTotalPaymentAmount()));
        newEntity.setSumWithholdingTaxAmount(Long.parseLong(dto.getTotalTaxDeductionAmount()));
        newEntity.setSumCCServiceUsageFee(Long.parseLong(dto.getTotalServiceFee()));
        newEntity.setTransferFee(Long.parseLong(dto.getTransferFee()));
        newEntity.setPaymentConsumptionTax(
                dto.getWithholdingTaxAmountPayment() != null && dto.getWithholdingTaxAmountPayment().length() > 0 ?
                        Long.parseLong(dto.getWithholdingTaxAmountPayment())
                        : null);
        newEntity.setOffsetConsumptionTax(
                dto.getWithholdingTaxAmountSettlement() != null && dto.getWithholdingTaxAmountSettlement().length() > 0 ?
                        Long.parseLong(dto.getWithholdingTaxAmountSettlement())
                        : null);
        newEntity.setBankName(dto.getTransactionBank());
        newEntity.setDepositItem(dto.getDepositCategory());
        newEntity.setAccountNumber(Long.parseLong(dto.getAccountNumber()));
        newEntity.setBranchName(dto.getTransactionBranch());
        newEntity.setAccountName(dto.getAccountName());
        newEntity.setUpdateAt(LocalDateTime.now());

        return newEntity;
    }

    private ProdPaymentStatement toProdPaymentStatementDetail(ProductionPaymentStatementDetailCsvDto dto) {
        ProdPaymentStatement newEntity = new ProdPaymentStatement();

        LocalDate localDate = null;
        for (String format : dateFormats) {
            try {
                localDate = LocalDate.parse(dto.getPaymentDate(), DateTimeFormatter.ofPattern(format));
            } catch (DateTimeParseException e) {

            }
        }

//        LocalDate localDate = LocalDate.parse(dto.getPaymentDate(), formatter);
        ProdPaymentStatement oldData =
                productionPaymentStatementDetailRepository.findByProductionCodeAndPaymentDateAndPaymentIdAndProfileCode(
                        dto.getProductionCode()
                        , dto.getPaymentDate()
                        , Long.parseLong(dto.getPaymentId())
                        , dto.getProfileCode());

        if (Objects.nonNull(oldData)) {
            newEntity.setId(oldData.getId());
        }
        newEntity.setProductionCode(dto.getProductionCode());
        newEntity.setPaymentDate(localDate);
        newEntity.setProfileCode(dto.getProfileCode());
        newEntity.setPaymentId(Long.parseLong(dto.getPaymentId()));
        newEntity.setPaymentAmount(Long.parseLong(dto.getPaymentAmount()));
        newEntity.setWithholdingTaxAmount(Long.parseLong(dto.getAmountWithheldAtSource()));
        newEntity.setCcServiceUsageFee(Long.parseLong(dto.getServiceFee()));
        newEntity.setUpdateAt(LocalDateTime.now());

        return newEntity;
    }

    private DetailLineErrorImportCsvDto validateEachLineProductionPaymentStatementDetailCsv(
            int currentLine,
            ProductionPaymentStatementDetailCsvDto dto
    ) {
        DetailLineErrorImportCsvDto detail = new DetailLineErrorImportCsvDto();
        LinkedHashMap<String, String> errorMap = new LinkedHashMap<>();

        if (StringUtils.isBlank(dto.getProductionCode()) &&
                StringUtils.isBlank(dto.getProfileCode()) &&
                StringUtils.isBlank(dto.getPaymentAmount()) &&
                StringUtils.isBlank(dto.getPaymentDate()) &&
                StringUtils.isBlank(dto.getPaymentId()) &&
                StringUtils.isBlank(dto.getPaymentAmount()) &&
                StringUtils.isBlank(dto.getAmountWithheldAtSource()) &&
                StringUtils.isBlank(dto.getServiceFee())
        ) {
            errorMap.put("commonLineError", CsvErrorMessages.LINE_HAS_WRONG_REQUIRED_NUMBER.name());
        } else {
            if (validateProductionCode(dto.getProductionCode()) != null) {
                errorMap.put("productionCode", validateProductionCode(dto.getProductionCode()));
            }

            if (validateProfileCode(dto.getProfileCode()) != null) {
                errorMap.put("profileCode", validateProfileCode(dto.getProfileCode()));
            }

            if (validatePaymentDate(dto.getPaymentDate()) != null) {
                errorMap.put("paymentDate", validatePaymentDate(dto.getPaymentDate()));
            }

            if (validateTextFieldHasNumericValue(dto.getPaymentId(), MAX_LENGTH_10) != null) {
                errorMap.put("paymentId", validateTextFieldHasNumericValue(dto.getPaymentId(), MAX_LENGTH_10));
            }

            if (validateTextFieldHasNumericValue(dto.getPaymentAmount(), MAX_LENGTH_10) != null) {
                errorMap.put("paymentAmount", validateTextFieldHasNumericValue(dto.getPaymentAmount(), MAX_LENGTH_10));
            }

            if (validateTextFieldHasNumericValue(dto.getAmountWithheldAtSource(), MAX_LENGTH_10) != null) {
                errorMap.put("amountWithheldAtSource", validateTextFieldHasNumericValue(dto.getAmountWithheldAtSource(), MAX_LENGTH_10));
            }

            if (validateTextFieldHasNumericValue(dto.getServiceFee(), MAX_LENGTH_10) != null) {
                errorMap.put("serviceFee", validateTextFieldHasNumericValue(dto.getServiceFee(), MAX_LENGTH_10));
            }
        }


        if (errorMap.isEmpty()) {
            return null;
        } else {
            detail.setLineNumber(currentLine);
            detail.setErrorList(errorMap);
        }

        return detail;
    }

    private String validateProfileCode(String profileCode) {
        if (StringUtils.isBlank(profileCode)) {
            return CsvErrorMessages.FIELD_IS_BLANK.name();
        }

        if (!modelRepository.existsByProfileCode(profileCode)) {
            return CsvErrorMessages.PROFILE_CODE_IS_NOT_EXIST.name();
        }

        return null;
    }
}
