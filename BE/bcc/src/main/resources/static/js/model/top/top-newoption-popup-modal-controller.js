(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('TopNewOptionPopupModalController',["$scope", "$http", "$window", '$timeout', '$modalInstance', 'auth',
		function($scope, $http, $window, $timeout, $modalInstance, auth){
			var ctrl = this;
            ctrl.auth = auth;
            ctrl.acs002 = 0;

            //次回以降表示しない
            ctrl.change = function (){
                // ON/OFF
                ctrl.acs002 = (ctrl.acs002==0) ? 1 : 0;
                if (ctrl.acs002) {
                    localStorage.setItem(ctrl.auth.profileCode, 'acs002');
                } else {
                    localStorage.removeItem(ctrl.auth.profileCode);
                }
            }

			//画面遷移用
			ctrl.changePage = function (path) {
				$window.location.href = path;
			};

			// 閉じる
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}
	}]);
})();
