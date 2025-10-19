(function() {
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('ProfileShareQrcodeController', [ '$scope', '$window', '$timeout', 'bootstrapModal', '$modalInstance', 'profileCode',
        function($scope, $window, $timeout, bootstrapModal, $modalInstance, profileCode) {
        var ctrl = this;
        ctrl.profileCode = profileCode;

        ctrl.url = 'https://cloudcasting.jp/profile/' + profileCode;

        // キャンセル
        ctrl.dismiss = function () {
            $modalInstance.dismiss();
        }

    }]);
})();