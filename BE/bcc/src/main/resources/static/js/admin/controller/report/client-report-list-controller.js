(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientReportListController',
        ['$modalInstance', 'errorHandler', '$modal', 'bootstrapModal', '$window', 'job', 'settlementOrderId', 'reportResource',
            function($modalInstance, errorHandler, $modal, bootstrapModal, $window, job, settlementOrderId, reportResource) {
                var ctrl = this;
                ctrl.job = job.job;
                ctrl.role = job.adminRole;
                ctrl.reportList;

                reportResource.getClientReportList({id: settlementOrderId}, function (data) {
                    ctrl.reportList = data;
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });

                // 詳細画面
                ctrl.openJobDetailModal = function (job) {
                    $modal.open({
                        templateUrl: 'job_detail_modal',
                        controller: 'JobDetailController as ctrl',
                        size: 'lg',
                        resolve: {
                            job : function () {
                                return angular.copy(job);
                            }
                        }
                    });
                };

                // クライアント評価詳細画面
                ctrl.openClientReportDetail = function(report) {
                    $modal.open({
                        templateUrl: 'client_report_detail_modal',
                        controller: 'ClientReportDetailController as ctrl',
                        size: 'lg',
                        resolve: {
                            report : function () {
                                return {
                                	report: angular.copy(report),
                                	adminRole: ctrl.role
                                }
                            }
                        }
                    });
                };

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();