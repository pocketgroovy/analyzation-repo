(function() {
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('LoginModalController', [ '$scope', '$window', '$timeout', 'bootstrapModal', '$modalInstance',
        function($scope, $window, $timeout, bootstrapModal, $modalInstance) {

            var ctrl = this;

            /**
             * 閉じる
             */
            ctrl.dismiss = function() {
                $modalInstance.dismiss();
            }

        }]);
})();