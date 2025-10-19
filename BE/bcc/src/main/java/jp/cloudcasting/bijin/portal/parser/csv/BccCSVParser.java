package jp.cloudcasting.bijin.portal.parser.csv;

import com.google.common.base.Charsets;
import lombok.Data;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.input.BOMInputStream;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.metamodel.SingularAttribute;
import java.io.*;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.*;

@Data
@SuppressWarnings("unchecked")
public class BccCSVParser {

    private static final String REQUIRED_ERROR = "列が不足しています";
    private static final String EXTRA_COLUMN_ERROR = "列必要ありません";
    private static final String COLUMN_ORDER_ERROR = "列の順序";
    private Charset charset = Charsets.UTF_8;
    private String csvMimeType = "text/csv";
    private boolean includeHeader = true;
    private String dateFormat = "yyyy/MM/dd";
    private List<BccCVSParserColumn> columns;
    private List<BccCSVParserError> errors;
    private Map<SingularAttribute, String> columnHeaderMap;
    private Map<String, String> customColumnHeaderMap;

    public BccCSVParser() {
        this.columns = new ArrayList<>();
        errors = new ArrayList<>();
    }

    public void addError(long row, SingularAttribute attribute, String error) {
        errors.add(new BccCSVParserError(row, getColumnLabel(attribute), error));
    }

    public void addError(long row, String label, String error) {
        errors.add(new BccCSVParserError(row, label, error));
    }

    public String getColumnLabel(SingularAttribute attribute) {
        return columnHeaderMap.get(attribute);
    }

    public void addColumn(SingularAttribute attribute) {
        columns.add(new BccCVSParserColumn(attribute));
    }

    public void addColumn(String columnName) {
        columns.add(new BccCVSParserColumn(columnName));
    }

