(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('BlacklistController',
		['$modalInstance', '$timeout',
		function($modalInstance, $timeout) {
			var ctrl = this;

			// 閉じる
			ctrl.dismiss = function () {
					$modalInstance.dismiss();
			}
		}
	]);
})();