(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('CastSkillAlertModalController',
		['$modalInstance', '$timeout', '$window', 'form',
		function($modalInstance, $timeout, $window, form) {
			var ctrl = this;
			ctrl.form = form.form;
			ctrl.pinFlag = form.pinFlag;

			// 閉じる
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}
		}
	]);
})();