    public byte[] writeToBytes(List<?> data) {
        CSVFormat csvFileFormat = CSVFormat.RFC4180;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        OutputStreamWriter outputStreamWriter = new OutputStreamWriter(byteArrayOutputStream, charset);

        try {
            outputStreamWriter.write('\ufeff');
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (CSVPrinter csvPrinter = new CSVPrinter(outputStreamWriter, csvFileFormat)) {
            if (includeHeader) csvPrinter.printRecord(getHeader());

            for (Object aData : data) {
                List<Object> record = new ArrayList<>();
                for (BccCVSParserColumn fileHeaderItem : columns) {
                    if (fileHeaderItem.getAttribute() == null) {
                        record.add(getFieldValue(aData, fileHeaderItem.getColumnName()));
                    } else {
                        record.add(getFieldValue(aData, fileHeaderItem.getAttribute()));
                    }
                }
                csvPrinter.printRecord(record);
            }

            outputStreamWriter.flush();
            outputStreamWriter.close();
            csvPrinter.close();

            return byteArrayOutputStream.toByteArray();

        } catch (IOException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public List<BccCSVRecord> readFile(MultipartFile file, boolean removeHeader) {
        CSVFormat csvFileFormat = CSVFormat.RFC4180.withIgnoreEmptyLines(true).withNullString("").withHeader(columnsToArray());

        try (BOMInputStream bomInputStream = new BOMInputStream(file.getInputStream());

             InputStreamReader reader = new InputStreamReader(new BufferedInputStream(bomInputStream), charset);
             CSVParser csvFileParser = new CSVParser(reader, csvFileFormat)) {
            new CSVParser(reader, csvFileFormat);
            List<BccCSVRecord> formattedRecords = new ArrayList<>();
            List<CSVRecord> records = csvFileParser.getRecords();
            boolean valid = validateHeader(records.get(0));
            if (valid) {
                Iterator<CSVRecord> i = records.iterator();
                while (i.hasNext()) {
                    CSVRecord record = i.next();
                    boolean isEmptyRecord = isEmptyRecord(record); // currently withIgnoreEmptyLines is doing nothing, BUG in apache csv
                    if (isEmptyRecord) {
                        i.remove();
                    }
                }
                records.forEach(record -> formattedRecords.add(new BccCSVRecord(record, dateFormat)));
                if (removeHeader) formattedRecords.remove(0);
            }
            return formattedRecords;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    protected boolean isEmptyRecord(CSVRecord record) {
        Iterator<String> i = record.iterator();
        while (i.hasNext()) {
            String value = i.next();
            if (StringUtils.isNotEmpty(value)) {
                return false;
            }
        }
        return true;
    }


    protected boolean validateHeader(CSVRecord record) {
        boolean valid = true;

        List<String> actualCsvHeaderValues = new ArrayList<>();
        record.forEach(s -> actualCsvHeaderValues.add(s));

        // Check for missing columns
        if (record.size() < columns.size()) {
            for (BccCVSParserColumn column : columns) {
                try {
                    checkForMissingColumn(actualCsvHeaderValues, column);
                } catch (BccCSVParserException e) {
                    String label = columnHeaderMap.get(column.getAttribute());
                    addError(0, label, e.getError());
                    valid = false;
                }
            }
        }

        // Check for redundant/extra columns
        if (valid && record.size() > columns.size()) {
            List<String> requiredColumns = new ArrayList<>();
            columns.forEach(c -> requiredColumns.add(columnHeaderMap.get(c.getAttribute())));
            for (String actualCsvHeaderValue : actualCsvHeaderValues) {
                try {
                    checkForExtraOrRedundantColumn(requiredColumns, actualCsvHeaderValue);
                } catch (BccCSVParserException e) {
                    addError(0, actualCsvHeaderValue, e.getError());
                    valid = false;
                }
            }
        }

        // Check order of the columns
        if (valid) {

            for (int i = 0; i < columns.size(); i++) {
                if (!columnHeaderMap.get(columns.get(i).getAttribute()).equals(actualCsvHeaderValues.get(i))) {
                    addError(0, COLUMN_ORDER_ERROR, getColumnLabels());
                    return false;
                }
            }
        }
        return valid;
    }

    protected String getColumnLabels() {
        List<String> labels = new ArrayList<>();
        columns.forEach(column -> labels.add(columnHeaderMap.get(column.getAttribute())));
        return StringUtils.join(labels, " - ");
    }

    protected void checkForMissingColumn(List<String> actualCsvHeaderValues, BccCVSParserColumn column) {
        if (!actualCsvHeaderValues.contains(columnHeaderMap.get(column.getAttribute()))) {
            throw new BccCSVParserException(REQUIRED_ERROR);
        }
    }

    protected void checkForExtraOrRedundantColumn(List<String> requiredColumns, String actualCsvHeaderValue) {
        if (!requiredColumns.contains(actualCsvHeaderValue)) {
            throw new BccCSVParserException(EXTRA_COLUMN_ERROR);
        }
    }

    public <T> T parseFieldValue(BccCSVRecord record, SingularAttribute attribute) {
        try {
            return (T) record.parse(attribute, null);
        } catch (BccCSVParserException exception) {
            addError(record.getRowNumber(), attribute, exception.getError());
        }
        return null;
    }

    public <T> T parseFieldValue(BccCSVRecord record, SingularAttribute attribute, boolean required) {
        try {
            return (T) record.parse(attribute, required);
        } catch (BccCSVParserException exception) {
            addError(record.getRowNumber(), attribute, exception.getError());
        }
        return null;
    }

    public <T> T parseFieldValue(BccCSVRecord record, SingularAttribute attribute, Map<Integer, String> map) {
        try {
            return (T) record.parseMapValue(attribute, map);
        } catch (BccCSVParserException exception) {
            addError(record.getRowNumber(), attribute, exception.getError());
        }
        return null;
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    protected String getFieldValue(Object src, SingularAttribute attribute) throws IllegalAccessException {

        Class clazz = attribute.getJavaType();
        Object fieldValue = FieldUtils.readField(src, attribute.getName(), true);
        String value;

        if (fieldValue == null) return StringUtils.EMPTY;

        if (clazz.getName().equals(Date.class.getName())) {
            value = new SimpleDateFormat(dateFormat).format(fieldValue);
        } else {
            value = StringEscapeUtils.escapeCsv(String.valueOf(fieldValue));
        }
        return value;
    }

    protected String getFieldValue(Object src,String fieldName) throws IllegalAccessException
    {
        Object fieldValue = FieldUtils.readField(src, fieldName, true);
        return StringEscapeUtils.escapeCsv(String.valueOf(fieldValue));
    }

    protected Object[] getHeader() {
        Object[] header = new Object[columns.size()];
        for (int i = 0; i < columns.size(); i++) {
            BccCVSParserColumn column = columns.get(i);
            String label = column.hasAttribute() ? columnHeaderMap.get(column.getAttribute()) : customColumnHeaderMap.get(column.getColumnName());
            header[i] = label;
        }
        return header;
    }

    protected String[] columnsToArray() {
        return columns.stream().map(fileHeaderItem -> fileHeaderItem.getColumnNameInUse()).toArray(String[]::new);
    }
}
