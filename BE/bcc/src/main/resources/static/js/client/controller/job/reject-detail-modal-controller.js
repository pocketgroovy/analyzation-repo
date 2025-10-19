(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('RejectDetailModalController',
        ['$scope', '$location', 'cast', 'offerRejectResource', '$modalInstance', '$timeout', 'bootstrapModal', '$window', '$modal',
        function ($scope, $location, cast, offerRejectResource, $modalInstance, $timeout, bootstrapModal, $window, $modal) {
            var ctrl = this;
            
            // 初期化
            ctrl.init = function() {
                ctrl.notificationDisableFlg = 0;
                ctrl.offerReject = cast.offerReject;
                ctrl.cast = cast;
            }

            // キャンセル
            ctrl.dismiss = function () {
                // 次回通知のチェックボックスにチェックがある場合は通知フラグ無効化
                if(ctrl.notificationDisableFlg == 1){
                    offerRejectResource.disableNotification({
                        offerId: cast.id
                    },function(data){},function(err){
                        console.log(err);
                    });
                }
                $modalInstance.dismiss();
            }

            //【UIリニューアル】
            // 再オファーボタン
            ctrl.offerClick = function () {
                if(ctrl.offerReject.reOfferRejectFlg == 0){
                    $timeout(function() {
                        $window.location.href = '/client/cast-offer?casts=' + ctrl.cast.profileCode;
                    },500);
                }
            }

        }
    ]);
})();