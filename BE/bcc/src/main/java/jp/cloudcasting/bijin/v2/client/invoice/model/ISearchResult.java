package jp.cloudcasting.bijin.v2.client.invoice.model;

import java.util.List;
import lombok.Data;

@Data
public class ISearchResult {

    private List<ISearchAnnouncementResult> announcement;
}
