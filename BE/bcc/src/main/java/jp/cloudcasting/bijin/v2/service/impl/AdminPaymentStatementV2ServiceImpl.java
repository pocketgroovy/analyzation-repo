package jp.cloudcasting.bijin.v2.service.impl;

import jp.cloudcasting.bijin.common.entity.CastPaymentStatement;
import jp.cloudcasting.bijin.common.entity.CastPaymentStatementMonth;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.repository.CastPaymentStatementMonthRepository;
import jp.cloudcasting.bijin.common.repository.CastPaymentStatementRepository;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.v2.error.ErrorCode;
import jp.cloudcasting.bijin.v2.model.dto.DetailLineErrorImportCsvDto;
import jp.cloudcasting.bijin.v2.model.dto.PaymentStatementMonthV2CsvDto;
import jp.cloudcasting.bijin.v2.model.dto.PaymentStatementV2CsvDto;
import jp.cloudcasting.bijin.v2.model.dto.ResultImportCsvDto;
import jp.cloudcasting.bijin.v2.model.enums.CsvErrorMessages;
import jp.cloudcasting.bijin.v2.service.AdminPaymentStatementV2Service;
import jp.cloudcasting.bijin.v2.util.CsvUtil;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import jp.cloudcasting.bijin.v2.util.MapperUtils;
import jp.cloudcasting.bijin.v2.util.ValidationUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.Charset;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminPaymentStatementV2ServiceImpl implements AdminPaymentStatementV2Service {

    private final ModelRepository modelRepository;
    private final CastPaymentStatementMonthRepository castPaymentStatementMonthRepository;
    private final CastPaymentStatementRepository castPaymentStatementRepository;

    private static final long CSV_FILE_CAPACITY = 2621440; // 2.5MB
    private static final String LOCAL_DATE_PATTERN = "yyyy/M/dd";
    private static final String CSV_EXTENSION = "csv";
    private static final int MAX_LENGTH_7 = 7;
    private static final int MAX_LENGTH_10 = 10;
    private static final int MAX_LENGTH_30 = 30;
    private static final int MAX_LENGTH_50 = 50;
    private static final int CHUNK_SIZE = 5000;
    private static final byte VERSION_2 = 2;

    @Override
    @Transactional(readOnly = false)
    public ResultImportCsvDto importPaymentStatementMonthData(MultipartFile csv) {
        ResultImportCsvDto result = new ResultImportCsvDto();
        validateImportCsv(
                csv,
                PaymentStatementMonthV2CsvDto.PAYMENT_MONTH_V2_CSV_REQUIRED_HEADERS
        );
        List<PaymentStatementMonthV2CsvDto> dataList = CsvUtil.readCsv(csv, PaymentStatementMonthV2CsvDto.class);
        Map<String, Object> dataListHandled = handlePaymentStatementMonthImported(dataList);
        List<CastPaymentStatementMonth> validDataList = MapperUtils.getObjectListFromMap(dataListHandled, "validDataList", CastPaymentStatementMonth.class);
        List<DetailLineErrorImportCsvDto> detailLineErrorList = MapperUtils.getObjectListFromMap(dataListHandled, "detailLineErrorList", DetailLineErrorImportCsvDto.class);

        result.setTotalSuccessfulLine(validDataList.size());
        result.setTotalFailedLine(detailLineErrorList.size());
        result.setTotalLineImported(dataList.size());
        result.setDetailLineErrorList(detailLineErrorList);

        castPaymentStatementMonthRepository.saveAll(validDataList);

        return result;
    }

    @Override
    @Transactional(readOnly = false)
    public ResultImportCsvDto importPaymentStatementByPaymentId(MultipartFile csv) {
        ResultImportCsvDto result = new ResultImportCsvDto();
        validateImportCsv(
                csv,
                PaymentStatementV2CsvDto.PAYMENT_V2_CSV_REQUIRED_HEADERS
        );
        List<PaymentStatementV2CsvDto> dataList = CsvUtil.readCsv(csv, PaymentStatementV2CsvDto.class);
        Map<String, Object> dataListHandled = handlePaymentStatementImported(dataList);
        List<CastPaymentStatement> validDataList = MapperUtils.getObjectListFromMap(dataListHandled, "validDataList", CastPaymentStatement.class);
        List<DetailLineErrorImportCsvDto> detailLineErrorList = MapperUtils.getObjectListFromMap(dataListHandled, "detailLineErrorList", DetailLineErrorImportCsvDto.class);

        result.setTotalSuccessfulLine(validDataList.size());
        result.setTotalFailedLine(detailLineErrorList.size());
        result.setTotalLineImported(dataList.size());
        result.setDetailLineErrorList(detailLineErrorList);

        castPaymentStatementRepository.saveAll(validDataList);

        return result;
    }

    private Map<String, Object> handlePaymentStatementMonthImported(List<PaymentStatementMonthV2CsvDto> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            throw ErrorCode.CSV_HAS_NO_DATA.asException();
        }
        Map<Integer, Object> convertDataListWithCurrentLine = new HashMap<>();

        for (int i = 0; i < dataList.size(); i++) {
            convertDataListWithCurrentLine.put(i + 2, dataList.get(i));
        }

        return processPaymentMonthCsvDataAsync(convertDataListWithCurrentLine);
    }

    private Map<String, Object> processPaymentMonthCsvDataAsync(Map<Integer, Object> csvData) {
        Map<String, Object> result = new HashMap<>();
        List<DetailLineErrorImportCsvDto> detailLineErrorList = Collections.synchronizedList(new ArrayList<>());
        Map<Integer, CastPaymentStatementMonth> mapValidDataWithCurrentLine = new ConcurrentHashMap<>();

        List<DetailLineErrorImportCsvDto> finalDetailLineErrorList = detailLineErrorList;
        csvData.entrySet()
                .parallelStream()
                .forEach(entry -> {
                    Integer lineNumber = entry.getKey();
                    Object rowData = entry.getValue();
                    DetailLineErrorImportCsvDto errorLine = validateEachLinePaymentStatementMonthCsv(lineNumber, (PaymentStatementMonthV2CsvDto) rowData);
                    if (errorLine == null) {
                        mapValidDataWithCurrentLine.put(lineNumber, toCastPaymentStatementMonth((PaymentStatementMonthV2CsvDto) rowData));
                    } else {
                        finalDetailLineErrorList.add(errorLine);
                    }
                });
        List<CastPaymentStatementMonth> sortedList = mapValidDataWithCurrentLine.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());
        Map<Pair<String, LocalDate>, CastPaymentStatementMonth> pairMap = new HashMap<>();
        for (CastPaymentStatementMonth e : sortedList) {
            pairMap.put(Pair.of(e.getProfileCode(), DateTimeUtils.toLocalDate(e.getPaymentDate())), e);
        }
        List<CastPaymentStatementMonth> validDataList = new ArrayList<>(pairMap.values());
        detailLineErrorList = finalDetailLineErrorList
                .stream()
                .sorted(Comparator.comparing(DetailLineErrorImportCsvDto::getLineNumber))
                .collect(Collectors.toList());
        result.put("validDataList", validDataList);
        result.put("detailLineErrorList", detailLineErrorList);

        return result;
    }

    private Map<String, Object> handlePaymentStatementImported(List<PaymentStatementV2CsvDto> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            throw ErrorCode.CSV_HAS_NO_DATA.asException();
        }
        Map<Integer, Object> convertDataListWithCurrentLine = new HashMap<>();

        for (int i = 0; i < dataList.size(); i++) {
            convertDataListWithCurrentLine.put(i + 2, dataList.get(i));
        }

        return processPaymentIdCsvDataAsync(convertDataListWithCurrentLine);
    }

    private Map<String, Object> processPaymentIdCsvDataAsync(Map<Integer, Object> csvData) {
        Map<String, Object> result = new HashMap<>();
        List<DetailLineErrorImportCsvDto> detailLineErrorList = Collections.synchronizedList(new ArrayList<>());
        Map<Integer, CastPaymentStatement> mapValidDataWithCurrentLine = new ConcurrentHashMap<>();

        List<DetailLineErrorImportCsvDto> finalDetailLineErrorList = detailLineErrorList;
        csvData.entrySet()
                .parallelStream()
                .forEach(entry -> {
                    Integer lineNumber = entry.getKey();
                    Object rowData = entry.getValue();
                    DetailLineErrorImportCsvDto errorLine = validateEachLinePaymentStatementCsv(lineNumber, (PaymentStatementV2CsvDto) rowData);
                    if (errorLine == null) {
                        mapValidDataWithCurrentLine.put(lineNumber, toCastPaymentStatement((PaymentStatementV2CsvDto) rowData));
                    } else {
                        finalDetailLineErrorList.add(errorLine);
                    }
                });
        List<CastPaymentStatement> sortedList = mapValidDataWithCurrentLine.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());
        Map<Triple<String, LocalDate, Long>, CastPaymentStatement> tripleMap = new HashMap<>();
        for (CastPaymentStatement e : sortedList) {
            tripleMap.put(Triple.of(e.getProfileCode(), DateTimeUtils.toLocalDate(e.getPaymentDate()), e.getSettlementId()), e);
        }
        List<CastPaymentStatement> validDataList = new ArrayList<>(tripleMap.values());
        detailLineErrorList = finalDetailLineErrorList
                .stream()
                .sorted(Comparator.comparing(DetailLineErrorImportCsvDto::getLineNumber))
                .collect(Collectors.toList());
        result.put("validDataList", validDataList);
        result.put("detailLineErrorList", detailLineErrorList);

        return result;
    }

    private List<Map<Integer, Object>> splitData(Map<Integer, Object> map) {
        List<Map<Integer, Object>> result = new ArrayList<>();
        Map<Integer, Object> currentChunk = new HashMap<>();

        for (Map.Entry<Integer, Object> entry : map.entrySet()) {
            currentChunk.put(entry.getKey(), entry.getValue());
            if (currentChunk.size() == CHUNK_SIZE) {
                result.add(currentChunk);
                currentChunk = new HashMap<>();
            }
        }

        if (!currentChunk.isEmpty()) {
            result.add(currentChunk);
        }

        return result;
    }

    private DetailLineErrorImportCsvDto validateEachLinePaymentStatementMonthCsv(
            int currentLine,
            PaymentStatementMonthV2CsvDto dto
    ) {
        DetailLineErrorImportCsvDto detail = new DetailLineErrorImportCsvDto();
        LinkedHashMap<String, String> errorMap = new LinkedHashMap<>();

        if (validateProfileCode(dto.getProfileCode()) != null) {
            errorMap.put("profileCode", validateProfileCode(dto.getProfileCode()));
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

        if (validateTextFieldHasNumericValue(dto.getSumPaymentAmount(), MAX_LENGTH_10) != null) {
            errorMap.put("sumPaymentAmount", validateTextFieldHasNumericValue(dto.getSumPaymentAmount(), MAX_LENGTH_10));
        }

        if (validateTextFieldHasNumericValue(dto.getSumWithholdingTaxAmount(), MAX_LENGTH_10) != null) {
            errorMap.put("sumWithholdingTaxAmount", validateTextFieldHasNumericValue(dto.getSumWithholdingTaxAmount(), MAX_LENGTH_10));
        }

        if (validateTextFieldHasNumericValue(dto.getSumCCServiceUsageFee(), MAX_LENGTH_10) != null) {
            errorMap.put("sumCCServiceUsageFee", validateTextFieldHasNumericValue(dto.getSumCCServiceUsageFee(), MAX_LENGTH_10));
        }

        if (validateTextFieldHasNumericValue(dto.getTransferFee(), MAX_LENGTH_10) != null) {
            errorMap.put("transferFee", validateTextFieldHasNumericValue(dto.getTransferFee(), MAX_LENGTH_10));
        }

        if (StringUtils.isNotBlank(dto.getPaymentConsumptionTax()) && validateTextFieldHasNumericValue(dto.getPaymentConsumptionTax(), MAX_LENGTH_10) != null) {
            errorMap.put("paymentConsumptionTax", validateTextFieldHasNumericValue(dto.getPaymentConsumptionTax(), MAX_LENGTH_10));
        }

        if (StringUtils.isNotBlank(dto.getOffsetConsumptionTax()) && validateTextFieldHasNumericValue(dto.getOffsetConsumptionTax(), MAX_LENGTH_10) != null) {
            errorMap.put("offsetConsumptionTax", validateTextFieldHasNumericValue(dto.getOffsetConsumptionTax(), MAX_LENGTH_10));
        }

        if (validateTextField(dto.getBankName(), MAX_LENGTH_30) != null) {
            errorMap.put("bankName", validateTextField(dto.getBankName(), MAX_LENGTH_30));
        }

        if (validateTextField(dto.getBranchName(), MAX_LENGTH_30) != null) {
            errorMap.put("branchName", validateTextField(dto.getBranchName(), MAX_LENGTH_30));
        }

        if (validateTextField(dto.getDepositItem(), MAX_LENGTH_30) != null) {
            errorMap.put("depositItem", validateTextField(dto.getDepositItem(), MAX_LENGTH_30));
        }

        if (validateTextFieldHasNumericValue(dto.getAccountNumber(), MAX_LENGTH_7) != null) {
            errorMap.put("accountNumber", validateTextFieldHasNumericValue(dto.getAccountNumber(), MAX_LENGTH_7));
        }

        if (validateTextField(dto.getAccountHolderNameKana(), MAX_LENGTH_50) != null) {
            errorMap.put("accountHolderNameKana", validateTextField(dto.getAccountHolderNameKana(), MAX_LENGTH_50));
        }

        if (errorMap.isEmpty()) {
            return null;
        } else {
            detail.setLineNumber(currentLine);
            detail.setErrorList(errorMap);
        }

        return detail;
    }

    private DetailLineErrorImportCsvDto validateEachLinePaymentStatementCsv(
            int currentLine,
            PaymentStatementV2CsvDto dto
    ) {
        DetailLineErrorImportCsvDto detail = new DetailLineErrorImportCsvDto();
        LinkedHashMap<String, String> errorMap = new LinkedHashMap<>();

        if (validateProfileCode(dto.getProfileCode()) != null) {
            errorMap.put("profileCode", validateProfileCode(dto.getProfileCode()));
        }

        if (validatePaymentDate(dto.getPaymentDate()) != null) {
            errorMap.put("paymentDate", validatePaymentDate(dto.getPaymentDate()));
        }

        if (validateTextFieldHasNumericValue(dto.getSettlementId(), MAX_LENGTH_10) != null) {
            errorMap.put("settlementId", validateTextFieldHasNumericValue(dto.getSettlementId(), MAX_LENGTH_10));
        }

        if (validateTextFieldHasNumericValue(dto.getPaymentAmount(), MAX_LENGTH_10) != null) {
            errorMap.put("paymentAmount", validateTextFieldHasNumericValue(dto.getPaymentAmount(), MAX_LENGTH_10));
        }

        if (validateTextFieldHasNumericValue(dto.getWithholdingTaxAmount(), MAX_LENGTH_10) != null) {
            errorMap.put("withholdingTaxAmount", validateTextFieldHasNumericValue(dto.getWithholdingTaxAmount(), MAX_LENGTH_10));
        }

        if (validateTextFieldHasNumericValue(dto.getCcServiceUsageFee(), MAX_LENGTH_10) != null) {
            errorMap.put("ccServiceUsageFee", validateTextFieldHasNumericValue(dto.getCcServiceUsageFee(), MAX_LENGTH_10));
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

        Long modelId = modelRepository.findUserIdByProfileCode(profileCode);

        if (modelId == null) {
            return CsvErrorMessages.PROFILE_CODE_IS_NOT_EXIST.name();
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

    private String validatePaymentDate(String paymentDate) {
        boolean isParseFailed;
        if (StringUtils.isBlank(paymentDate)) {
            return CsvErrorMessages.FIELD_IS_BLANK.name();
        }

        // parse to check pattern
        isParseFailed = ValidationUtils.validateDateWithPatterns(paymentDate);
        if (isParseFailed) {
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

    private String validateTextField(String text, int maxLength) {
        if (StringUtils.isBlank(text)) {
            return CsvErrorMessages.FIELD_IS_BLANK.name();
        }

        if (text.length() > maxLength) {
            return CsvErrorMessages.FIELD_HAS_WRONG_REQUIRED_LENGTH.name();
        }

        return null;
    }

    private void validateImportCsv(MultipartFile csv,
                                   String[] requiredHeader) {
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

        if (csv.getSize() > CSV_FILE_CAPACITY) {
            throw ErrorCode.CSV_HAS_WRONG_CAPACITY.asException();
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
        for (String requiredField : requiredHeader) {
            boolean fieldExists = false;
            for (String headerField : headerFields) {
                if (headerField.equals(requiredField)) {
                    fieldExists = true;
                    break;
                }
            }
            if (!fieldExists) {
                throw ErrorCode.CSV_COLUMN_HEADER_HAS_WRONG_NAME_FORMAT.asException();
            }
        }
    }

    private CastPaymentStatementMonth toCastPaymentStatementMonth(PaymentStatementMonthV2CsvDto dto) {
        Date paymentDate;
        try {
            paymentDate = DateUtils.parseDate(dto.getPaymentDate(), LOCAL_DATE_PATTERN);
        } catch (ParseException e) {
            throw new BCCException(e);
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(paymentDate);
        CastPaymentStatementMonth oldEntity = castPaymentStatementMonthRepository.findPaymentMonthDetailByProfileCodeAndPaymentMonthAndVersion(dto.getProfileCode(), paymentDate, VERSION_2);

        CastPaymentStatementMonth newEntity;
        if (oldEntity != null) {
            newEntity = oldEntity;
        } else {
            newEntity = new CastPaymentStatementMonth();
            newEntity.setId(null);
        }

        newEntity.setProfileCode(dto.getProfileCode());
        newEntity.setPaymentDate(paymentDate);
        newEntity.setSumPaymentAmount(jp.cloudcasting.bijin.v2.util.StringUtils.convertToLong(dto.getSumPaymentAmount()));
        newEntity.setSumWithholdingTaxAmount(jp.cloudcasting.bijin.v2.util.StringUtils.convertToLong(dto.getSumWithholdingTaxAmount()));
        newEntity.setSumCCServiceUsageFee(jp.cloudcasting.bijin.v2.util.StringUtils.convertToLong(dto.getSumCCServiceUsageFee()));
        newEntity.setTransferFee(jp.cloudcasting.bijin.v2.util.StringUtils.convertToLong(dto.getTransferFee()));
        newEntity.setBankName(dto.getBankName());
        newEntity.setBranchName(dto.getBranchName());
        newEntity.setDepositItem(dto.getDepositItem());
        newEntity.setAccountNumber(dto.getAccountNumber());
        newEntity.setAccountHolderNameKana(dto.getAccountHolderNameKana());
        newEntity.setRegisterDatetime(new Date());
        newEntity.setTaxRegistrationNumber(StringUtils.isBlank(dto.getTaxRegistrationNumber()) ? null : dto.getTaxRegistrationNumber().substring(1));
        newEntity.setTransactionDate(dto.getTransactionDate());
        newEntity.setPaymentConsumptionTax(jp.cloudcasting.bijin.v2.util.StringUtils.convertToLong(dto.getPaymentConsumptionTax()));
        newEntity.setOffsetConsumptionTax(jp.cloudcasting.bijin.v2.util.StringUtils.convertToLong(dto.getOffsetConsumptionTax()));
        newEntity.setVersion((byte) 2);

        return newEntity;
    }

    private CastPaymentStatement toCastPaymentStatement(PaymentStatementV2CsvDto dto) {
        Date paymentDate;
        try {
            paymentDate = DateUtils.parseDate(dto.getPaymentDate(), LOCAL_DATE_PATTERN);
        } catch (ParseException e) {
            throw new BCCException(e);
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(paymentDate);
        CastPaymentStatement oldEntity =
                castPaymentStatementRepository.findPaymentDetailByProfileCodeAndPaymentDateAndVersion(
                        dto.getProfileCode(), paymentDate, jp.cloudcasting.bijin.v2.util.StringUtils.convertToLong(dto.getSettlementId()), VERSION_2
                );
        CastPaymentStatement newEntity;
        if (oldEntity != null) {
            newEntity = oldEntity;
        } else {
            newEntity = new CastPaymentStatement();
            newEntity.setId(null);
        }

        newEntity.setProfileCode(dto.getProfileCode());
        newEntity.setPaymentDate(paymentDate);
        newEntity.setSettlementId(jp.cloudcasting.bijin.v2.util.StringUtils.convertToLong(dto.getSettlementId()));
        newEntity.setPaymentAmount(jp.cloudcasting.bijin.v2.util.StringUtils.convertToLong(dto.getPaymentAmount()));
        newEntity.setWithholdingTaxAmount(jp.cloudcasting.bijin.v2.util.StringUtils.convertToLong(dto.getWithholdingTaxAmount()));
        newEntity.setCcServiceUsageFee(jp.cloudcasting.bijin.v2.util.StringUtils.convertToLong(dto.getCcServiceUsageFee()));
        newEntity.setRegisterDatetime(new Date());
        newEntity.setVersion((byte) 2);

        return newEntity;
    }
}
