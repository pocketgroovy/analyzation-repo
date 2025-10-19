package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.portal.dto.research.Talent;
import jp.cloudcasting.bijin.portal.dto.research.TalentSummary;
import jp.cloudcasting.bijin.portal.helper.WebAnalyticsHelper;
import jp.cloudcasting.bijin.common.entity.ModelLight;
import jp.cloudcasting.bijin.common.repository.ModelLightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;

import java.net.InetAddress;
import java.util.List;
import java.util.Objects;

/**
 * 分析サーバーのSNS値でアップデート
 */
@Service
@Transactional(readOnly = false)
public class UpdateSnsTaskService {

    @Autowired
    ModelLightRepository modelLightRepository;

    @Autowired
    WebAnalyticsHelper webAnalyticsHelper;

    //@Scheduled(fixedRate = 60000)    /*1分ごとに実行(テスト用)*/
    @Scheduled(cron = "0 0 11 * * *", zone = "Asia/Tokyo")  // 11:00 daily
    public void updateCastSnsFollowers() {
        try {
            //オブジェクトを取得
            InetAddress ia = InetAddress.getLocalHost();
            String ip = ia.getHostAddress();       //IPアドレス
            String hostname = ia.getHostName();    //ホスト名

            // 本番はweb5で動かす事
            //if ("WEBSVR5".equals(hostname)) {
            if (false) { // 20191010pending
                List<ModelLight> casts = modelLightRepository.findActiveSnsUsers();
                for (ModelLight cast : casts) {
                    // apiサーバーからはNot Foundという結果が200で返ってくる
                    try {
                        TalentSummary talentSummary = webAnalyticsHelper.getTalentSummaryByUserId(cast.getUserId());
                        String uuid = talentSummary.getUuid();
                        // 200で返ってくるのでUUIDがnullかどうかでチェック
                        if (Objects.nonNull(uuid)) {
                            modelLightRepository.updateModelSnsFollowers(talentSummary.getTwitter_follower(), talentSummary.getInstagram_follower(), cast.getUserId());
                        } else {
                            System.out.println(cast.getProfileCode() + ": 分析サーバーにいない");
                        }
                    } catch (HttpClientErrorException e) {
                        e.printStackTrace();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
