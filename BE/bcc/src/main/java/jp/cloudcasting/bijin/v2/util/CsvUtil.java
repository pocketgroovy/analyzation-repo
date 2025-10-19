package jp.cloudcasting.bijin.v2.util;

import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.exceptions.CsvRequiredFieldEmptyException;
import jp.cloudcasting.bijin.v2.error.ErrorCode;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;

public class CsvUtil {

    public static <T> List<T> readCsv(MultipartFile csv,
                                      Class<T> targetType) {
        try (InputStream inputStream = csv.getInputStream();
             InputStreamReader inputStreamReader = new InputStreamReader(inputStream, "Shift_JIS");
             BufferedReader reader = new BufferedReader(inputStreamReader)) {

            CsvToBean<T> csvToBean = new CsvToBeanBuilder<T>(reader)
                    .withType(targetType)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withSeparator(',')
                    .withIgnoreQuotations(true)
                    .build();

            return csvToBean.parse();
        } catch (IOException e) {
            throw ErrorCode.CSV_HAS_WRONG_ENCODING.asException();
        } catch (Exception e) {
            long lineNumber = ((CsvRequiredFieldEmptyException) e.getCause()).getLineNumber();
            throw ErrorCode.NUMBER_OF_DATA_FIELDS_DOES_NOT_MATCH_NUMBER_OF_HEADERS.asException(String.valueOf(lineNumber));
        }
    }
}
