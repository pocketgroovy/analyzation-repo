package jp.cloudcasting.bijin.portal.controller.web;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class ErrorController {

    @RequestMapping(value = "/404", method = RequestMethod.GET)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound() {
        return "common/404";
    }

    @RequestMapping(value = "/500", method = RequestMethod.GET)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String internalServerError() {
        return "common/500";
    }

    @RequestMapping(value = "/503", method = RequestMethod.GET)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String serviceUnavailable() {
        return "common/503";
    }

    @RequestMapping(value = "/504", method = RequestMethod.GET)
    @ResponseStatus(HttpStatus.GATEWAY_TIMEOUT)
    public String gatewayTimeout() {
        return "common/504";
    }

}