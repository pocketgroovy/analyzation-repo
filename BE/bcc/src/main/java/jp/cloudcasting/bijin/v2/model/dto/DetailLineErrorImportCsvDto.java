package jp.cloudcasting.bijin.v2.model.dto;

import lombok.Data;

import java.util.LinkedHashMap;

@Data
public class DetailLineErrorImportCsvDto {
    private int lineNumber;
    private LinkedHashMap<String, String> errorList;
}
