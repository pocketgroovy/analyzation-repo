(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CastReportDetailController',
        ['$modalInstance', 'errorHandler', '$modal', 'reportResource', 'bootstrapModal', '$window', 'report', '$timeout',
        function($modalInstance, errorHandler, $modal, reportResource, bootstrapModal, $window, report, $timeout) {
            var ctrl = this;
            ctrl.report = report.report;
            ctrl.role = report.adminRole;

            ctrl.edit = function (report) {
                console.log(report);
                reportResource.editCastReport(report,function(data){
                    bootstrapModal.alert('完了報告が更新されました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            ctrl.datePicker = function($event, openFlag){
                // カレンダーUIの設定
                $event.preventDefault();
                $event.stopPropagation();
                $timeout(function () {
                    ctrl[openFlag] = !ctrl[openFlag];
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ])
    .config(["datepickerConfig", "datepickerPopupConfig", function(datepickerConfig, datepickerPopupConfig) {
        // カレンダーUIの設定
        angular.extend(datepickerConfig, {
            showWeeks: false,
            formatDay: 'd'
        });

        angular.extend(datepickerPopupConfig, {
            currentText: '今日',
            clearText: 'クリア',
            closeText: '閉じる'
        });
    }]);
})();