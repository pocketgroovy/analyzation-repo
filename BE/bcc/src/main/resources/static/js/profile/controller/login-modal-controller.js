(function() {
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('LoginModalController', [ '$scope', '$window', '$timeout', 'bootstrapModal', '$modalInstance', 'cast',
        function($scope, $window, $timeout, bootstrapModal, $modalInstance, cast) {

            var ctrl = this;
            ctrl.login = function() {
                let path = "";
                if(cast.from == "limited"){
                    path = "client/profile/" + cast.profileCode + "/limited";
                }else if(cast.from == "favorite"){
                    path = "client/profile/" + cast.profileCode + "/like?modelId=" + cast.modelId;
                }else{
                    path = "/client/cast-offer?casts=" + cast.profileCode;
                }
                $window.open(path, '_blank');
            }

            /**
             * 閉じる
             */
            ctrl.dismiss = function() {
                $modalInstance.dismiss();
            }

        }]);
})();