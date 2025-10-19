package jp.cloudcasting.bijin.common.service.sns.post;

import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.SnsPostSearchRequest;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SnsPostService {

    public final String[] FULLWIDTH_NUMBER = {"０","１","２","３","４","５","６","７","８","９"};

    public Map<String, Object> getParameterMap(SnsPostSearchRequest request) {
        Map<String, Object> parameterMap = new HashMap<>();

        if (request.isOfferId()) {
            parameterMap.put("offerId", "%" + getJobId(request.getSearchValue()) + "%");
        }
        if (request.isOfferName()) {
            parameterMap.put("offerName", "%" + request.getSearchValue() + "%");
        }
        if (request.isClientName()) {
            parameterMap.put("clientName", "%" + request.getSearchValue() + "%");
        }
        if (request.isCastName()) {
            parameterMap.put("castName", "%" + request.getSearchValue() + "%");
        }
        if (request.isProfileCode()) {
            parameterMap.put("profileCode", "%" + request.getSearchValue() + "%");
        }
        return parameterMap;
    }

    public List<String> getWhereCause(SnsPostSearchRequest request) {
        List<String> whereCause = new ArrayList<>();

        if (request.isOfferId()) {
            whereCause.add("j.id LIKE :offerId");
        }
        if (request.isOfferName()) {
            whereCause.add("j.job_name LIKE :offerName");
        }
        if (request.isClientName()) {
            whereCause.add("j.client_name LIKE :clientName");
        }
        if (request.isCastName()) {
            whereCause.add("u.name LIKE :castName");
        }
        if (request.isProfileCode()) {
            whereCause.add("m.profile_code LIKE :profileCode");
        }
        return whereCause;
    }

    public String getCode(Byte jobType, Byte typeId){
        if(jobType == 0) {
            if(typeId == 1) {
                return "JB";
            } else if(typeId == 3) {
                return "PJ";
            } else if(typeId == 8) {
                return "AJ";
            }
        } else if (jobType == 1) {
            if(typeId == 1) {
                return "OF";
            } else if(typeId == 3) {
                return "PO";
            } else if(typeId == 8) {
                return "AO";
            }
        }
        return "";
    }

    public String getJobId(String input) {
        if (input == null) {
            return input;
        }
        String temp = input.trim();
        String regex = "^(JB|PJ|AJ|OF|PO|AO)(\\d{13})$";
        if (input.matches(regex)) {
            String remaining = temp.substring(2);
            return String.valueOf(Long.parseLong(remaining));
        } else if (input.matches("\\d+")) {
            return String.valueOf(Long.parseLong(temp));
        }else if (input.matches("^(JB|PJ|AJ|OF|PO|AO)(\\S*)")) {
            return String.valueOf(BigIntObfuscator.deobfuscate(temp));
        } else {
            return input;
        }
    }

    public String getNumberFullWidth(int index) {
        String strNum = "";
        index++;
        if(index < 10){
            strNum = FULLWIDTH_NUMBER[index];
        }else{
            String arrIndex = String.valueOf(index);
            char[] chars = arrIndex.toCharArray();
            for(int i = 0 ; i < chars.length; i++){
                strNum += FULLWIDTH_NUMBER[Integer.valueOf(String.valueOf(chars[i]))];
            }
        }
        return strNum ;
    }
}
