(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('CastSettingAlertModalController',
		['$modalInstance', '$timeout', '$window', 'form',
		function($modalInstance, $timeout, $window, form) {
			var ctrl = this;
			ctrl.form = form;

			// 閉じる
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}
		}
	]);
})();