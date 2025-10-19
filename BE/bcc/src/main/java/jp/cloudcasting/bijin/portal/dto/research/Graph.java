package jp.cloudcasting.bijin.portal.dto.research;

import lombok.Data;
import lombok.ToString;

import java.util.List;

@Data
@ToString
public class Graph {

    private List<Integer> followerList;
    private int followerRatio; // %表示
    private List<Double> engagementList;
    private int engagementRatio; // %表示
    private double currentEngagement;
    private int max;
    private int step;
    private List<String> label;

}
