package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.form.ContactForm;
import jp.cloudcasting.bijin.portal.form.ContactFormBase;
import jp.cloudcasting.bijin.portal.form.ContactType3Form;
import jp.cloudcasting.bijin.portal.service.MailerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

// for analyze

/**
 * クライアント画面 コントローラ
 */
@Controller
@RequestMapping("confirmation-file")
public class BijinMyNumberController extends UserTypeController {

    public BijinMyNumberController() {
        super("confirmation-file");
    }

    /**
     * my number form
     *
     * @param model
     * @return
     */
    @RequestMapping(value = "", method = RequestMethod.GET)
    public String top(Model model) {
        return "my_number/form";
    }

}
