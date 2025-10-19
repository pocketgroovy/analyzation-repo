package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.common.repository.UserRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jp.cloudcasting.bijin.portal.util.ValueUtil;

import java.sql.Date;
import java.util.concurrent.TimeUnit;

@Service
public class UserService {

    @Autowired
    UserRepository userRepository;

    private final String CHARACTER_ERROR = "住所に利用できない文字が含まれています。";
    private final String ADDRESS_NULL = "アドレスを null にすることはできません";

    public void validateFamilyInformation(long birthTime, String address1, String address2, String protectorAddress) {

        long systemTime = System.currentTimeMillis();
        long twentyYearsInMillis = TimeUnit.DAYS.toMillis(365 * 20);
        Date now = new Date(systemTime);
        Date minimumPossibleAge = new Date(birthTime + twentyYearsInMillis);


        if (StringUtils.isBlank(address1)) {
            throw new IllegalArgumentException(ADDRESS_NULL);
        }

        if (ValueUtil.validateMachineDependentCharacter(address1)) {
            throw new IllegalArgumentException(CHARACTER_ERROR);
        }

        if (ValueUtil.validateMachineDependentCharacter(address2)) {
            throw new IllegalArgumentException(CHARACTER_ERROR);
        }
        if (minimumPossibleAge.after(now)) {
            if (StringUtils.isBlank(protectorAddress)) {
                throw new IllegalArgumentException(ADDRESS_NULL);
            }

            if (ValueUtil.validateMachineDependentCharacter(protectorAddress)) {
                throw new IllegalArgumentException(CHARACTER_ERROR);
            }
        }

    }

    public void validateFamilyInformation(String address1, String address2) {

        if (StringUtils.isBlank(address1)) {
            throw new IllegalArgumentException(ADDRESS_NULL);
        }

        if (ValueUtil.validateMachineDependentCharacter(address1)) {
            throw new IllegalArgumentException(CHARACTER_ERROR);
        }

        if (ValueUtil.validateMachineDependentCharacter(address2)) {
            throw new IllegalArgumentException(CHARACTER_ERROR);
        }
    }

    public void validateFamilyInformationAddressNotDefine(String address1, String address2) {

        if (ValueUtil.validateMachineDependentCharacter(address1)) {
            throw new IllegalArgumentException(CHARACTER_ERROR);
        }

        if (ValueUtil.validateMachineDependentCharacter(address2)) {
            throw new IllegalArgumentException(CHARACTER_ERROR);
        }
    }

    public boolean existsById(long userId){
        return userRepository.existsById(userId);
    }
}
