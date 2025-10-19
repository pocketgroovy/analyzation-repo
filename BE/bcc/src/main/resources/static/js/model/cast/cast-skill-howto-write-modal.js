(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('CastSkillHowtoWriteModalController',
		['$modalInstance', '$timeout', '$window',
		function($modalInstance, $timeout, $window) {
			var ctrl = this;

			// 閉じる
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}
		}
	]);
})();