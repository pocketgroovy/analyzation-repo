(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('CastSkillCompleteModalController',
		['$modalInstance', '$timeout', '$window', 'text',
		function($modalInstance, $timeout, $window, text) {
			var ctrl = this;
            ctrl.text = text;

			// 閉じる
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
                //スキル設定をload
                $window.location.href="/cast/skilllist";
			}
		}
	]);
})();