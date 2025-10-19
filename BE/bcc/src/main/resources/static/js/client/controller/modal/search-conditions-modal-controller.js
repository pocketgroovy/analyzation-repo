(function() {
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('SearchConditionsModalController', [ '$scope', '$window', '$timeout', 'bootstrapModal', '$modalInstance',
        function($scope, $window, $timeout, bootstrapModal, $modalInstance) {

            var ctrl = this;

            ctrl.dismiss = function() {
                $modalInstance.dismiss();
            }

			// 閉じる
			ctrl.close = function () {
				$modalInstance.close();
			}

        }]);
})();