package jp.cloudcasting.bijin.v2.client.bankcode.model;

import java.util.List;
import lombok.Data;

@Data
public class BcSearchResult<T> {

    private List<T> data;
    private Integer size;
    private Integer limit;
    private Boolean hasNext;
    private Boolean hasPrev;
    private String nextCursor;
    private String prevCursor;
    private String version;
}
