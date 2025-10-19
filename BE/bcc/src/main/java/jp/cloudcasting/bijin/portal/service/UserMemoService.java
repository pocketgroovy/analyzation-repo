package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.common.entity.UserMemo;
import jp.cloudcasting.bijin.common.repository.UserMemoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class UserMemoService {
    @Autowired
    UserMemoRepository userMemoRepository;

    public UserMemo saveUserMemo(Long userId, String memo) {
        UserMemo userMemo = new UserMemo();
        LocalDate registerDate = LocalDate.now();
        LocalDate updatedDate = LocalDate.now();
        userMemo.setMemo(memo);
        userMemo.setUserId(userId);
        userMemo.setRegisterDate(registerDate);
        userMemo.setUpdatedDate(updatedDate);
        return userMemoRepository.save(userMemo);
    }

    public void updateUserMemo(Long userMemoId, String memo) {
        userMemoRepository.updateMemoById(userMemoId, memo);
    }

    public UserMemo getMemoByUserId(Long userId) {
        return userMemoRepository.getUserMemoByUserId(userId);
    }

    public Optional<UserMemo> findUserMemoById(Long id) {
        return userMemoRepository.findById(id);
    }
}
