package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.repository.ClientRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.ClientDto;
import jp.cloudcasting.bijin.portal.dto.SettlementOrderDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.Optional;
import java.util.Random;

@Service
public class ClientService {

    @Autowired
    ClientRepository clientRepository;

    /**
     * ID ごとにクライアント ID の使用が存在することを確認する
     * @param clientId クライアントID
     * @return クライアント ID の場合は true または false で終了します
     */
    public BaseResponseDto checkClientId(long clientId) {
        Optional<Client> optional = clientRepository.findById(clientId);
        if(!optional.isPresent()) {
            return new BaseResponseDto(404,"client id not found", false);
        }
        ClientDto clientDto = new ClientDto(optional.get());
        return new BaseResponseDto(200,"Success", clientDto);
    }

    public boolean validateMachineDependentCharacter(String element) {
        if (StringUtils.isBlank(element)) {
            return false;
        } else {
            String[] elementList = element.split("");
            for (String ele : elementList) {
                if (Constants.Client.MACHINE_DEPENDENT_CHARACTER.contains(ele)) {
                    return true;
                }
            }
        }
        return false;
    }

    public String getCompanyName(ClientDto client) {
        if (client.getUsageCorporateAbbreviation() == 0) {
            return client.getName();
        } else if (client.getUsageCorporateAbbreviation() == 1) {
            return client.getCorporateAbbreviation() + client.getName();
        } else {
            return client.getName() + client.getCorporateAbbreviation();
        }
    }

    public String getIssueNumber(String jobToken, String orderId, int number) {
        String firstPart = jobToken.substring(jobToken.length() - 4);
        StringBuilder secondPart = new StringBuilder(orderId);
        if (secondPart.length() < 5) {
            for (int i = 0; i < 5; i++) {
                if (secondPart.length() != 5) {
                    secondPart.append("0");
                }
            }
        }
        secondPart.reverse();
        if (number < 10) {
            return firstPart + secondPart + "0" + number;
        } else {
            return firstPart + secondPart + number;
        }
    }

    public String getJobToken(SettlementOrderDto order) {
        String jobToken;
        if (order.getJob() != null) {
            jobToken = BigIntObfuscator.obfuscateForJobId(order.getJob().getId(), order.getJob().getJobType());
        } else {
            jobToken = BigIntObfuscator.obfuscateForJobId(order.getOffer().getJob().getId(), order.getOffer().getJob().getJobType());
        }
        return jobToken;
    }

    public boolean existsByAgencyCode(String agencyCode){
        return clientRepository.existsByAgencyCode(agencyCode);
    }
}
