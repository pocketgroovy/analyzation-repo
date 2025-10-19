(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CancelPolicyModalController', ["$scope", "$rootScope", "$location", "$modalInstance", "$timeout",
        function ($scope, $rootScope, $location, $modalInstance, $timeout) {
            var ctrl = this;

            $timeout(function() {
                $('#agreement').bind('scroll', function() {
                    var scrollHeight = $('#agreement').get(0).scrollHeight;
                    var scrollPosition = $('#agreement').height() + $('#agreement').scrollTop();
                    if ((scrollHeight - scrollPosition) / scrollHeight <= 0.12) {
                        $('#yes-btn').removeClass('cancel-policy-modal__btn__yes--nonactive');
                    }
                });
            }, 1000);

            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            ctrl.ok = function () {
                $modalInstance.close();
            }
        
        }]);

})();
