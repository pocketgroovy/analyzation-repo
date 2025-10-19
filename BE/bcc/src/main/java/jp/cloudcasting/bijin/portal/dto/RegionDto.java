package jp.cloudcasting.bijin.portal.dto;

import lombok.Value;

import java.io.Serializable;

/**
 * Created by k-kato on 2017/02/14.
 */
@Value
public class RegionDto implements Serializable {
    private int value;
    private String name;
    private int count;
}
