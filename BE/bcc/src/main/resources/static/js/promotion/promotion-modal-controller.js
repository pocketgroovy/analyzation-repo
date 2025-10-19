(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('PromotionModalController',['$scope', '$modalInstance', '$window',
		function($scope, $modalInstance, $window) {
			var ctrl = this;

            ctrl.changePage = function(path) {
                $window.location.pathname = path;
            }

			// キャンセル
			ctrl.dismiss = function () {
                $modalInstance.dismiss('cancel');
                if ($scope.y >= 0) {
                    window.scrollTo(0, $scope.y);
                }
			}
		}
	]);
})();
