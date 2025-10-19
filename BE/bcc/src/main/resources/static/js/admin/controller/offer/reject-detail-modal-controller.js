(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('RejectDetailModalController',
        ['$scope', '$location', 'offerReject', 'castName', '$modalInstance', '$timeout', 'bootstrapModal', '$window', '$modal',
        function ($scope, $location, offerReject, castName, $modalInstance, $timeout, bootstrapModal, $window, $modal) {
            var ctrl = this;
            
            // 初期化
            ctrl.init = function() {
                ctrl.offerReject = offerReject;
                ctrl.castName = castName;
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

        }
    ]);
})();