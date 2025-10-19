package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.common.entity.EnterpriseAgency;
import jp.cloudcasting.bijin.common.entity.EnterpriseClientSettlement;
import jp.cloudcasting.bijin.common.entity.EnterpriseClientSimple;
import jp.cloudcasting.bijin.common.entity.EnterpriseUserLight;
import jp.cloudcasting.bijin.common.repository.EnterpriseAgencyRepository;
import jp.cloudcasting.bijin.common.repository.EnterpriseClientSettlementRepository;
import jp.cloudcasting.bijin.common.repository.EnterpriseClientSimpleRepository;
import jp.cloudcasting.bijin.common.repository.EnterpriseUserLightRepository;
import jp.cloudcasting.bijin.common.repository.impl.CommonMessagesPagingRepositoryImpl;
import jp.cloudcasting.bijin.portal.Constants;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

@Service
@Transactional(readOnly = false)
public class InsertEnterpriseTaskService {

    private static final Logger LOGGER = LoggerFactory.getLogger(InsertEnterpriseTaskService.class);

    @Autowired
    EnterpriseAgencyRepository enterpriseAgencyRepository;

    @Autowired
    EnterpriseClientSimpleRepository enterpriseClientSimpleRepository;

	@Autowired
	EnterpriseClientSettlementRepository enterpriseClientSettlementRepository;

	@Autowired
	EnterpriseUserLightRepository enterpriseUserLightRepository;


    /**
     * 既存AgencyとProductionにclientの役割を持たせるために、レコードを追加するバッチ
     * Admin側で両者を新規作成する際に、レコードを追加する処理をいれて不要になった為、コメントアウト
     */
    // @Scheduled(cron = "0 0 23 * * *", zone = "Asia/Tokyo") /* 毎日23時に実行 */
    // public void insertAgencyClient() {
    //     try {
    //         // オブジェクトを取得
    //         InetAddress ia = InetAddress.getLocalHost();
    //         String ip = ia.getHostAddress(); // IPアドレス
    //         String hostname = ia.getHostName(); // ホスト名

    //         // 本番環境のサーバーが二基それぞれで動作しているため
    //         if ("WEBSVR4".equals(hostname)) {

    //             LOGGER.info("============== Insert Enterprise agency/production");
    //             LOGGER.info("-- START");
    //             List<EnterpriseAgency> agencyList = enterpriseAgencyRepository.findAllAgencyList();
    //             addAgencyClient(agencyList);

    //             List<EnterpriseClientSimple> productionList = enterpriseClientSimpleRepository.findAllOrganizer();
    //             addProdcutonClientSettlement(productionList);

    //             LOGGER.info("-- FINISH");
    //         }
    //     } catch (Exception e) {
    //         e.printStackTrace();
    //         LOGGER.info("---- !!!!! Exception ----");
    //     }
    // }

    /**
     * エージェンシ用クライアント作成
     */
    private void addAgencyClient(List<EnterpriseAgency> agencyList) {

        LOGGER.info("-- Add agency");

        for (EnterpriseAgency agency : agencyList) {

            try {

                LOGGER.info("---- Agency ---- agency.id: " + agency.getId());
                LOGGER.info("---- Agency ---- agency.agency_name: " + agency.getAgencyName());

                // ユーザーIDでユーザーのレコードの存在チェック
                int count = enterpriseUserLightRepository.checkExistUser(agency.getUserId());

                // 存在した場合スキップ
                if (count > 0) {
                    LOGGER.info("----!! skip");
                    continue;
                }

                // ユーザー採番
                LOGGER.info("---- Registered Cast ---- BEGIN");
                EnterpriseUserLight user = new EnterpriseUserLight(
                        agency.getAgencyName(),
                        agency.getEmail(),
                        Constants.Common.AccountType.AGENCY_ACCOUNT_ID,
                        agency.getDeleteFlag() ? (byte) 2 : (byte) 1
                );
                user = enterpriseUserLightRepository.save(user);
                LOGGER.info("---- Registered Cast ---- user.id: " + user.getId());

                // agencyの更新
                LOGGER.info("---- Updated Agency ---- BEGIN");
                agency.setUserId(user.getId());
                enterpriseAgencyRepository.save(agency);
                LOGGER.info("---- Updated Agency ---- agency.user_id: " + agency.getUserId());

                // クライアントレコード作成
                LOGGER.info("---- Updated Client ---- BEGIN");
                EnterpriseClientSimple client = new EnterpriseClientSimple(
                        user.getId(),
                        user,
                        "担当者名",
                        (byte) 1
                );
                client = enterpriseClientSimpleRepository.save(client);
                LOGGER.info("---- Updated Client ---- client.user_id: " + client.getUserId());

                Timestamp timestamp = new Timestamp(new Date().getTime());
                byte paymentType = 2;
                byte accountType = 0;

                // クライアント決済レコード作成
                LOGGER.info("---- Registered Client Settlement ---- BEGIN");
                EnterpriseClientSettlement settlement = new EnterpriseClientSettlement(
                        client.getUserId(),
                        (byte) 1,
                        paymentType,
                        accountType,
                        agency.getDeleteFlag() ? (byte) 2 : (byte) 1,
                        "Batch",
                        timestamp,
                        timestamp
                );
                enterpriseClientSettlementRepository.save(settlement);
                LOGGER.info("---- Registered Client Settlement ---- client_settlement.user_id: " + settlement.getClientId());
            } catch (Exception e) {
                LOGGER.info("---- Exception!!!!");
                e.printStackTrace();
            }
        }
	}
	
	/**
	 * プロダクション用クライアント決済作成
	 */
	private void addProdcutonClientSettlement(List<EnterpriseClientSimple> productionList) {

        LOGGER.info("-- Registered Client Settlement");

		for (EnterpriseClientSimple production: productionList) {

		    try {
                LOGGER.info("---- Production ---- client.user_id: " + production.getUserId());

                int count = enterpriseClientSettlementRepository.checkExistClientSettlement(production.getUserId());
                // 存在した場合スキップ
                if (count > 0) {
                    LOGGER.info("----!! skip");
                    continue;
                }

                Timestamp timestamp = new Timestamp(new Date().getTime());
                byte paymentType = 2;
                byte accountType = 0;

                // クライアント決済レコード作成
                LOGGER.info("---- Registered Client Settlement ---- BEGIN");
                EnterpriseClientSettlement settlement = new EnterpriseClientSettlement(
                        production.getUserId(),
                        (byte) 1,
                        paymentType,
                        accountType,
                        production.getUser().getUserStatus() == (byte) 2 ? (byte) 2 : (byte) 1,
                        "Batch",
                        timestamp,
                        timestamp
                );
                enterpriseClientSettlementRepository.save(settlement);
                LOGGER.info("---- Registered Client Settlement ---- client_settlement.user_id: " + settlement.getClientId());
            } catch (Exception e) {
                LOGGER.info("---- Exception!!!!");
                e.printStackTrace();
            }
		}

	}

}