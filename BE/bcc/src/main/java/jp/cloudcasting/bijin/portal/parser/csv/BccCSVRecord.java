package jp.cloudcasting.bijin.portal.parser.csv;

import com.google.common.collect.ImmutableMap;
import lombok.AllArgsConstructor;
import lombok.Value;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.metamodel.SingularAttribute;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

@Value
@AllArgsConstructor
@SuppressWarnings("unchecked")
public class BccCSVRecord {

    public static final Map<String, Boolean> ALLOWED_BOOLEAN_STRING_VALUES = ImmutableMap.<String, Boolean>builder()
            .put("1", true)
            .put("yes", true)
            .put("true", true)
            .put("はい", true)
            .put("0", false)
            .put("no", false)
            .put("false", false)
            .put("いいえ", false)
            .build();
    private static final String REQUIRED_ERROR = "必須";
    private static final String MAP_PARSING_ERROR = "%s - %s";
    private static final String NOT_A_NUMBER_ERROR = "数字_のみ";
    private static final String NOT_A_VALID_BOOLEAN_ERROR = "%s - %s";
    private static final String NOT_A_VALID_DATE_ERROR = "%s - %s";
    private CSVRecord csvRecord;
    private String dateFormat;

    public <T> T parse(SingularAttribute<?, T> attribute) throws BccCSVParserException {
        try {
            return parse(attribute, null);
        } catch (Exception e) {
            throw e;
        }
    }


    public <T> T parse(SingularAttribute<?, T> attribute, Boolean required) throws BccCSVParserException {
        try {
            String value = csvRecord.get(attribute.getName());
            Class<T> clazz = attribute.getJavaType();

            boolean isEmpty = StringUtils.isEmpty(value);

            if (!attribute.isOptional() && isEmpty) {
                if (required == null || (required != null && required)) {
                    throw new BccCSVParserException(REQUIRED_ERROR);
                } else {
                    return null;
                }
            }

            if (isEmpty) return null;

            if (clazz == String.class) {
                return (T) StringEscapeUtils.unescapeCsv(value);
            }
            if (clazz == Boolean.class || clazz == boolean.class) {
                return (T) parseBooleanValue(value);
            }
            if (clazz == Integer.class || clazz == int.class) {
                return (T) Integer.valueOf(value);
            }

            if (clazz == Long.class || clazz == long.class) {
                return (T) Long.valueOf(value);
            }

            if (clazz == Date.class) {
                return (T) new SimpleDateFormat(dateFormat).parse(value);
            }
        } catch (ParseException parseException) {
            throw new BccCSVParserException(String.format(NOT_A_VALID_DATE_ERROR, REQUIRED_ERROR, dateFormat));
        } catch (NumberFormatException numberFormatException) {
            throw new BccCSVParserException(NOT_A_NUMBER_ERROR);
        }
        return null;
    }

    private Boolean parseBooleanValue(String value) {
        String booleanValue = value.toLowerCase();

        if (ALLOWED_BOOLEAN_STRING_VALUES.containsKey(booleanValue)) {
            return ALLOWED_BOOLEAN_STRING_VALUES.get(booleanValue);
        }

        throw new BccCSVParserException(String.format(NOT_A_VALID_BOOLEAN_ERROR, REQUIRED_ERROR, ALLOWED_BOOLEAN_STRING_VALUES.keySet().toString()));
    }


    public Short parseMapValue(SingularAttribute attribute, Map<Integer, String> map) {
        return parseMapValue(attribute.getName(), map, true);
    }

    public Short parseMapValue(String columnName, Map<Integer, String> map) {
        return parseMapValue(columnName, map, true);
    }

    public Short parseMapValue(String columnName, Map<Integer, String> map, boolean required) {
        String value = csvRecord.get(columnName);

        if (required && StringUtils.isEmpty(value)) {
            throw new BccCSVParserException(REQUIRED_ERROR);
        }

        for (Map.Entry<Integer, String> entry : map.entrySet()) {
            if (entry.getValue().equals(value)) {
                return entry.getKey().shortValue();
            }
        }
        if (!required || StringUtils.isNotEmpty(value)) {
            String errorMessage = String.format(MAP_PARSING_ERROR, REQUIRED_ERROR, map.values().toString());
            throw new BccCSVParserException(errorMessage);
        }
        return null;
    }

    public String getFieldValue(SingularAttribute attribute) {
        return csvRecord.get(attribute.getName());
    }

    public String getFieldValue(String columnName) {
        return csvRecord.get(columnName);
    }

    public String getFieldValue(int index) {
        return csvRecord.get(index);
    }

    public boolean isFieldSet(SingularAttribute attribute) {
        return csvRecord.isSet(attribute.getName());
    }

    public boolean isFieldSet(String columnName) {
        return csvRecord.isSet(columnName);
    }

    public long getRowNumber() {
        return csvRecord.getRecordNumber() - 1;
    }
}
