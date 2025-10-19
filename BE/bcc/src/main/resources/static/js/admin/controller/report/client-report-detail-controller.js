(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientReportDetailController',
        ['$modalInstance', 'errorHandler', '$modal', 'bootstrapModal', '$window', 'report', 'reportResource',
            function($modalInstance, errorHandler, $modal, bootstrapModal, $window, report, reportResource) {
                var ctrl = this;
                ctrl.report = report.report;
                ctrl.role = report.adminRole;

                ctrl.reportStatusValue = {
                    1 : "参加",
                    2 : "不参加"
                }
                
                ctrl.edit = function (report) {
                    reportResource.editClientReport(report,function(data){
                        bootstrapModal.alert('完了報告が更新されました').result.then(function () {
                            $window.location.reload();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                }

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();