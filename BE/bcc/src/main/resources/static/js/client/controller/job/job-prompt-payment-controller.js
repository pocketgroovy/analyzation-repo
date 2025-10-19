(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobPromptPaymentController',
        ['$modalInstance', '$window', '$modal', 'bootstrapModal', 
        function($modalInstance, $window, $modal, bootstrapModal) {
            var ctrl = this;

            // 戻る
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();
