(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('ReportForModelController',
        ['$scope', '$modal', '$modalInstance', 'job', 'modelReportResource',
            function ($scope, $modal, $modalInstance, job, modelReportResource,) {
                let ctrl = this;
                ctrl.job = job;
                var time = new Date();
                var year = time.getFullYear();
                var month = time.getMonth();
                var day = time.getDate();
                ctrl.operatedYear = year;
                ctrl.operatedMonth = month + 1;
                ctrl.operatedDay = day;
                ctrl.year = [];
                ctrl.month = [];
                ctrl.day = [];
                ctrl.NowYear = year;

                for(var y = year; y >= 1900; y--){
                    ctrl.year.push(y);
                }
                for(var m = 1; m <= 12; m++){
                    ctrl.month.push(m);
                }
                for(var d = 1; d <= 31; d++){
                    ctrl.day.push(d);
                }

                ctrl.reportPost = function(report){
                    if (report !== 'undefined' && report instanceof Object && 'evaluation' in report) {
                        var dateString = ctrl.operatedYear + "-" + (ctrl.operatedMonth < 10 ? '0' + ctrl.operatedMonth : ctrl.operatedMonth) + "-" + (ctrl.operatedDay < 10 ? '0' + ctrl.operatedDay : ctrl.operatedDay);
                        report.operatedDatetime = dateString;
                        report.modelId = ctrl.job.modelId;
                        if(ctrl.job)report.jobId = ctrl.job.jobToken;
                    } else {
                        ctrl.hasError = true;
                        var elem = document.getElementById("star");
                        elem.setAttribute("style", "border:solid 1px red;");
                        return false;
                    }

                    modelReportResource.save(report, function (data) {
                        var $modalInstance = $modal.open({
                            templateUrl: 'modal_alert_for_model',
                            controller: 'AlertForModelController as ctrl',
                            size: 'max780',
                            backdrop: 'static'
                        });
                        //Hblab 20210121 Reload page according to previous search terms
                        $modalInstance.result.then(function () {
                        }, function () {
                            return true;
                        });
                    }, function (err) {
                        errorHandler.castUiHandle(err);
                        console.log(err);
                    });
                }
            }
        ]);
})();
