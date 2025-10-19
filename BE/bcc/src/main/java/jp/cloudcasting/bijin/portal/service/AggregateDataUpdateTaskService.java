package jp.cloudcasting.bijin.portal.service;


import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.AgentManageCount;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.OrganizerManageCount;
import jp.cloudcasting.bijin.common.repository.AgentManageCountRepository;
import jp.cloudcasting.bijin.common.repository.CastUseCountRepository;
import jp.cloudcasting.bijin.common.repository.ClientUseCountRepository;
import jp.cloudcasting.bijin.common.repository.OrganizerManageCountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Optional;

@Service
@Transactional(readOnly = false)
public class AggregateDataUpdateTaskService {
    @Autowired
    DatabaseService databaseService;

    @Autowired
    AgentManageCountRepository agentManageCountRepository;

    @Autowired
    OrganizerManageCountRepository organizerManageCountRepository;

    @Autowired
    CastUseCountRepository castUseCountRepository;

    @Autowired
    ClientUseCountRepository clientUseCountRepository;

    @Scheduled(cron = "0 0 2 * * *", zone = "Asia/Tokyo")  /*毎日0時0分0秒に実行*/
    public void updateAgentData() {

        //TODO:本番環境での確認後削除
        try {
            //オブジェクトを取得
            InetAddress ia = InetAddress.getLocalHost();
            String ip = ia.getHostAddress();       //IPアドレス
            String hostname = ia.getHostName();    //ホスト名

            //本番環境のサーバーが二基それぞれで動作しているため
            if("WEBSVR2".equals(hostname)){
                for (Agency agency : databaseService.getAllAgencyList()) {
                    Optional<AgentManageCount> count = agentManageCountRepository.findOneManageCount(agency.getId());
                    if(count.isPresent()){
                        count.get().setCastsApplicationCount(castUseCountRepository.sumApplicationCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumApplicationCount(agency.getAgencyCode()) : 0);
                        count.get().setCastsDesignationCount(castUseCountRepository.sumDesignationCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumDesignationCount(agency.getAgencyCode()) : 0);
                        count.get().setCastsApplicationEstablishmentCount(castUseCountRepository.sumApplicationEstablishmentCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumApplicationEstablishmentCount(agency.getAgencyCode()) : 0);
                        count.get().setCastsDesignationEstablishmentCount(castUseCountRepository.sumDesignationEstablishmentCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumDesignationEstablishmentCount(agency.getAgencyCode()) : 0);
                        count.get().setCastsMonthlyApplicationEstablishmentCount(castUseCountRepository.sumMonthlyApplicationEstablishmentCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumMonthlyApplicationEstablishmentCount(agency.getAgencyCode()) : 0);
                        count.get().setCastsMonthlyDesignationEstablishmentCount(castUseCountRepository.sumMonthlyDesignationEstablishmentCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumMonthlyDesignationEstablishmentCount(agency.getAgencyCode()) : 0);
                        count.get().setClientsRecruitmentCount(clientUseCountRepository.sumApplicationCount(agency.getId()) !=null ? clientUseCountRepository.sumApplicationCount(agency.getId()) : 0);
                        count.get().setClientsDesignationCount(clientUseCountRepository.sumDesignationCount(agency.getId()) !=null ? clientUseCountRepository.sumDesignationCount(agency.getId()) : 0);
                        count.get().setClientsRecruitmentEstablishmentCount(clientUseCountRepository.sumApplicationEstablishmentCount(agency.getId()) !=null ? clientUseCountRepository.sumApplicationEstablishmentCount(agency.getId()) : 0);
                        count.get().setCastsDesignationEstablishmentCount(clientUseCountRepository.sumDesignationEstablishmentCount(agency.getId()) !=null ? clientUseCountRepository.sumDesignationEstablishmentCount(agency.getId()) : 0);
                        count.get().setClientsMonthlyRecruitmentEstablishmentCount(clientUseCountRepository.sumMonthlyApplicationEstablishmentCount(agency.getId()) !=null ? clientUseCountRepository.sumMonthlyApplicationEstablishmentCount(agency.getId()) : 0);
                        count.get().setClientsMonthlyDesignationEstablishmentCount(clientUseCountRepository.sumMonthlyDesignationEstablishmentCount(agency.getId()) !=null ? clientUseCountRepository.sumMonthlyDesignationEstablishmentCount(agency.getId()) : 0);
                        agentManageCountRepository.save(count.get());
                    }else {
                        AgentManageCount newEntity = new AgentManageCount(
                                agency.getId(),
                                castUseCountRepository.sumApplicationCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumApplicationCount(agency.getAgencyCode()) : 0,
                                castUseCountRepository.sumDesignationCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumDesignationCount(agency.getAgencyCode()) : 0,
                                castUseCountRepository.sumApplicationEstablishmentCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumApplicationEstablishmentCount(agency.getAgencyCode()) : 0,
                                castUseCountRepository.sumDesignationEstablishmentCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumDesignationEstablishmentCount(agency.getAgencyCode()) : 0,
                                castUseCountRepository.sumMonthlyApplicationEstablishmentCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumMonthlyApplicationEstablishmentCount(agency.getAgencyCode()) : 0,
                                castUseCountRepository.sumMonthlyDesignationEstablishmentCount(agency.getAgencyCode()) !=null ? castUseCountRepository.sumMonthlyDesignationEstablishmentCount(agency.getAgencyCode()) : 0,
                                clientUseCountRepository.sumApplicationCount(agency.getId()) !=null ? clientUseCountRepository.sumApplicationCount(agency.getId()) : 0,
                                clientUseCountRepository.sumDesignationCount(agency.getId()) !=null ? clientUseCountRepository.sumDesignationCount(agency.getId()) : 0,
                                clientUseCountRepository.sumApplicationEstablishmentCount(agency.getId()) !=null ? clientUseCountRepository.sumApplicationEstablishmentCount(agency.getId()) : 0,
                                clientUseCountRepository.sumDesignationEstablishmentCount(agency.getId()) !=null ? clientUseCountRepository.sumDesignationEstablishmentCount(agency.getId()) : 0,
                                clientUseCountRepository.sumMonthlyApplicationEstablishmentCount(agency.getId()) !=null ? clientUseCountRepository.sumMonthlyApplicationEstablishmentCount(agency.getId()) : 0,
                                clientUseCountRepository.sumMonthlyDesignationEstablishmentCount(agency.getId()) !=null ? clientUseCountRepository.sumMonthlyDesignationEstablishmentCount(agency.getId()) : 0
                        );
                        agentManageCountRepository.save(newEntity);
                    }
                }

                for (Client organizer : databaseService.getAllOrganizerList()) {
                    Optional<OrganizerManageCount> count = organizerManageCountRepository.findOneManageCount(organizer.getUserId());
                    if(count.isPresent()){
                        count.get().setCastsApplicationCount(castUseCountRepository.sumApplicationCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumApplicationCount(organizer.getAgencyCode()) : 0);
                        count.get().setCastsDesignationCount(castUseCountRepository.sumDesignationCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumDesignationCount(organizer.getAgencyCode()) : 0);
                        count.get().setCastsApplicationEstablishmentCount(castUseCountRepository.sumApplicationEstablishmentCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumApplicationEstablishmentCount(organizer.getAgencyCode()) : 0);
                        count.get().setCastsDesignationEstablishmentCount(castUseCountRepository.sumDesignationEstablishmentCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumDesignationEstablishmentCount(organizer.getAgencyCode()) : 0);
                        count.get().setCastsMonthlyApplicationEstablishmentCount(castUseCountRepository.sumMonthlyApplicationEstablishmentCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumMonthlyApplicationEstablishmentCount(organizer.getAgencyCode()) : 0);
                        count.get().setCastsMonthlyDesignationEstablishmentCount(castUseCountRepository.sumMonthlyDesignationEstablishmentCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumMonthlyDesignationEstablishmentCount(organizer.getAgencyCode()) : 0);
                        organizerManageCountRepository.save(count.get());
                    }else {
                        OrganizerManageCount newEntity = new OrganizerManageCount(
                                organizer.getUserId(),
                                castUseCountRepository.sumApplicationCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumApplicationCount(organizer.getAgencyCode()) : 0,
                                castUseCountRepository.sumDesignationCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumDesignationCount(organizer.getAgencyCode()) : 0,
                                castUseCountRepository.sumApplicationEstablishmentCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumApplicationEstablishmentCount(organizer.getAgencyCode()) : 0,
                                castUseCountRepository.sumDesignationEstablishmentCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumDesignationEstablishmentCount(organizer.getAgencyCode()) : 0,
                                castUseCountRepository.sumMonthlyApplicationEstablishmentCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumMonthlyApplicationEstablishmentCount(organizer.getAgencyCode()) : 0,
                                castUseCountRepository.sumMonthlyDesignationEstablishmentCount(organizer.getAgencyCode()) !=null ? castUseCountRepository.sumMonthlyDesignationEstablishmentCount(organizer.getAgencyCode()) : 0
                        );
                        organizerManageCountRepository.save(newEntity);
                    }
                }
            }

        } catch (UnknownHostException e1) {
            e1.printStackTrace();
        }
    }
}
