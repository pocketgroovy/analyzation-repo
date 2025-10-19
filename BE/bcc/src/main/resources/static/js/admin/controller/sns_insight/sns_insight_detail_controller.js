(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('InsightDetailController',
        ['$modalInstance', 'bootstrapModal', '$modal', '$window', 'insight',
            function ($modalInstance, bootstrapModal, $modal, $window, insight) {
                var ctrl = this;
                ctrl.insight = insight;

                ctrl.dismiss = function() {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();