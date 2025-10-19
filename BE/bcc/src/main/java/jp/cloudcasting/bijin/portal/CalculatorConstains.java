package jp.cloudcasting.bijin.portal;

import jp.cloudcasting.bijin.portal.model.calculator.object.*;

import java.util.Arrays;
import java.util.List;

public class CalculatorConstains {

    public static final double EG_RATE_LESS_THAN_ONE_PERCENT = 0.8;
    public static final double EG_RATE_GREAT_THAN_OR_EQUAL_TO_ONE_PERCENT = 1.0;
    public static final double EG_RATE_GREAT_THAN_OR_EQUAL_TO_TWO_PERCENT = 1.2;
    public static final double EG_RATE_GREAT_THAN_OR_EQUAL_TO_THREE_PERCENT = 1.5;

    public static List<ConstraintTime> CONSTRAINT_TIME_LIST = Arrays.asList(
            new ConstraintTime(1, "3時間以内", 0),
            new ConstraintTime(2, "3時間以上、6時間以内", 0.1),
            new ConstraintTime(3, "6時間以上", 0.2)
    );

    public static List<MediaAttraction> MEDIA_ATTRACTION_LIST = Arrays.asList(
            new MediaAttraction(1, "なし", 0),
            new MediaAttraction(2, "あり", 0.1)
    );

    public static List<ConstraintTimeUseImage> CONSTRAINT_TIME_USE_IMAGE_LIST = Arrays.asList(
            new ConstraintTimeUseImage(1, "3カ月", 10),
            new ConstraintTimeUseImage(2, "6か月", 15),
            new ConstraintTimeUseImage(3, "12か月", 20),
            new ConstraintTimeUseImage(4, "24か月", 35)
    );

    public static List<MonopolisticCompetition> MONOPOLIST_COMPETITION_LIST = Arrays.asList(
            new MonopolisticCompetition(1, "なし", 0.7),
            new MonopolisticCompetition(2, "あり", 1)
    );

    public static List<ScopeOfUse> SCOPE_OF_USE_LIST = Arrays.asList(
            new ScopeOfUse(1, "すべて", 0),
            new ScopeOfUse(2, "テレビCMあり", 0.1),
            new ScopeOfUse(3, "WEBのみ限定", 0.2),
            new ScopeOfUse(4, "WEB＋タクシーCMのみ", 0.1)
    );

    public static List<OperatingTime> OPERATING_TIME_LIST = Arrays.asList(
            new OperatingTime(1, "なし", 0),
            new OperatingTime(2, "1回", 0.2),
            new OperatingTime(3, "2回", 0.4),
            new OperatingTime(4, "3回以上", 0.6)
    );

    public static List<SnsOperation> SNS_OPERATION_LIST = Arrays.asList(
            new SnsOperation(1, "なし", 1),
            new SnsOperation(2, "あり", 1.2)
    );

    public static List<NumberOfPostsOnSns> NUMBER_OF_POSTS_ON_SNS_LIST = Arrays.asList(
            new NumberOfPostsOnSns(1, "1回", 1),
            new NumberOfPostsOnSns(2, "2回", 1.8),
            new NumberOfPostsOnSns(3, "3回", 2.5),
            new NumberOfPostsOnSns(4, "4回", 3),
            new NumberOfPostsOnSns(5, "5回", 3.5)
    );

    public static List<SecondaryUseSns> SECONDARY_USE_SNS_LIST = Arrays.asList(
            new SecondaryUseSns(1, "3ヵ月", 0.5),
            new SecondaryUseSns(2, "6ヵ月", 0.8),
            new SecondaryUseSns(3, "12ヵ月", 1)
    );

    public static List<AmountOfTravel> AMOUNT_OF_TRAVEL_LIST = Arrays.asList(
            new AmountOfTravel(1, "10000円", 10000),
            new AmountOfTravel(2, "20000円", 20000),
            new AmountOfTravel(3, "30000円", 30000),
            new AmountOfTravel(4, "40000円", 40000),
            new AmountOfTravel(5, "50000円", 50000),
            new AmountOfTravel(6, "60000円", 60000),
            new AmountOfTravel(7, "70000円", 70000),
            new AmountOfTravel(8, "80000円", 80000),
            new AmountOfTravel(9, "90000円", 90000),
            new AmountOfTravel(10, "100000円以上", 100000)
    );

    public static List<OptionUseImagePromoteEvent> OPTION_USE_IMAGE_PROMOTE_EVENT_LIST = Arrays.asList(
            new OptionUseImagePromoteEvent(1, "なし", 0, false),
            new OptionUseImagePromoteEvent(2, "あり", 0, true)
    );

    public static List<PlaceOfEvent> PLACE_OF_EVENT_LIST = Arrays.asList(
            new PlaceOfEvent(1, "都内"),
            new PlaceOfEvent(2, "都内以外")
    );
}
