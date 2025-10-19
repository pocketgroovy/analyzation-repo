package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.portal.service.BmsWrapperService;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.service.FileService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.service.MailMessageService;

import org.springframework.beans.factory.annotation.Autowired;

public abstract class UserTypeController {
	final protected String basePath;

	@Autowired
	protected BmsWrapperService bmsWrapperService;

	@Autowired
	protected DatabaseService databaseService;

	@Autowired
	protected FileService fileService;

	@Autowired
	protected MailerService mailerService;

	@Autowired
	protected MailMessageService mailMessageService;

	public UserTypeController(final String basePath) {
		this.basePath = basePath;
	}

	public String getLoginPath() {
		return basePath + "/login/login_form";
	}

	public String getAllianceLoginPath() {
		return "client/alliance/login_form";
	}
}
