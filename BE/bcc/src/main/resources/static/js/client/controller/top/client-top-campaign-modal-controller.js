(function() {
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('ClientTopCampaignModalController', [ '$scope', '$modalInstance', 'cast', '$timeout', '$window', '$modal',
        function($scope, $modalInstance, cast, $timeout, $window, $modal) {
            var ctrl = this;
            ctrl.cast = cast;

            // 依頼する
            ctrl.offerClick = function() {

                $timeout(function() {
                    $window.location.href = '/client/cast-offer?casts=' + ctrl.cast.profileCode;
                },500);
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
                $modal.open({
                    templateUrl: 'walkthrough',
                    controller: 'ClientWalkthroughController as ctrl',
                    size: 'lg'
                });
            }

        }]);
})();