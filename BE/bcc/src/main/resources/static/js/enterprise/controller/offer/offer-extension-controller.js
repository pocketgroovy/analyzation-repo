(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobExtensionController',
        ['$scope', '$modalInstance', 'jobResource', 'draftJobResource', 'errorHandler', '$timeout', 'bootstrapModal', 'prefectureValue', 'job', 'hourValue', 'minValue', 'appearanceFeeValue', '$q', '$window', '$modal','$rootScope',
        function($scope, $modalInstance, jobResource, draftJobResource, errorHandler, $timeout, bootstrapModal, prefectureValue, job, hourValue, minValue, appearanceFeeValue, $q, $window, $modal, $rootScope) {
            var ctrl = this;

            ctrl.nowDate = new Date();
            ctrl.yesterdayDate = moment(ctrl.nowDate - 86400000);

            // job-detail-controllerから受け渡し
            ctrl.job = job.job;

            ctrl.maxDateRecruit = new Date(ctrl.job.workStartDatetime);
            ctrl.maxDateRecruit = ctrl.maxDateRecruit.setDate(ctrl.maxDateRecruit.getDate() - 1);

            $scope.$watchGroup(["ctrl.selectionAnnouncementDate", "ctrl.job.workStartDatetime", "ctrl.job.recruitmentEndDatetime"], function () {
                var tempDateRecruitEndDate = new Date(ctrl.job.recruitmentEndDatetime);
                tempDateRecruitEndDate.setHours(0);
                tempDateRecruitEndDate.setMinutes(0);
                if (ctrl.selectionAnnouncementDate < tempDateRecruitEndDate) {
                    ctrl.checkSelectionAnnouncementDateForRecruitmentEndDate = true;
                } else {
                    ctrl.checkSelectionAnnouncementDateForRecruitmentEndDate = false;
                }

                var tempDate = new Date(ctrl.job.workStartDatetime);
                tempDate.setHours(0);
                tempDate.setMinutes(0);
                if (ctrl.selectionAnnouncementDate >= tempDate) {
                    ctrl.checkSelectionAnnouncementDateForWorkStartDate = true;
                } else {
                    ctrl.checkSelectionAnnouncementDateForWorkStartDate = false;
                }
            })

            ctrl.formValidate = function(validate,mainImg){
            	if(!validate && !mainImg){
            		return false;
            	}else{
            		return true;
            	}
            }
            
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

            /* *****************************************
            ctrl.jobの中身を表示前に修正する
            ***************************************** */
            if(ctrl.job != null) {
                //都道府県IDを分割
                if(ctrl.job.workPrefectureId){
                    var prefTempInit = true;
                    var workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
                    for(var i = 1;i <= 47;i++){
                        ctrl.job["workPrefectureId" + i] = parseInt(workPrefectureIdArr[i - 1]) ? true : false;
                        if(prefTempInit) prefTempInit = ctrl.job["workPrefectureId" + i]; // trueなら上書き、falseならそのまま。47個全てcheckしてtrueなら全国もtrue
                    }
                    ctrl.job["workPrefectureId0"] = prefTempInit;
                }
                
                if(ctrl.job.recruitmentStartDatetime){
                // Date型の日時を日付・時・分に分解
                var recruitmentStartDatetime = dateGet(ctrl.job.recruitmentStartDatetime);
                ctrl.recruitmentStartDate = new Date(recruitmentStartDatetime.date);
                ctrl.recruitmentStartTimeHour = String(recruitmentStartDatetime.hour);
                ctrl.recruitmentStartTimeMin = String(recruitmentStartDatetime.min);

                console.log(typeof recruitmentStartDatetime.date);
                console.log(typeof recruitmentStartDatetime.hour);
                }

                if(ctrl.job.recruitmentEndDatetime){
                var recruitmentEndDatetime = dateGet(ctrl.job.recruitmentEndDatetime);
                ctrl.recruitmentEndDate = new Date(recruitmentEndDatetime.date);
                ctrl.recruitmentEndTimeHour = String(recruitmentEndDatetime.hour);
                ctrl.recruitmentEndTimeMin = String(recruitmentEndDatetime.min);
                }

                var workStartDatetime = dateGet(ctrl.job.workStartDatetime);
                if(workStartDatetime){
                    ctrl.workStartDate = new Date(workStartDatetime.date);
                    ctrl.workStartTimeHour = String(workStartDatetime.hour);
                    ctrl.workStartTimeMin = String(workStartDatetime.min);
                }

                var workEndDatetime = dateGet(ctrl.job.workEndDatetime);
                if(workEndDatetime){
                    ctrl.workEndDate = new Date(workEndDatetime.date);
                    ctrl.workEndTimeHour = String(workEndDatetime.hour);
                    ctrl.workEndTimeMin = String(workEndDatetime.min);
                }

                var workMeetingDatetime = dateGet(ctrl.job.workMeetingDatetime);
                if(workMeetingDatetime){
                    ctrl.workMeetingDate = new Date(workMeetingDatetime.date);
                    ctrl.workMeetingTimeHour = String(workMeetingDatetime.hour);
                    ctrl.workMeetingTimeMin = String(workMeetingDatetime.min);
                }

                if(ctrl.job.selectionAnnouncement){
                var selectionAnnouncement = dateGet(ctrl.job.selectionAnnouncement);
                ctrl.selectionAnnouncementDate = new Date(selectionAnnouncement.date);
                }

                // 年齢に「0」が渡ってきている場合はｎｕｌｌとみなす
                if(!ctrl.job.recruitmentAgeMax){
                    ctrl.job.recruitmentAgeMax = null;
                }
                if(!ctrl.job.recruitmentAgeMin){
                    ctrl.job.recruitmentAgeMin = null;
                }
            }

            // js/client/value/配下のJSから取得
            ctrl.appearanceFee = appearanceFeeValue;
            ctrl.prefecture = prefectureValue;
            ctrl.hour = hourValue;
            ctrl.min = minValue;

            // 保存
            ctrl.save = function() {

            	// 募集開始日時・終了日時の値修正
                if(!ctrl.recruitmentStartTimeHour){
                    ctrl.recruitmentStartTimeHour = 0;
                }
                if(!ctrl.recruitmentStartTimeMin){
                    ctrl.recruitmentStartTimeMin = 0;
                }
                if(!ctrl.recruitmentEndTimeHour){
                    ctrl.recruitmentEndTimeHour = 23;
                }
                if(!ctrl.recruitmentEndTimeMin){
                    ctrl.recruitmentEndTimeMin = 59;
                }
                ["ctrl.recruitmentStartTimeHour", "ctrl.recruitmentStartTimeMin",
                 "ctrl.recruitmentEndTimeHour", "ctrl.recruitmentEndTimeMin",
                 "ctrl.workStartTimeHour", "ctrl.workStartTimeMin",
                 "ctrl.workEndTimeHour", "ctrl.workEndTimeMin",
                 "ctrl.workMeetingTimeHour", "ctrl.workMeetingTimeMin",
                 "ctrl.auditionTimeHour", "ctrl.auditionTimeMin",
                 ].forEach(function (time) {
                    if(time && time != "null"){
                        time = parseInt(time, 10);
                    }else{
                        time = null;
                    }
                });

                // 日付・時・分を一つのDate型の値にそれぞれ纏める
                ctrl.job.recruitmentStartDatetime = dateSet(ctrl.recruitmentStartDate, ctrl.recruitmentStartTimeHour, ctrl.recruitmentStartTimeMin);
                ctrl.job.recruitmentEndDatetime = dateSet(ctrl.recruitmentEndDate, ctrl.recruitmentEndTimeHour, ctrl.recruitmentEndTimeMin);
                ctrl.job.workStartDatetime = dateSet(ctrl.workStartDate, ctrl.workStartTimeHour, ctrl.workStartTimeMin);
                ctrl.job.workEndDatetime = dateSet(ctrl.workEndDate, ctrl.workEndTimeHour, ctrl.workEndTimeMin);
                ctrl.job.workMeetingDatetime = dateSet(ctrl.workMeetingDate, ctrl.workMeetingTimeHour, ctrl.workMeetingTimeMin);
                ctrl.job.selectionAnnouncement = dateSet(ctrl.selectionAnnouncementDate, 0, 0);

                // 文字列を数値に変換
                ["ctrl.job.transportationFeeType", "ctrl.job.applicantCount", "ctrl.job.recruitmentAgeMin", "ctrl.job.recruitmentAgeMax", "ctrl.job.appearanceFee", "ctrl.job.transportationFee"].forEach(function (propData) {
                    if(propData && propData != "null"){
                        propData = parseInt(propData, 10);
                    }else{
                        propData = null;
                    }
                });

                // 都道府県を文字列に変換
                ctrl.job.workPrefectureId = "";
                for(var i = 1;i <= 47;i++){
                    if(i != 1){
                        ctrl.job.workPrefectureId += ",";
                    }
                    ctrl.job.workPrefectureId += ctrl.job["workPrefectureId" + i] ? 1 : 0;
                    delete ctrl.job["workPrefectureId" + i];
                }
                console.log(ctrl.job.workPrefectureId);

                // 年齢の下限と上限が逆に入力されていた場合は修正する
                if((ctrl.job.recruitmentAgeMax <= ctrl.job.recruitmentAgeMin) && ctrl.job.recruitmentAgeMax && ctrl.job.recruitmentAgeMin){
                    var tmp = ctrl.job.recruitmentAgeMin;
                    ctrl.job.recruitmentAgeMin = ctrl.job.recruitmentAgeMax;
                    ctrl.job.recruitmentAgeMax = tmp;
                }else if(!ctrl.job.recruitmentAgeMax){
                    ctrl.job.recruitmentAgeMax = null;
                }else if(!ctrl.job.recruitmentAgeMin){
                    ctrl.job.recruitmentAgeMin = null;
                }
                
                jobResource.extension({job: ctrl.job, id: ctrl.job.id}, function (data) {
                    bootstrapModal.alert('選考結果発表日が延長されました').result.then(function () {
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

            ctrl.datePicker = function($event, openFlag){
                // カレンダーUIの設定
                $event.preventDefault();
                $event.stopPropagation();
                $timeout(function () {
                    ctrl[openFlag] = !ctrl[openFlag];
                });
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
