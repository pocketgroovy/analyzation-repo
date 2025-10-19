(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobRegisterController',
        ['$scope', '$modalInstance', 'jobResource', 'jobNotPublicTagResource', 'errorHandler', '$timeout', 'bootstrapModal', 'prefectureValue', 'job', 'agency', 'production', 'hourValue', 'minValueShort', '$q', '$window', '$modal','$rootScope', 'informationPlaceValue', 'recommendLevelValue', 'adminOfferTypeValueResource', 'jobUtilService', 'inputValidator',
        function($scope, $modalInstance, jobResource, jobNotPublicTagResource, errorHandler, $timeout, bootstrapModal, prefectureValue, job, agency, production, hourValue, minValueShort, $q, $window, $modal, $rootScope, informationPlaceValue, recommendLevelValue, adminOfferTypeValueResource, jobUtilService, inputValidator) {
            var ctrl = this;
            

            ctrl.nowDate = new Date();
            ctrl.yesterdayDate = moment(ctrl.nowDate - 86400000);

            // job-detail-controllerから受け渡し
            ctrl.job = job.job;
            ctrl.newFlag = job.newFlag;
            ctrl.informationPlaceValue = informationPlaceValue;
            ctrl.radioItem = job.recommendLevel;

            // js/client/value/配下のJSから取得
            ctrl.prefecture = prefectureValue;
            ctrl.hour = hourValue;
            ctrl.min = minValueShort;

            ctrl.isValidGenreTagInput = true;

            // hblab add 01/04/2021
            var offerTypeValue = {};
            adminOfferTypeValueResource.query({}, function (response) {
                for(var i = 0 ; i < response.length ; i++){
                    offerTypeValue[response[i].value] = response[i].tagName;
                }
            });
            // end hblab add 01/04/2021

            ctrl.invalidClientId = false;
            ctrl.editClientId  = 100000;
            ctrl.customClientId = function () {
            ctrl.editClientId = ctrl.editClientId + ctrl.job.clientId;
                return "CC" + ctrl.editClientId.toString().replace(1,0);
            }
            ctrl.clientIdResult = ctrl.customClientId();

            ctrl.offerTypes = offerTypeValue;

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

            ctrl.transportationFeeType = {
                0 : "--",
                1 : "固定",
                2 : "実費支給"
                //3 : "その他"
            }
            
            ctrl.radioItem = recommendLevelValue;

            // 公開範囲
            ctrl.displayRange = {
            		'全キャスト': 0,
            		'所属コードなし': 1,
            		'制限する': 2
            };

            // set agency
            ctrl.agencyList = [];
            if (agency != null) {
				ctrl.agencyList = agency.map(function(obj) {
						return {code: obj[0], name: obj[1], checked: false};
				})
            }

            $scope.$watch('ctrl.job.snsUsage', function(data) {
                if(data == 2){
                    ctrl.job.snsPostCondition = 0;
                    ctrl.job.snsCheckOptionBeforePosting = 0;
                    ctrl.job.snsReport = 0;
                }
            })

            // set production
            ctrl.productionList = [];
            if (production != null) {
				ctrl.productionList = production.map(function(prod) {
					return {code: prod[0], name: prod[1], checked: false};
				});
            }

            jobNotPublicTagResource.findAllTagsByJobId({
                jobId: ctrl.job.id
            }, function (data) {
                ctrl.tagNotPublicList = data.toString();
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

            //掲載場所
            ctrl.isMatchInformationPlace = function(checkValue, key){
                var ary = checkValue.split(',');
                return _.contains(ary,key);
            }

            // 競合排他　チェックボックス
            ctrl.acceptSuggestionSelectOn = function(){
                if(ctrl.acceptSuggestionOn){
                    ctrl.acceptSuggestionOff = false;
                    ctrl.job.acceptsSuggestions = true;
                }
            }
            ctrl.acceptSuggestionSelectOff = function(){
                if(ctrl.acceptSuggestionOff){
                    ctrl.acceptSuggestionOn = false;
                    ctrl.job.acceptsSuggestions = false;
                }
            }

            // 掲載場所　チェックボックス
            ctrl.informationPlaceSelect = function(){
                ctrl.informationPlaceOn = true;
            }

            // snsについて　チェックボックス
            ctrl.snsUsageSelectOn = function(){
                if(ctrl.snsUsageOn){
                    ctrl.snsUsageOff = false;
                    ctrl.job.snsUsage = true;
                }
            }
            ctrl.snsUsageSelectOff = function(){
                if(ctrl.snsUsageOff){
                    ctrl.snsUsageOn = false;
                    ctrl.job.snsUsage = false;
                }
            }

            // 著作物の利用期間　無期限　チェックボックス
            ctrl.imageUsageNoLimitSelectOn = function(){
                if(ctrl.imageUsageNoLimitOn == true){
                    ctrl.job.imageUsageNoLimit = true;
                    ctrl.job.imageUsageStart = "";
                    ctrl.job.imageUsageEnd = "";
                }else{
                    ctrl.job.imageUsageNoLimit = false;
                }
            }
            ctrl.imageUsageStartOn = function(){
                if(ctrl.job.imageUsageStart){
                    ctrl.imageUsageNoLimitOn = false;
                    ctrl.job.imageUsageNoLimit = false;
                }else{
                    if(ctrl.job.imageUsageEnd){
                        ctrl.imageUsageNoLimitOn = false;
                        ctrl.job.imageUsageNoLimit = false;
                    }
                }
            }

            /* *****************************************
            ctrl.jobの中身を表示前に修正する
            ***************************************** */
            if (ctrl.job != null) {

                //都道府県IDを分割
                if (ctrl.job.workPrefectureId) {
                    var prefTempInit = true;
                    var workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
                    for(var i = 1;i <= 47;i++){
                        ctrl.job["workPrefectureId" + i] = parseInt(workPrefectureIdArr[i - 1]) ? true : false;
                        if(prefTempInit) prefTempInit = ctrl.job["workPrefectureId" + i]; // trueなら上書き、falseならそのまま。47個全てcheckしてtrueなら全国もtrue
                    }
                    ctrl.job["workPrefectureId0"] = prefTempInit;
                }

                // Date型の日時を日付・時・分に分解

                if (ctrl.job.recruitmentStartDatetime) {
                    var recruitmentStartDatetime = dateGet(ctrl.job.recruitmentStartDatetime);
                    ctrl.recruitmentStartDate = new Date(recruitmentStartDatetime.date);
                    ctrl.recruitmentStartTimeHour = String(recruitmentStartDatetime.hour);
                    ctrl.recruitmentStartTimeMin = String(recruitmentStartDatetime.min / 5);
                }

                if (ctrl.job.recruitmentEndDatetime) {
                    var recruitmentEndDatetime = dateGet(ctrl.job.recruitmentEndDatetime);
                    ctrl.recruitmentEndDate = new Date(recruitmentEndDatetime.date);
                    ctrl.recruitmentEndTimeHour = String(recruitmentEndDatetime.hour);
                    ctrl.recruitmentEndTimeMin = String(recruitmentEndDatetime.min / 5);
                }

                if (ctrl.job.workStartDatetime) {
                    var workStartDatetime = dateGet(ctrl.job.workStartDatetime);
                    if (workStartDatetime) {
                        ctrl.workStartDate = new Date(workStartDatetime.date);
                        ctrl.workStartTimeHour = String(workStartDatetime.hour);
                        ctrl.workStartTimeMin = String(workStartDatetime.min / 5);
                    }
                }

                if (ctrl.job.workEndDatetime) {
                    var workEndDatetime = dateGet(ctrl.job.workEndDatetime);
                    if (workEndDatetime) {
                        ctrl.workEndDate = new Date(workEndDatetime.date);
                        ctrl.workEndTimeHour = String(workEndDatetime.hour);
                        ctrl.workEndTimeMin = String(workEndDatetime.min / 5);
                    }
                }

                if (ctrl.job.workMeetingDatetime) {
                    var workMeetingDatetime = dateGet(ctrl.job.workMeetingDatetime);
                    if (workMeetingDatetime) {
                        ctrl.workMeetingDate = new Date(workMeetingDatetime.date);
                        ctrl.workMeetingTimeHour = String(workMeetingDatetime.hour);
                        ctrl.workMeetingTimeMin = String(workMeetingDatetime.min / 5);
                    }
                }

                if (ctrl.job.selectionAnnouncement) {
                    var selectionAnnouncement = dateGet(ctrl.job.selectionAnnouncement);
                    if (selectionAnnouncement) {
                        ctrl.selectionAnnouncementDate = new Date(selectionAnnouncement.date);
                    }
                }


                // 年齢に「0」が渡ってきている場合はnullとみなす
                if(!ctrl.job.recruitmentAgeMax){
                    ctrl.job.recruitmentAgeMax = null;
                }
                if(!ctrl.job.recruitmentAgeMin){
                    ctrl.job.recruitmentAgeMin = null;
                }

                //========== 契約に関する詳細 =========//

                if(ctrl.job.imageUsageStart){
                    // Date型の日時を日付・時・分に分解
                    var imageUsageStart = dateGet(ctrl.job.imageUsageStart);
                    ctrl.job.imageUsageStart = new Date(imageUsageStart.date);
                }
                if(ctrl.job.imageUsageEnd){
                    // Date型の日時を日付・時・分に分解
                    var imageUsageEnd = dateGet(ctrl.job.imageUsageEnd);
                    ctrl.imageUsageEnd = new Date(imageUsageEnd.date);
                }

                //肖像利用権無期限
                if(ctrl.job.imageUsageNoLimit == 1){
                    ctrl.imageUsageNoLimitOn = true;
                    ctrl.imageUsageNoLimitSelectOn();
                }

                //競合排他
                if(ctrl.job.acceptsSuggestions){
                    ctrl.acceptSuggestionOn = true;
                }else{
                    ctrl.acceptSuggestionOff = true;
                }

                //SNSについて
                if(ctrl.job.snsUsage){
                    ctrl.snsUsageOn = true;
                }else{
                    ctrl.snsUsageOff = true;
                }

                // 【依頼主で用意するもの】をテキストから配列へ変換
                if (ctrl.job.clientPreparation != void 0 && ctrl.job.clientPreparation != null && (typeof(ctrl.job.clientPreparation) == "string" || ctrl.job.clientPreparation instanceof String)) {
                    var tmpPreparationList = [];
                    var tmpPreparation = ctrl.job.clientPreparation.split(',');
                    for (var i = 0; i < tmpPreparation.length; i++) {
                        tmpPreparationList.push((tmpPreparation[i] == 1 ? true : false));
                    }
                    ctrl.job.clientPreparation = tmpPreparationList;
                } else {
                    // 何も設定されていない場合
                    ctrl.job.clientPreparation = [false, false, false, false, false, false, false, false, false];
                }

                // 公開範囲設定の現在の設定状態を再現
                if (ctrl.job.showAgencyList != null && ctrl.job.showAgencyList.length > 0) {
                	for (var i = 0; i < ctrl.agencyList.length; i++) {;
            			for (var j = 0; j < ctrl.job.showAgencyList.length; j++) {
            				if (ctrl.agencyList[i].code == ctrl.job.showAgencyList[j]) {
            					ctrl.agencyList[i].checked = true;
            				}
            			}
                	}
                	for (var i = 0; i < ctrl.productionList.length; i++) {;
            			for (var j = 0; j < ctrl.job.showAgencyList.length; j++) {
            				if (ctrl.productionList[i].code == ctrl.job.showAgencyList[j]) {
            					ctrl.productionList[i].checked = true;
            				}
            			}
                	}
                }

                //==================================//
            }

            // 稼働開始日を設定すると、稼働終了日と集合時間が自動で入力される（まだ入力されていない場合のみ）
            ctrl.workDateAutoInput = function(){
                if(!ctrl.workEndDate){
                    ctrl.workEndDate = ctrl.workStartDate;
                }
                if(!ctrl.workMeetingDate){
                    ctrl.workMeetingDate = ctrl.workStartDate;
                }
            }
            
          //ラジオボタン用チェックを入れるべきか判定
            ctrl.isMatch = function(checkValue, key){
                return angular.equals(checkValue, key)
            }
            
          //
            ctrl.inputRecommend = function (value) {
                ctrl.job.recommendLevel = value;
                if(value == 0){
                	ctrl.job.recommendRegisterDatetime = null;
                } else {
                	ctrl.job.recommendRegisterDatetime = ctrl.nowDate.getTime()
                }
            }

            //依頼主で用意するもの
            // 【依頼主で用意するもの】をテキストから配列へ変換
            ctrl.clientPreparation = function(value){
                if (value != void 0 && value != null && (typeof(value) == "string" || value instanceof String)) {
                    var tmpPreparationList = [];
                    var tmpPreparation = value.split(',');
                    for (var i = 0; i < tmpPreparation.length; i++) {
                        tmpPreparationList.push((tmpPreparation[i] == 1 ? true : false));
                    }
                    ctrl.job.clientPreparation = tmpPreparationList;
                } else {
                    // 何も設定されていない場合
                    ctrl.job.clientPreparation = [false, false, false, false, false, false, false, false, false];
                }
            }

            ctrl.checkTagInput = function () {
                if (ctrl.tagNotPublicList === "") {
                    ctrl.isValidGenreTagInput = true;
                } else {
                    for (var i = 0; i < ctrl.tagNotPublicList.split(",").length; i++) {
                        ctrl.tagId = ctrl.tagNotPublicList.split(",")[i];
                        if (inputValidator.checkGenreTagInput(ctrl.tagId) === false) {
                            ctrl.isValidGenreTagInput = false;
                            break;
                        } else {
                            ctrl.isValidGenreTagInput = true;
                        }
                    }
                }
            }

            ctrl.oldClientId = ctrl.job.clientId;
            ctrl.checkClientIdChange = false;
            ctrl.clientData;
            ctrl.checkEditClientId = function () {
                let regex = /^CC\d{6}$/;
                if(!regex.test(ctrl.clientIdResult)) {
                    ctrl.invalidClientId = true;
                    return;
                } else {
                    ctrl.invalidClientId = false;
                }
                ctrl.clientIdInt = ctrl.clientIdResult.replace('CC', '')
                ctrl.job.clientId = parseInt(ctrl.clientIdInt, 10);

                jobResource.checkCallClientId({ id: ctrl.job.clientId}, function (data) {
                    ctrl.clientData = data.data;
                    ctrl.job.clientName = data.data.name;
                    if(ctrl.oldClientId == ctrl.job.clientId) {
                    ctrl.checkClientIdChange = false;
                    } else {
                        ctrl.checkClientIdChange = true;
                    }
                    if (data.status == 200) {
                        ctrl.invalidClientId = false;
                    } else {
                        ctrl.invalidClientId = true;
                    }
                },
                function (err) {
                    errorHandler.handle(err);
                });
            }

            ctrl.convertClientName = function (clientData)  {
                if (clientData.typeId == 1) {
                    if (clientData.usageCorporateAbbreviation == 0) {
                        return clientData.name;
                    }
                    if (clientData.usageCorporateAbbreviation == 1) {
                        return ctrl.clientName=  clientData.corporateAbbreviation + clientData.name;
                    }
                    if (clientData.usageCorporateAbbreviation == 2) {
                        return clientData.name + clientData.corporateAbbreviation;
                    }
                }
                if (clientData.typeId == 3) {
                    return "［P］" + clientData.name;
                }
                if (clientData.typeId == 8) {
                    return "［A］ " + clientData.name;
                }
            }

            /**
             * 保存
             */

            ctrl.save = function() {
                ["ctrl.recruitmentStartTimeHour", "ctrl.recruitmentStartTimeMin",
                 "ctrl.recruitmentEndTimeHour", "ctrl.recruitmentEndTimeMin",
                 "ctrl.workStartTimeHour", "ctrl.workStartTimeMin",
                 "ctrl.workEndTimeHour", "ctrl.workEndTimeMin",
                 "ctrl.workMeetingTimeHour", "ctrl.workMeetingTimeMin",
                    "ctrl.job.copyrightedMatterialLimit",
                 ].forEach(function (time) {
                    if(time && time != "null"){
                        time = parseInt(time, 10);
                    }else{
                        time = null;
                    }
                });

                // 日付・時・分を一つのDate型の値にそれぞれ纏める
                ctrl.job.recruitmentStartDatetime = dateSet(ctrl.recruitmentStartDate, ctrl.recruitmentStartTimeHour, ctrl.min[ctrl.recruitmentStartTimeMin]);
                ctrl.job.recruitmentEndDatetime = dateSet(ctrl.recruitmentEndDate, ctrl.recruitmentEndTimeHour, ctrl.min[ctrl.recruitmentEndTimeMin]);
                ctrl.job.workStartDatetime = dateSet(ctrl.workStartDate, ctrl.workStartTimeHour, ctrl.min[ctrl.workStartTimeMin]);
                ctrl.job.workEndDatetime = dateSet(ctrl.workEndDate, ctrl.workEndTimeHour, ctrl.min[ctrl.workEndTimeMin]);
                ctrl.job.workMeetingDatetime = dateSet(ctrl.workMeetingDate, ctrl.workMeetingTimeHour, ctrl.min[ctrl.workMeetingTimeMin]);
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

                //活動実績のチェックボックスの値を格納
                var informationPlaceArr = [];
                for(var key in ctrl.informationPlace){
                    if(ctrl.informationPlace[key])informationPlaceArr.push(ctrl.informationPlaceValue[key]);
                }
                ctrl.job.informationPlace = informationPlaceArr.join(',');

                // 数値変換 (String > int)
                ctrl.job.weatherCondition = parseInt(ctrl.job.weatherCondition, 10);
                ctrl.job.snsPostCondition = parseInt(ctrl.job.snsPostCondition, 10);
                ctrl.job.snsPostCount = parseInt(ctrl.job.snsPostCount, 10);
                ctrl.job.snsUsage = parseInt(ctrl.job.snsUsage, 10);
                ctrl.job.copyrightedMatterialLimit = parseInt(ctrl.job.copyrightedMatterialLimit, 10);
                if(ctrl.job.copyrightedMatterialLimit == 0){    //著作物の利用期間が無しの場合、期限を空falseにする
                    ctrl.job.imageUsageNoLimit = false;
                    ctrl.job.imageUsageStart = "";
                    ctrl.job.imageUsageEnd = "";
                }
                ctrl.job.acceptsSuggestions = parseInt(ctrl.job.acceptsSuggestions, 10);
                ctrl.job.competitiveExclusionLimit = parseInt(ctrl.job.competitiveExclusionLimit, 10);
                ctrl.job.imageUsageNoLimit = Number(ctrl.job.imageUsageNoLimit);
                ctrl.job.competitiveExclusionLimit = parseInt(ctrl.job.competitiveExclusionLimit, 10);

                // 【依頼主で用意するもの】を配列からカンマ区切りテキストに変換
                var clientPreparationList = [];
                for (var i = 0; i < ctrl.job.clientPreparation.length; i++) {
                    clientPreparationList.push(ctrl.job.clientPreparation[i] ? 1 : 0);
                }
                ctrl.job.clientPreparation = clientPreparationList.join(',');

                if (ctrl.job.setLimit == 2) {
                	// agency_codeの文字列化
                	var agencyCodes = ctrl.agencyList.concat(ctrl.productionList);
                	ctrl.job.showAgencies = agencyCodes.filter(function(agency) { return agency.checked; }).map(function(obj) { return obj.code; }).join(',');
//        			ctrl.job.showAgencyList = ctrl.agencyList.concat(ctrl.productionList);
                	console.log(ctrl.job.showAgencyList);
                } else {
                	ctrl.job.showAgencies = "";
                }

                // 「編集」の場合はjobIdを指定する
                var jobId;
                if(!ctrl.newFlag) jobId = ctrl.job.id;

                ctrl.job.tagNotPublicList = [];

                if (ctrl.tagNotPublicList === "" || ctrl.tagNotPublicList.length === 0) {
                    ctrl.isValidGenreTagInput = true;
                } else {
                    if (ctrl.tagNotPublicList.length === 1) {
                        if (inputValidator.checkGenreTagInput(ctrl.tagNotPublicList[0])) {
                            ctrl.job.tagNotPublicList.push(ctrl.tagNotPublicList[0]);
                            ctrl.isValidGenreTagInput = true;
                        } else {
                            ctrl.isValidGenreTagInput = false;
                        }
                    } else {
                        for (var i = 0; i < ctrl.tagNotPublicList.split(",").length; i++) {
                            ctrl.tagId = ctrl.tagNotPublicList.split(",")[i];
                            if (inputValidator.checkGenreTagInput(ctrl.tagId) === false) {
                                ctrl.isValidGenreTagInput = false;
                                break;
                            } else {
                                ctrl.job.tagNotPublicList.push(ctrl.tagId);
                                ctrl.isValidGenreTagInput = true;
                            }

                        }
                    }
                }

                ctrl.job.snsCheckOptionBeforePosting = ctrl.job.snsCheckOptionBeforePosting ?
                    parseInt(ctrl.job.snsCheckOptionBeforePosting, 10) : 0;

                ctrl.job.snsReport = ctrl.job.snsReport ?
                    parseInt(ctrl.job.snsReport, 10) : 0;

                jobResource.edit(ctrl.job, function (data) {
                    if(!jobId){
                        $rootScope.$emit("onConversionPage");
                    }
                    bootstrapModal.alert('案件が登録されました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    ctrl.clientPreparation(ctrl.job.clientPreparation);
                    errorHandler.handle(err);
                    console.log(err);
                });
            }


            // 都道府県　全国を選択した場合
            ctrl.prefectureSelectAll = function(checked){
                if(checked){
                    for(var i = 1;i <= 47;i++){
                        ctrl.job["workPrefectureId" + i] = true;
                    }
                }else{
                    for(var i = 1;i <= 47;i++){
                        ctrl.job["workPrefectureId" + i] = false;
                    }
                }
            }
            // 都道府県　全国以外を選択した場合
            ctrl.prefectureSelect = function(){
                var prefTemp = ctrl.job["workPrefectureId1"];
                for(var i = 2;i <= 47;i++){
                    if(ctrl.job["workPrefectureId" + i] != prefTemp){
                        ctrl.job["workPrefectureId0"] = false;
                        return false;
                    }
                }
                if(prefTemp){
                    ctrl.job["workPrefectureId0"] = true;
                }else{
                    ctrl.job["workPrefectureId0"] = false;
                }
            }

            ctrl.toggleAllAgent = function() {
        		if (ctrl.agencyall.checked) {
        			// allにチェックする
        			ctrl.agencyList.forEach(function(agency) {
        				agency.checked = true;
        			})
        		} else {
        			// allからチェック外す
        			ctrl.agencyList.forEach(function(agency) {
        				agency.checked = false;
        			})
        		}
            }

            ctrl.toggleAllProduction = function() {
        		if (ctrl.productionall.checked) {
        			// allにチェックする
        			ctrl.productionList.forEach(function(production) {
        				production.checked = true;
        			})
        		} else {
        			// allからチェック外す
        			ctrl.productionList.forEach(function(production) {
        				production.checked = false;
        			})
        		}
            }

            // エージェント・プロダクションを選ぶたびにチェック
            ctrl.checkToSubmit = function(obj, type) {
            	// allを外すかチェック
            	if (!obj.checked) {
            		if (type == 'agency' && ctrl.agencyall.checked) {
            			ctrl.agencyall.checked = false;
            		} else if (type == 'production' && ctrl.productionall.checked) {
            			ctrl.productionall.checked = false;
            		}
            	}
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


            /* *****************************************
            プレビューモーダル
            ***************************************** */
            ctrl.openPreviewModal = function (job) {

                ctrl.job2 = angular.copy(job);

                ["ctrl.recruitmentStartTimeHour", "ctrl.recruitmentStartTimeMin",
                 "ctrl.recruitmentEndTimeHour", "ctrl.recruitmentEndTimeMin",
                 "ctrl.workStartTimeHour", "ctrl.workStartTimeMin",
                 "ctrl.workEndTimeHour", "ctrl.workEndTimeMin",
                 "ctrl.workMeetingTimeHour", "ctrl.workMeetingTimeMin",
                 ].forEach(function (time) {
                    if(time && time != "null"){
                        time = parseInt(time, 10);
                    }else{
                        time = null;
                    }
                });

                // 日付・時・分を一つのDate型の値にそれぞれ纏める
                ctrl.job2.recruitmentStartDatetime = dateSet(ctrl.recruitmentStartDate, ctrl.recruitmentStartTimeHour, ctrl.min[ctrl.recruitmentStartTimeMin]);
                ctrl.job2.recruitmentEndDatetime = dateSet(ctrl.recruitmentEndDate, ctrl.recruitmentEndTimeHour, ctrl.min[ctrl.recruitmentEndTimeMin]);
                ctrl.job2.workStartDatetime = dateSet(ctrl.workStartDate, ctrl.workStartTimeHour, ctrl.min[ctrl.workStartTimeMin]);
                ctrl.job2.workEndDatetime = dateSet(ctrl.workEndDate, ctrl.workEndTimeHour, ctrl.min[ctrl.workEndTimeMin]);
                ctrl.job2.workMeetingDatetime = dateSet(ctrl.workMeetingDate, ctrl.workMeetingTimeHour, ctrl.min[ctrl.workMeetingTimeMin]);
                ctrl.job2.selectionAnnouncement = dateSet(ctrl.selectionAnnouncementDate, 0, 0);

                // 文字列を数値に変換
                ["ctrl.job2.transportationFeeType", "ctrl.job2.applicantCount", "ctrl.job2.recruitmentAgeMin", "ctrl.job2.recruitmentAgeMax", "ctrl.job2.appearanceFee", "ctrl.job2.transportationFee"].forEach(function (propData) {
                    if(propData && propData != "null"){
                        propData = parseInt(propData, 10);
                    }else{
                        propData = null;
                    }
                });

                // 都道府県を文字列に変換
                ctrl.job2.workPrefectureId = "";
                for(var i = 1;i <= 47;i++){
                    if(i != 1){
                        ctrl.job2.workPrefectureId += ",";
                    }
                    ctrl.job2.workPrefectureId += ctrl.job2["workPrefectureId" + i] ? 1 : 0;
                    delete ctrl.job2["workPrefectureId" + i];
                }

                // 年齢の下限と上限が逆に入力されていた場合は修正する
                if((ctrl.job2.recruitmentAgeMax <= ctrl.job2.recruitmentAgeMin) && ctrl.job2.recruitmentAgeMax && ctrl.job2.recruitmentAgeMin){
                    var tmp = ctrl.job2.recruitmentAgeMin;
                    ctrl.job2.recruitmentAgeMin = ctrl.job2.recruitmentAgeMax;
                    ctrl.job2.recruitmentAgeMax = tmp;
                }else if(!ctrl.job2.recruitmentAgeMax){
                    ctrl.job2.recruitmentAgeMax = 0;
                }else if(!ctrl.job2.recruitmentAgeMin){
                    ctrl.job2.recruitmentAgeMin = 0;
                }

                // 「編集」の場合はjobIdを指定する
                var jobId;
                if(!ctrl.newFlag) jobId = ctrl.job2.id;

                job = ctrl.job2;

                $modal.open({
                    templateUrl: 'job_preview_modal',
                    controller: 'JobPreviewController as ctrl',
                    backdrop: 'static',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(job);
                        }
                    }
                });
                
            };

            ctrl.isMatch = function(checkValue, key){
                return angular.equals(checkValue, key);
            };

            ctrl.selectTestFlg = function (value) {
                ctrl.job.testFlg = value;
            };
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
