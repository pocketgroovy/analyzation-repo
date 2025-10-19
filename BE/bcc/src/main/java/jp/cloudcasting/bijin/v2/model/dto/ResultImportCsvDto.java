package jp.cloudcasting.bijin.v2.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class ResultImportCsvDto {
    private int totalSuccessfulLine;
    private int totalFailedLine;
    private int totalLineImported;
    private List<DetailLineErrorImportCsvDto> detailLineErrorList;
}
