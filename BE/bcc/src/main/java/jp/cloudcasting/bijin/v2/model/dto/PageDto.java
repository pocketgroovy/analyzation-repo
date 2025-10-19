package jp.cloudcasting.bijin.v2.model.dto;

import java.util.List;
import lombok.Value;

@Value
public class PageDto<T> {

    List<T> data;

    PageMetadata metadata;
}
