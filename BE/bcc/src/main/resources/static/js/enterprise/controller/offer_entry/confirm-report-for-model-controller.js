(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('ConfirmReportForModelController',
        ['$modalInstance', 'report', 'jobName',
            function($modalInstance, report, jobName) {
                let ctrl = this;
                ctrl.report = report;
                ctrl.jobName = jobName;
                ctrl.closeModal = function () {
                    $modalInstance.dismiss();
                }

            }
        ]);
})();
