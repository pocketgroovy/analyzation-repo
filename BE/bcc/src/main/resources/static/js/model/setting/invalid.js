(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('SettingInvalidController',["$scope", "$http", "$window", "$modal",
		function($scope, $http, $window, $modal){
			var ctrl = this;
			
			// 退会確認モーダルを開く
			ctrl.openInvalidConfirmModal = function (auth) {
				$modal.open({
					templateUrl: 'invalid_confirm_modal',
					controller: 'InvalidConfirmModalController as ctrl',
					size: 'lg',
					resolve: {
						auth : function() {
							return angular.copy(auth);
						}
					}
				});
			};

			//画面遷移用
			ctrl.changePage = function (path) {
				$window.location.pathname = path;
			};
	}]);
})();
