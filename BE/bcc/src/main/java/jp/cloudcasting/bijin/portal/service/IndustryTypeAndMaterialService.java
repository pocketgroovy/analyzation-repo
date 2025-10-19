package jp.cloudcasting.bijin.portal.service;

import java.util.List;

import jp.cloudcasting.bijin.common.entity.IndustryTypeAndMaterial;
import jp.cloudcasting.bijin.common.repository.IndustryTypeAndMaterialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class IndustryTypeAndMaterialService {

    @Autowired
    IndustryTypeAndMaterialRepository industryTypeAndMaterialRepository;

    public List<IndustryTypeAndMaterial> getIndustryTypeAndMaterialList() {
        return industryTypeAndMaterialRepository.findAll();
    }

    public void updateTagId(long tagId, long id) {
        industryTypeAndMaterialRepository.updateTagId(tagId, id);
    }
}
