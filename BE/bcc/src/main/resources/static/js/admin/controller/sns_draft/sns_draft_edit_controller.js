(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('DraftEditController',
        ['$modalInstance', 'bootstrapModal', '$modal','$window','draft', 'snsDraftResource','$scope', 'hourValue', 'minValueShort', '$timeout',
            function ($modalInstance, bootstrapModal, $modal, $window, draft ,snsDraftResource, $scope, hourValue, minValueShort, $timeout) {
                var ctrl = this;
                ctrl.draft = draft;
                ctrl.hour = hourValue;
                ctrl.min = minValueShort;
                ctrl.nowDate = new Date();
                ctrl.nowDate.setHours(0, 0, 0, 0);
                ctrl.validToSave = true;

                ctrl.draft.status = draft.status.toString();

                ctrl.convertHTML = function (value) {
                    if(value) {
                        return value.replace(/</g, '&lt;').replace(/>/g, '&gt;')
                    }
                }

                if(ctrl.draft.requestStartTime) {
                    // Date型の日時を日付・時・分に分解
                    var requestStartTime = dateGet(ctrl.draft.requestStartTime);
                    ctrl.requestStartDate = new Date(requestStartTime.date);
                    ctrl.requestStartTimeHour = String(requestStartTime.hour);
                    ctrl.requestStartTimeMin = String(requestStartTime.min/5);
                } else {
                    ctrl.requestStartTimeHour = ctrl.hour[0];
                    ctrl.requestStartTimeMin = String(0);
                }

                if (ctrl.draft.requestEndTime) {
                    var requestEndTime = dateGet(ctrl.draft.requestEndTime);
                    ctrl.requestEndDate = new Date(requestEndTime.date);
                    ctrl.requestEndTimeHour = String(requestEndTime.hour);
                    ctrl.requestEndTimeMin = String(requestEndTime.min/5);
                } else {
                    ctrl.requestEndTimeHour = ctrl.hour[0];
                    ctrl.requestEndTimeMin = String(0);
                }

                $scope.$watchGroup(['ctrl.requestStartDate', 'ctrl.requestEndDate', 'ctrl.requestStartTimeHour', 'ctrl.requestStartTimeMin', 'ctrl.requestEndTimeHour', 'ctrl.requestEndTimeMin'], function (data) {

                    let startDateTime = dateSet(ctrl.requestStartDate, ctrl.requestStartTimeHour, ctrl.requestStartTimeMin * 5);
                    let endDateTime = dateSet(ctrl.requestEndDate, ctrl.requestEndTimeHour, ctrl.requestEndTimeMin * 5);

                    ctrl.validToSave = endDateTime >= startDateTime && ctrl.requestStartDate >= ctrl.nowDate;
                })

                function dateGet(ori){
                    // Date型の値を日付・時・分に分解する
                    if(ori){
                        var dateData = new Date(ori);
                        return {
                            date: dateData.getFullYear() + "/" + (dateData.getMonth() + 1) + "/" + dateData.getDate(),
                            hour:  dateData.getHours(),
                            min: dateData.getMinutes()
                        };
                    }
                }

                function dateSet(date,hour,min){
                    // 日付・時・分をひとつのDate型の値に纏める
                    if(!date) return null;
                    return moment(Date.parse(date) + (parseInt(hour, 10) * 3600000) + (parseInt(min, 10) * 60000))._d;
                }

                //クライアント削除
                ctrl.updateEditRequest = function() {
                    // Set date from date and time

                    var request = {
                        draftId: ctrl.draft.id,
                        editRequest: ctrl.draft.editRequest,
                        status: parseInt(ctrl.draft.status),
                        requestStartTime: dateSet(ctrl.requestStartDate, ctrl.requestStartTimeHour, ctrl.requestStartTimeMin * 5),
                        requestEndTime: dateSet(ctrl.requestEndDate, ctrl.requestEndTimeHour, ctrl.requestEndTimeMin * 5)
                    }
                    snsDraftResource.updateEditRequestAndStt(request,
                        function (data) {
                        $window.location.reload();
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                };

                ctrl.datePicker = function ($event, openFlag) {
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
        ]);
})();
