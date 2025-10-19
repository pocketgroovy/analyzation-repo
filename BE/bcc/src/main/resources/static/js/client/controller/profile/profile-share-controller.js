(function() {
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('ProfileShareController', [ '$scope', '$window', '$timeout', 'bootstrapModal', '$modalInstance', '$modal', 'model',
        function($scope, $window, $timeout, bootstrapModal, $modalInstance, $modal, model) {
        var ctrl = this;
        ctrl.model = model;

        // Facebookでシェアする
        ctrl.shareFacebook = function(profileCode){
            open( "https://www.facebook.com/sharer/sharer.php?u=https://cloudcasting.jp/profile/" + profileCode, "_blank" ) ;
        }

        // QRコード表示
        ctrl.showQRCode = function(profileCode) {
            $modalInstance.dismiss();
            $modal.open({
                templateUrl: 'profile_profile_qrcode_modal',
                controller: 'ProfileShareQrcodeController as ctrl',
                size: 'lg',
                resolve: {
                    profileCode : function (){
                        return angular.copy(profileCode);
                    }
                }
            });
        }

        // キャンセル
        ctrl.dismiss = function () {
            $modalInstance.dismiss();
        }

    }]);
})();