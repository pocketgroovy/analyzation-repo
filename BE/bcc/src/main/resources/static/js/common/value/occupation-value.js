(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.value('occupationValue',
		[
			"未就学児",
			"小学生",
			"中学生",			
			"高校生",
			"短大生",
			"大学生",
			"大学院生",
			"専門学校生",
			"会社員",
			"主婦・家事手伝い",
			"パート・アルバイト",
			"自営業" ,
			"その他"
		]);

		app.value('occupationValueForEnterprise',
		[
			"",
			"未就学児",
			"小学生",
			"中学生",		
			"高校生",
			"短大生",
			"大学生",
			"大学院生",
			"専門学校生",
			"会社員",
			"主婦・家事手伝い",
			"パート・アルバイト",
			"自営業" ,
			"その他"
		]);

})();