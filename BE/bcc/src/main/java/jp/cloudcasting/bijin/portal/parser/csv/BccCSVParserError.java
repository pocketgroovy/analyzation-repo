package jp.cloudcasting.bijin.portal.parser.csv;

import lombok.AllArgsConstructor;
import lombok.Value;

@Value
@AllArgsConstructor
public class BccCSVParserError {
    private long rowId;
    private String columnName;
    private String error;
}
