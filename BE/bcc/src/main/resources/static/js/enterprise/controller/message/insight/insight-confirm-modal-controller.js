(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('InsightConfirmModalController',
        ['$modalInstance', '$window', '$modal', 'errorHandler', 'enterpriseSnsDraftResource', 'snsPostReportId', 'imageArray', 'isUpdate', 'reportDetail',
            function ($modalInstance, $window, $modal, errorHandler, enterpriseSnsDraftResource, snsPostReportId, imageArray, isUpdate, reportDetail) {
                var ctrl = this;
                ctrl.snsPostReportId = snsPostReportId;

                ctrl.changePage = function (path) {
                    $window.location = path;
                };

                ctrl.saveInsight = function() {
                    enterpriseSnsDraftResource.saveReportInsight({snsPostReportId, jobId: reportDetail.jobId, modelId: reportDetail.modelId, imageArray, isUpdate}, function(data){
                        $modalInstance.close();
                        $window.history.back();
                    }, function(err){
                        errorHandler.handle(err);
                        $modalInstance.dismiss();
                    });
                };

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
                
                ctrl.goBack = function () {
                    $modalInstance.dismiss();
                    ctrl.changePage('/enterprise/message-client/report')
                }
            }
        ]);
})();