package jp.cloudcasting.bijin.common.response;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class Ok extends ResponseDefault {
     static HttpStatus status = HttpStatus.OK;
     static String message = "Success!";
}
