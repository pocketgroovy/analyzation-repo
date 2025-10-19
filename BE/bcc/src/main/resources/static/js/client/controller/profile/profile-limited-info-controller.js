(function() {
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('ProfileLimitedInfoController', [ '$scope', '$window', '$timeout', '$modalInstance',
        function($scope, $window, $timeout, $modalInstance) {
        var ctrl = this;

        // キャンセル
        ctrl.dismiss = function () {
            $modalInstance.dismiss();
        }

    }]);
})();