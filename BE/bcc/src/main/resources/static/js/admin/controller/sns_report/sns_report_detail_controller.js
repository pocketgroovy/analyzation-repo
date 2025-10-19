(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ReportDetailController',
        ['$modalInstance', 'bootstrapModal', '$modal', '$window', 'report',
            function ($modalInstance, bootstrapModal, $modal, $window, report) {
                var ctrl = this;
                ctrl.report = report;

                ctrl.dismiss = function() {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();