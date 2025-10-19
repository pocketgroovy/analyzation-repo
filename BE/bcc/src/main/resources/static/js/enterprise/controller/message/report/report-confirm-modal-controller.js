(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ReportConfirmModalController',
        ['$modalInstance', '$window', '$modal', 'errorHandler', 'snsPostReportId', 'postUrl', 'imageReport', 'enterpriseSnsDraftResource',
            function ($modalInstance, $window, $modal, errorHandler, snsPostReportId, postUrl, imageReport, enterpriseSnsDraftResource) {
                var ctrl = this;
                ctrl.snsPostReportId = snsPostReportId;
                ctrl.postUrl = postUrl;
                ctrl.imageReport = imageReport;

                ctrl.changePage = function (path) {
                    $window.location = path;
                };

                ctrl.registerReport = function() {
                    enterpriseSnsDraftResource.registerReport({snsPostReportId: ctrl.snsPostReportId, postUrl: ctrl.postUrl, imageReport: ctrl.imageReport}, function (data) {
                        $modalInstance.dismiss();
                        $modal.open({
                            templateUrl: 'modal_finish',
                            controller: 'ReportConfirmModalController as ctrl',
                            size: 'lg',
                            backdrop: 'static',
                            resolve: {
                                snsPostReportId : function () {
                                    return  angular.copy(ctrl.snsPostReportId)
                                },
                                postUrl : function () {
                                    return  angular.copy(ctrl.postUrl)
                                },
                                imageReport : function () {
                                    return  ctrl.imageReport
                                }
                            }
                        });
                    }, function (err) {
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