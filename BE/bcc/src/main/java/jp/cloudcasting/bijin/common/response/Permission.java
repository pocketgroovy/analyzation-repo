package jp.cloudcasting.bijin.common.response;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class Permission extends ResponseDefault {
    HttpStatus status = HttpStatus.FORBIDDEN;
    String message = "Permission Denied!";
}
