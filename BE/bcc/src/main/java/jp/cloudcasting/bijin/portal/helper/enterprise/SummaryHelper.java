package jp.cloudcasting.bijin.portal.helper.enterprise;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import jp.cloudcasting.bijin.common.entity.enterprise.CastSummaryCount;
import jp.cloudcasting.bijin.common.entity.enterprise.ClientSummaryCount;
import jp.cloudcasting.bijin.common.repository.enterprise.CastSummaryCountRepository;
import jp.cloudcasting.bijin.common.repository.enterprise.ClientSummaryCountRepository;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseSummaryCountRepository;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseSummaryCount;
import jp.cloudcasting.bijin.portal.helper.DateHelper;

@Component
public class SummaryHelper {

    @Autowired
    CastSummaryCountRepository castSummaryCountRepository;

    @Autowired
    ClientSummaryCountRepository clientSummaryCountRepository;

    @Autowired
    EnterpriseSummaryCountRepository enterpriseSummaryCountRepository;

    /**
     * キャストのサマリー取得
     *
     * @param agencyCode
     * @param beginMonth
     * @param endMonth
     * @return
     */
    public CastSummaryCount getCastSummary(String agencyCode, String beginMonth, String endMonth) {

        int newRegisteredCast = castSummaryCountRepository.countNewRegisteredCast(agencyCode, beginMonth, endMonth);
        int enteredCast = castSummaryCountRepository.countEnteredCast(agencyCode, beginMonth, endMonth);
        int settledJob = castSummaryCountRepository.countSettledJob(agencyCode, beginMonth, endMonth);
        int settledOffer = castSummaryCountRepository.countSettledOffer(agencyCode, beginMonth, endMonth);
        int willWorkJobCast = castSummaryCountRepository.countWillWorkJobCast(agencyCode, beginMonth, endMonth);
        int willWorkOfferCast = castSummaryCountRepository.countWillWorkOfferCast(agencyCode, beginMonth, endMonth);

        CastSummaryCount castSummary = new CastSummaryCount();
        castSummary.setNewRegisteredCast(newRegisteredCast);
        castSummary.setEnteredCast(enteredCast);
        castSummary.setSettledJob(settledJob + settledOffer);
        castSummary.setWillWorkCast(willWorkJobCast + willWorkOfferCast);

        return castSummary;
    }

    /**
     * キャストのサマリーをテーブルから取得
     *
     * @param userId
     * @param beginDate
     * @param endDate
     * @return
     */
    public CastSummaryCount getCastSummaryFromData(long userId, String beginDate, String endDate) {

        List<EnterpriseSummaryCount> summaries = enterpriseSummaryCountRepository.findCastByDate(userId, beginDate, endDate);
        CastSummaryCount castSummaryCount = new CastSummaryCount();
        for (EnterpriseSummaryCount summary : summaries) {
            switch (summary.getTargetId()) {
                case 1: // 新規登録数
                    castSummaryCount.setNewRegisteredCast(summary.getCount());
                    break;
                case 2: // エントリー回数
                    castSummaryCount.setEnteredCast(summary.getCount());
                    break;
                case 3: // 決済された案件数(決済完了)
                    castSummaryCount.setSettledJob(summary.getCount());
                    break;
                case 4: // 稼働予定の人数
                    castSummaryCount.setWillWorkCast(summary.getCount());
                    break;
                default:
                    continue;
            }
        }

        return castSummaryCount;
    }

    public ClientSummaryCount getClientSummary(long agencyId, String beginMonth, String endMonth) {


        int newRegisteredClient = clientSummaryCountRepository.countNewRegisteredClient(agencyId, beginMonth, endMonth);
        int createdJob = clientSummaryCountRepository.countCreatedJob(agencyId, beginMonth, endMonth);
        int createdOffer = clientSummaryCountRepository.countCreatedOffer(agencyId, beginMonth, endMonth);
        int settledJobCast = clientSummaryCountRepository.countSettledJobCast(agencyId, beginMonth, endMonth);
        int settledOfferCast = clientSummaryCountRepository.countSettledOfferCast(agencyId, beginMonth, endMonth);
        int willWorkJobCast = clientSummaryCountRepository.countWillWorkJobCast(agencyId, beginMonth, endMonth);
        int willWorkOfferCast = clientSummaryCountRepository.countWillWorkOfferCast(agencyId, beginMonth, endMonth);

        ClientSummaryCount clientSummary = new ClientSummaryCount();
        clientSummary.setNewRegisteredClient(newRegisteredClient);
        clientSummary.setCreatedJob(createdJob);
        clientSummary.setCreatedOffer(createdOffer);
        clientSummary.setSettledCast(settledJobCast + settledOfferCast);
        clientSummary.setWillWorkCast(willWorkJobCast + willWorkOfferCast);

        return clientSummary;
    }

    /**
     * キャストのサマリーをテーブルから取得
     *
     * @param userId
     * @param beginDate
     * @param endDate
     * @return
     */
    public ClientSummaryCount getClientSummaryFromData(long userId, String beginDate, String endDate) {

        List<EnterpriseSummaryCount> summaries = enterpriseSummaryCountRepository.findClientByDate(userId, beginDate, endDate);
        ClientSummaryCount clientSummaryCount = new ClientSummaryCount();
        for (EnterpriseSummaryCount summary : summaries) {
            switch (summary.getTargetId()) {
                case 1: // 新規登録数
                    clientSummaryCount.setNewRegisteredClient(summary.getCount());
                    break;
                case 5: // 募集オファー登録件数
                    clientSummaryCount.setCreatedJob(summary.getCount());
                    break;
                case 6: // 指名オファー登録件数
                    clientSummaryCount.setCreatedOffer(summary.getCount());
                    break;
                case 7: // 決済した人数
                    clientSummaryCount.setSettledCast(summary.getCount());
                    break;
                case 4: // 稼働予定の人数
                    clientSummaryCount.setWillWorkCast(summary.getCount());
                    break;
                default:
                    continue;
            }
        }

        return clientSummaryCount;
    }

    /**
     * アクティブなキャストのトータル数取得
     *
     * @param userId
     * @param beginDate
     * @param endDate
     * @return
     */
    public int getActiveCastCount(String agencyCode) {
        return castSummaryCountRepository.countActiveCast(agencyCode);
    }

    /**
     * アクティブなクライアントのトータル数取得
     *
     * @param userId
     * @return
     */
    public int getActiveClientCount(long agencyId) {
        return clientSummaryCountRepository.countActiveClient(agencyId);
    }


}
