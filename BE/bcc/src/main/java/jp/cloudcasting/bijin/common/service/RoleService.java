package jp.cloudcasting.bijin.common.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

@Service
public class RoleService {
    public boolean handleRole(HttpServletRequest request, String role){
        return request.isUserInRole(role);
    }

    public boolean handleRole(HttpServletRequest request, String[] roles){
        for(String role: roles){
            if(request.isUserInRole(role)){
                return true;
            }
        }
        return false;
    }
}
