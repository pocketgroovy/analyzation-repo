(function(){
    'use strict';
    var app = angular.module('BijinApp');
	app.controller('CastlistSubscriberPasswordController', ['$scope', '$window', 'jobOpenLimit', 'jobUtilService',
		function($scope, $window, jobOpenLimit, jobUtilService) {
			var ctrl = this;
			// リスト表示期限
			var dayAfter = jobOpenLimit;

			// 表示期限チェック
			ctrl.canDisplay = function(job) {
				return jobUtilService.canDisplaySubscriber(job, dayAfter);
			}

			ctrl.showErrorMessage = function () {
				ctrl.showingError = true;
			}
		}
	]);
})();