package jp.cloudcasting.bijin.portal.helper;

import java.util.*;
import java.text.SimpleDateFormat;
import java.util.stream.Collectors;

import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.entity.SubscriberForMultipleMessage;
import jp.cloudcasting.bijin.portal.dto.CastInfoDto;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Component
public class CastHelper {

    @Autowired
    DatabaseService databaseService;

    /**
     * 起点となるDateから現在の年齢を計算
     *
     * @param date
     * @return
     */
    public static Integer getAgeFromDate(Date date) {

        if (Objects.nonNull(date)) {
            Date now = new Date();
            Calendar nowCal = Calendar.getInstance();
            nowCal.setTime(now);
            nowCal.add(Calendar.DAY_OF_MONTH, 1);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            return (Integer.parseInt(sdf.format(nowCal.getTime())) - Integer.parseInt(sdf.format(date))) / 10000;
        } else {
            return null;
        }
    }

    public <T> Map<Long, String> handleMapCastInfo(List<T> subscribers) {
        if(!CollectionUtils.isEmpty(subscribers)) {
            List<Long> subscriberIds = handleSubscriberIds(subscribers);
            List<CastInfoDto> castInfos = databaseService.getEmailSubscriber(subscriberIds);
            if(!CollectionUtils.isEmpty(castInfos)) {
                Map<Long, String> result = new HashMap<>();
                castInfos.forEach(castInfo -> result.put(castInfo.getId(), castInfo.getEmail()));
                return result;
            }
        }

        return Collections.emptyMap();
    }

    public static <T> List<Long> handleSubscriberIds(List<T> subscribers) {
        List<Long> subscriberIds = new ArrayList<>();
        for (T subscriber : subscribers) {
            if(subscriber instanceof Subscriber) {
                subscriberIds.add(((Subscriber) subscriber).getId());
            } else if(subscriber instanceof SubscriberForMultipleMessage) {
                subscriberIds.add(((SubscriberForMultipleMessage) subscriber).getId());
            }
        }

        return subscriberIds;
    }
}
