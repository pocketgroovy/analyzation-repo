(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('OfferApplicationConfirmationModal',
        ['$modalInstance', '$window', '$modal', '$timeout',
        function($modalInstance, $window,  $modal, $timeout) {
            var ctrl = this;

         　　// modal閉じる
            ctrl.cancel = function () {
                $modalInstance.dismiss();
            }

            ctrl.confirm = function () {
                $modalInstance.close();
            }

        }
    ]);
})();
