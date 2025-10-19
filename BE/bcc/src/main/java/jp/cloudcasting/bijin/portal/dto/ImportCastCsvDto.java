package jp.cloudcasting.bijin.portal.dto;

import java.util.HashMap;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * Cast Csvインポート用 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ImportCastCsvDto {
    private HashMap<String, String> hashmap;
    private List<String> keyList;

}