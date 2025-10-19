(function () {
    'use strict';

    var app = angular.module('BijinApp');
    //HBLAB 20210311 Add variables of alliance resources
    app.controller('JobTemplateEditController',
        ['$scope', '$modalInstance', 'jobTemplateResource', 'errorHandler', '$timeout', 'bootstrapModal', 'prefectureValue', 'hourValue', 'minValueShort', '$q', '$window', '$modal', '$rootScope', 'informationPlaceValue', 'recommendLevelValue', 'jobTemplate','allianceDomains','listOfferType',
            function ($scope, $modalInstance, jobTemplateResource, errorHandler, $timeout, bootstrapModal, prefectureValue, hourValue, minValueShort, $q, $window, $modal, $rootScope, informationPlaceValue, recommendLevelValue, jobTemplate, allianceDomains,listOfferType) {
                var ctrl = this;
                ctrl.template = jobTemplate;
                //HBLAB 20210311 Add default values
                ctrl.alliances = [];
                ctrl.template.ccTemplateCheck = ctrl.template.ccJobTemplateStatus? 1 : 0;
                ctrl.template.checkedAllianceIds = [];
                ctrl.ccTemplateChecked = ctrl.template.ccJobTemplateStatus;
                if (ctrl.template.allianceIds.length > 0) {
                    ctrl.template.allianceIds.forEach(function (allianceData) {
                        ctrl.template.checkedAllianceIds.push(allianceData.allianceId)
                    })
                }
                ctrl.offerTypes = listOfferType;

                allianceDomains.query( function (data){
                    ctrl.alliances = data;
                    ctrl.alliances.forEach(function (alliance) {
                        alliance.status = !!ctrl.template.checkedAllianceIds.includes(alliance.id);
                    });
                });
                //HBLAB 20210311 End

                ctrl.nowDate = new Date();
                ctrl.yesterdayDate = moment(ctrl.nowDate - 86400000);

                // job-detail-controllerから受け渡し
                ctrl.informationPlaceValue = informationPlaceValue;

                // js/client/value/配下のJSから取得
                ctrl.prefecture = prefectureValue;
                ctrl.hour = hourValue;
                ctrl.min = minValueShort;

                //時間入力項目の初期値を設定
                ctrl.workStartTimeHour = '0';
                ctrl.workStartTimeMin = '0';
                ctrl.workEndTimeHour = '0';
                ctrl.workEndTimeMin = '0';
                ctrl.workMeetingTimeHour = '0';
                ctrl.workMeetingTimeMin = '0';
                ctrl.recruitmentStartTimeHour = '0';
                ctrl.recruitmentStartTimeMin = '0';
                ctrl.recruitmentEndTimeHour = '0';
                ctrl.recruitmentEndTimeMin = '0';

                function dateGet(ori) {
                    // Date型の値を日付・時・分に分解する
                    if (ori) {
                        var dateData = new Date(ori);
                        return {
                            date: dateData.getFullYear() + "/" + (dateData.getMonth() + 1) + "/" + dateData.getDate(),
                            hour: dateData.getHours(),
                            min: dateData.getMinutes()
                        };
                    }
                }

                function dateSet(date, hour, min) {
                    // 日付・時・分をひとつのDate型の値に纏める
                    if (!date) return null;
                    return moment(Date.parse(date) + (parseInt(hour, 10) * 3600000) + (parseInt(min, 10) * 60000))._d;
                }

                //掲載場所
                ctrl.isMatchInformationPlace = function (checkValue, key) {
                    var ary = checkValue.split(',');
                    return _.contains(ary, key);
                }

                // 競合排他　チェックボックス
                ctrl.acceptSuggestionSelectOn = function () {
                    if (ctrl.acceptSuggestionOn) {
                        ctrl.acceptSuggestionOff = false;
                        ctrl.template.acceptsSuggestions = true;
                    }
                }
                ctrl.acceptSuggestionSelectOff = function () {
                    if (ctrl.acceptSuggestionOff) {
                        ctrl.acceptSuggestionOn = false;
                        ctrl.template.acceptsSuggestions = false;
                    }
                }

                // 掲載場所　チェックボックス
                ctrl.informationPlaceSelect = function () {
                    ctrl.informationPlaceOn = true;
                }

                // snsについて　チェックボックス
                ctrl.snsUsageSelectOn = function () {
                    if (ctrl.snsUsageOn) {
                        ctrl.snsUsageOff = false;
                        ctrl.template.snsUsage = true;
                    }
                }
                ctrl.snsUsageSelectOff = function () {
                    if (ctrl.snsUsageOff) {
                        ctrl.snsUsageOn = false;
                        ctrl.template.snsUsage = false;
                    }
                }

                // 著作物の利用期間　無期限　チェックボックス
                ctrl.imageUsageNoLimitSelectOn = function () {
                    if (ctrl.imageUsageNoLimitOn == true) {
                        ctrl.template.imageUsageNoLimit = true;
                        ctrl.template.imageUsageStart = "";
                        ctrl.template.imageUsageEnd = "";
                    } else {
                        ctrl.template.imageUsageNoLimit = false;
                    }
                }

                ctrl.imageUsageStartOn = function () {
                    if (ctrl.template.imageUsageStart) {
                        ctrl.imageUsageNoLimitOn = false;
                        ctrl.template.imageUsageNoLimit = false;
                    } else {
                        if (ctrl.template.imageUsageEnd) {
                            ctrl.imageUsageNoLimitOn = false;
                            ctrl.template.imageUsageNoLimit = false;
                        }
                    }
                }

                if (ctrl.template != null) {

                    //都道府県IDを分割
                    if (ctrl.template.workPrefectureId) {
                        var prefTempInit = true;
                        var workPrefectureIdArr = ctrl.template.workPrefectureId.split(",");
                        for (var i = 1; i <= 47; i++) {
                            ctrl.template["workPrefectureId" + i] = parseInt(workPrefectureIdArr[i - 1]) ? true : false;
                            if (prefTempInit) prefTempInit = ctrl.template["workPrefectureId" + i]; // trueなら上書き、falseならそのまま。47個全てcheckしてtrueなら全国もtrue
                        }
                        ctrl.template["workPrefectureId0"] = prefTempInit;
                    }

                    if (ctrl.template.recruitmentStartDatetime) {
                        var recruitmentStartDatetime = dateGet(ctrl.template.recruitmentStartDatetime);
                        ctrl.recruitmentStartDate = new Date(recruitmentStartDatetime.date);
                        ctrl.recruitmentStartTimeHour = String(recruitmentStartDatetime.hour);
                        ctrl.recruitmentStartTimeMin = String(recruitmentStartDatetime.min / 5);
                    }

                    if (ctrl.template.recruitmentEndDatetime) {
                        var recruitmentEndDatetime = dateGet(ctrl.template.recruitmentEndDatetime);
                        ctrl.recruitmentEndDate = new Date(recruitmentEndDatetime.date);
                        ctrl.recruitmentEndTimeHour = String(recruitmentEndDatetime.hour);
                        ctrl.recruitmentEndTimeMin = String(recruitmentEndDatetime.min / 5);
                    }

                    if (ctrl.template.workStartDatetime) {
                        var workStartDatetime = dateGet(ctrl.template.workStartDatetime);
                        if (workStartDatetime) {
                            ctrl.workStartDate = new Date(workStartDatetime.date);
                            ctrl.workStartTimeHour = String(workStartDatetime.hour);
                            ctrl.workStartTimeMin = String(workStartDatetime.min / 5);
                        }
                    }

                    if (ctrl.template.workEndDatetime) {
                        var workEndDatetime = dateGet(ctrl.template.workEndDatetime);
                        if (workEndDatetime) {
                            ctrl.workEndDate = new Date(workEndDatetime.date);
                            ctrl.workEndTimeHour = String(workEndDatetime.hour);
                            ctrl.workEndTimeMin = String(workEndDatetime.min / 5);
                        }
                    }

                    if (ctrl.template.workMeetingDatetime) {
                        var workMeetingDatetime = dateGet(ctrl.template.workMeetingDatetime);
                        if (workMeetingDatetime) {
                            ctrl.workMeetingDate = new Date(workMeetingDatetime.date);
                            ctrl.workMeetingTimeHour = String(workMeetingDatetime.hour);
                            ctrl.workMeetingTimeMin = String(workMeetingDatetime.min / 5);
                        }
                    }

                    if (ctrl.template.selectionAnnouncement) {
                        var selectionAnnouncement = dateGet(ctrl.template.selectionAnnouncement);
                        if (selectionAnnouncement) {
                            ctrl.selectionAnnouncementDate = new Date(selectionAnnouncement.date);
                        }
                    }

                    // 年齢に「0」が渡ってきている場合はnullとみなす
                    if (!ctrl.template.recruitmentAgeMax) {
                        ctrl.template.recruitmentAgeMax = null;
                    }
                    if (!ctrl.template.recruitmentAgeMin) {
                        ctrl.template.recruitmentAgeMin = null;
                    }

                    //========== 契約に関する詳細 =========//

                    if (ctrl.template.imageUsageStart) {
                        // Date型の日時を日付・時・分に分解
                        var imageUsageStart = dateGet(ctrl.template.imageUsageStart);
                        ctrl.template.imageUsageStart = new Date(imageUsageStart.date);
                    }
                    if (ctrl.template.imageUsageEnd) {
                        // Date型の日時を日付・時・分に分解
                        var imageUsageEnd = dateGet(ctrl.template.imageUsageEnd);
                        ctrl.imageUsageEnd = new Date(imageUsageEnd.date);
                    }

                    //肖像利用権無期限
                    if (ctrl.template.imageUsageNoLimit ==  1) {
                        ctrl.imageUsageNoLimitOn = true;
                    }

                    //競合排他
                    if (ctrl.template.acceptsSuggestions) {
                        ctrl.acceptSuggestionOn = true;
                    } else {
                        ctrl.acceptSuggestionOff = true;
                    }

                    //SNSについて
                    if (ctrl.template.snsUsage) {
                        ctrl.snsUsageOn = true;
                    } else {
                        ctrl.snsUsageOff = true;
                    }

                    // 【依頼主で用意するもの】をテキストから配列へ変換
                    if (ctrl.template.clientPreparation != null) {
                        var tmpPreparationList = [];
                        var tmpPreparation = ctrl.template.clientPreparation.split(',');
                        for (var i = 0; i < tmpPreparation.length; i++) {
                            tmpPreparationList.push((tmpPreparation[i] == 1 ? true : false));
                        }
                        ctrl.template.clientPreparation = tmpPreparationList;
                    } else {
                        // 何も設定されていない場合
                        ctrl.template.clientPreparation = [false, false, false, false, false, false, false, false, false];
                    }

                }

                // 稼働開始日を設定すると、稼働終了日と集合時間が自動で入力される（まだ入力されていない場合のみ）
                ctrl.workDateAutoInput = function () {
                    if (!ctrl.workEndDate) {
                        ctrl.workEndDate = ctrl.workStartDate;
                    }
                    if (!ctrl.workMeetingDate) {
                        ctrl.workMeetingDate = ctrl.workStartDate;
                    }
                }

                //ラジオボタン用チェックを入れるべきか判定
                ctrl.isMatch = function (checkValue, key) {
                    return angular.equals(checkValue, key)
                }

                //依頼主で用意するもの
                // 【依頼主で用意するもの】をテキストから配列へ変換
                ctrl.clientPreparation = function (value) {
                    if (value != void 0 && value != null && (typeof (value) == "string" || value instanceof String)) {
                        var tmpPreparationList = [];
                        var tmpPreparation = value.split(',');
                        for (var i = 0; i < tmpPreparation.length; i++) {
                            tmpPreparationList.push((tmpPreparation[i] == 1 ? true : false));
                        }
                        ctrl.template.clientPreparation = tmpPreparationList;
                    } else {
                        // 何も設定されていない場合
                        ctrl.template.clientPreparation = [false, false, false, false, false, false, false, false, false];
                    }
                }

                /**
                 * 保存
                 */

                ctrl.save = function () {

                    // 文字列を数値に変換
                    ["ctrl.recruitmentStartTimeHour", "ctrl.recruitmentStartTimeMin",
                        "ctrl.recruitmentEndTimeHour", "ctrl.recruitmentEndTimeMin",
                        "ctrl.workStartTimeHour", "ctrl.workStartTimeMin",
                        "ctrl.workEndTimeHour", "ctrl.workEndTimeMin",
                        "ctrl.workMeetingTimeHour", "ctrl.workMeetingTimeMin",
                        "ctrl.template.copyrightedMatterialLimit"
                    ].forEach(function (propData) {
                        if (propData && propData != "null") {
                            propData = parseInt(propData, 10);
                        } else {
                            propData = null;
                        }
                    });

                    // 日付・時・分を一つのDate型の値にそれぞれ纏める
                    ctrl.template.recruitmentStartDatetime = dateSet(ctrl.recruitmentStartDate, ctrl.recruitmentStartTimeHour, ctrl.min[ctrl.recruitmentStartTimeMin]);
                    ctrl.template.recruitmentEndDatetime = dateSet(ctrl.recruitmentEndDate, ctrl.recruitmentEndTimeHour, ctrl.min[ctrl.recruitmentEndTimeMin]);
                    ctrl.template.workStartDatetime = dateSet(ctrl.workStartDate, ctrl.workStartTimeHour, ctrl.min[ctrl.workStartTimeMin]);
                    ctrl.template.workEndDatetime = dateSet(ctrl.workEndDate, ctrl.workEndTimeHour, ctrl.min[ctrl.workEndTimeMin]);
                    ctrl.template.workMeetingDatetime = dateSet(ctrl.workMeetingDate, ctrl.workMeetingTimeHour, ctrl.min[ctrl.workMeetingTimeMin]);
                    ctrl.template.selectionAnnouncement = dateSet(ctrl.selectionAnnouncementDate, 0, 0);

                    // 文字列を数値に変換
                    ["ctrl.template.applicantCount", "ctrl.template.recruitmentAgeMin", "ctrl.template.recruitmentAgeMax", "ctrl.template.appearanceFee"].forEach(function (propData) {
                        if (propData && propData != "null") {
                            propData = parseInt(propData, 10);
                        } else {
                            propData = null;
                        }
                    });

                    // 都道府県を文字列に変換
                    ctrl.template.workPrefectureId = "";
                    for (var i = 1; i <= 47; i++) {
                        if (i != 1) {
                            ctrl.template.workPrefectureId += ",";
                        }
                        ctrl.template.workPrefectureId += ctrl.template["workPrefectureId" + i] ? 1 : 0;
                        delete ctrl.template["workPrefectureId" + i];
                    }

                    // 年齢の下限と上限が逆に入力されていた場合は修正する
                    if ((ctrl.template.recruitmentAgeMax <= ctrl.template.recruitmentAgeMin) && ctrl.template.recruitmentAgeMax && ctrl.template.recruitmentAgeMin) {
                        var tmp = ctrl.template.recruitmentAgeMin;
                        ctrl.template.recruitmentAgeMin = ctrl.template.recruitmentAgeMax;
                        ctrl.template.recruitmentAgeMax = tmp;
                    } else if (!ctrl.template.recruitmentAgeMax) {
                        ctrl.template.recruitmentAgeMax = null;
                    } else if (!ctrl.template.recruitmentAgeMin) {
                        ctrl.template.recruitmentAgeMin = null;
                    }

                    //活動実績のチェックボックスの値を格納
                    var informationPlaceArr = [];
                    for (var key in ctrl.informationPlace) {
                        if (ctrl.informationPlace[key]) informationPlaceArr.push(ctrl.informationPlaceValue[key]);
                    }
                    ctrl.template.informationPlace = informationPlaceArr.join(',');

                    // 数値変換 (String > int);
                    ctrl.template.weatherCondition = parseInt(ctrl.template.weatherCondition, 10);
                    ctrl.template.snsPostCondition = parseInt(ctrl.template.snsPostCondition, 10);
                    ctrl.template.snsPostCount = parseInt(ctrl.template.snsPostCount, 10);
                    ctrl.template.snsUsage = parseInt(ctrl.template.snsUsage, 10);
                    ctrl.template.copyrightedMatterialLimit = parseInt(ctrl.template.copyrightedMatterialLimit, 10);
                    if (ctrl.template.copyrightedMatterialLimit == 0) {    //著作物の利用期間が無しの場合、期限を空falseにする
                        ctrl.template.imageUsageNoLimit = false;
                        ctrl.template.imageUsageStart = "";
                        ctrl.template.imageUsageEnd = "";
                    }
                    ctrl.template.acceptsSuggestions = parseInt(ctrl.template.acceptsSuggestions, 10);
                    ctrl.template.competitiveExclusionLimit = parseInt(ctrl.template.competitiveExclusionLimit, 10);
                    ctrl.template.imageUsageNoLimit = Number(ctrl.template.imageUsageNoLimit);
                    ctrl.template.competitiveExclusionLimit = parseInt(ctrl.template.competitiveExclusionLimit, 10);

                    // 【依頼主で用意するもの】を配列からカンマ区切りテキストに変換
                    var clientPreparationList = [];
                    if (ctrl.template.clientPreparation != null) {
                        for (var i = 0; i < ctrl.template.clientPreparation.length; i++) {
                            clientPreparationList.push(ctrl.template.clientPreparation[i] ? 1 : 0);
                        }
                        ctrl.template.clientPreparation = clientPreparationList.join(',');
                    }

                    jobTemplateResource.edit(ctrl.template, function (data) {
                        bootstrapModal.alert('オファーテンプレートが保存されました').result.then(function () {
                            $window.location.reload();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                }


                // 都道府県　全国を選択した場合
                ctrl.prefectureSelectAll = function (checked) {
                    if (checked) {
                        for (var i = 1; i <= 47; i++) {
                            ctrl.template["workPrefectureId" + i] = true;
                        }
                    } else {
                        for (var i = 1; i <= 47; i++) {
                            ctrl.template["workPrefectureId" + i] = false;
                        }
                    }
                }
                // 都道府県　全国以外を選択した場合
                ctrl.prefectureSelect = function () {
                    var prefTemp = ctrl.template["workPrefectureId1"];
                    for (var i = 2; i <= 47; i++) {
                        if (ctrl.template["workPrefectureId" + i] != prefTemp) {
                            ctrl.template["workPrefectureId0"] = false;
                            return false;
                        }
                    }
                    if (prefTemp) {
                        ctrl.template["workPrefectureId0"] = true;
                    } else {
                        ctrl.template["workPrefectureId0"] = false;
                    }
                }

                ctrl.toggleAllProduction = function () {
                    if (ctrl.productionall.checked) {
                        // allにチェックする
                        ctrl.productionList.forEach(function (production) {
                            production.checked = true;
                        })
                    } else {
                        // allからチェック外す
                        ctrl.productionList.forEach(function (production) {
                            production.checked = false;
                        })
                    }
                }

                ctrl.delete = function () {
                    jobTemplateResource.delete({id : ctrl.template.id}, function (data) {
                        bootstrapModal.alert('案件テンプレートが削除されました').result.then(function () {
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

                //HBLAB 20210311 Add functions when check and uncheck the checkboxes
                ctrl.changeShowEnvironmentCC = function () {
                    if (ctrl.template.ccTemplateCheck == 0) {
                        ctrl.template.ccTemplateCheck = 1;
                        ctrl.ccTemplateChecked = true;
                    } else {
                        ctrl.template.ccTemplateCheck = 0;
                        ctrl.ccTemplateChecked = false;
                    }
                };

                ctrl.changeShowEnvironment = function (alliance) {
                    if (!ctrl.template.checkedAllianceIds.includes(alliance.id)) {
                        ctrl.template.checkedAllianceIds.push(alliance.id);
                        alliance.status = true;
                    } else {
                        ctrl.template.checkedAllianceIds.splice(ctrl.template.checkedAllianceIds.indexOf(alliance.id),1);
                        alliance.status = false;
                    }
                    console.log(ctrl.template.checkedAllianceIds);
                }
                //HBLAB 20210311 End
    
            }
        ])
        .config(["datepickerConfig", "datepickerPopupConfig", function (datepickerConfig, datepickerPopupConfig) {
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
