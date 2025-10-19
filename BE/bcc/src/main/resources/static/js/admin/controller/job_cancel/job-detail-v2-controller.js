(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobDetailV2Controller',
        ['$q', '$modalInstance', 'bootstrapModal', '$modal', '$window', 'data', 'jobCancelResource', 'errorHandler', 'adminOfferTypeValueResource', 'jobUtilService', 'agencyResource', 'organizerResource',
            function ($q, $modalInstance, bootstrapModal, $modal, $window, data, jobCancelResource, errorHandler, adminOfferTypeValueResource, jobUtilService, agencyResource, organizerResource) {
                var ctrl = this;
                ctrl.jobDetail = data.jobDetail;
                var now = new Date();

                var offerTypeValue = {};
                adminOfferTypeValueResource.query({}, function (response) {
                    for (var i = 0; i < response.length; i++) {
                        offerTypeValue[response[i].value] = response[i].tagName;
                    }
                });

                ctrl.offerTypes = offerTypeValue;

                ctrl.transportationFeeType = {
                    0 : "--",
                    1 : "固定",
                    2 : "実費支給"
                    //3 : "その他"
                }

                //都道府県IDを分割
                if (ctrl.jobDetail.workPrefectureId) {
                    var workPrefectureIdArr = ctrl.jobDetail.workPrefectureId.split(",");
                    for (var i = 1; i <= 47; i++) {
                        ctrl.jobDetail["workPrefectureId" + i] = workPrefectureIdArr[i - 1] > 0;
                    }
                }

                // 公開範囲
                ctrl.displayRange = {
                    0 : '全キャスト',
                    1 : '所属コードなし',
                    2 : '制限する'
                };

                // set agency
                ctrl.agencyList = [];
                //agencyList取得
                agencyResource.getList({}, function (data) {
                    ctrl.agency = data.agencys;
                    if (ctrl.agency != null && ctrl.jobDetail.showAgencyList != null) {
                        for (var i = 0; i < ctrl.agency.length; i++) {
                            for (var j = 0; j < ctrl.jobDetail.showAgencyList.length; j++) {
                                if (ctrl.agency[i][0] === ctrl.jobDetail.showAgencyList[j]) {
                                    ctrl.agencyList.push("[" + ctrl.agency[i][0] + "] " + ctrl.agency[i][1]);
                                }
                            }
                        }
                    }
                },function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });

                // set production
                ctrl.productionList = [];
                //productionList取得
                organizerResource.getList({}, function (data) {
                    ctrl.production = data.organizers;
                    if (ctrl.production != null && ctrl.jobDetail.showAgencyList != null) {
                        for (var i = 0; i < ctrl.production.length; i++) {
                            for (var j = 0; j < ctrl.jobDetail.showAgencyList.length; j++) {
                                if (ctrl.production[i][0] === ctrl.jobDetail.showAgencyList[j]) {
                                    ctrl.productionList.push("[" + ctrl.production[i][0] + "] " + ctrl.production[i][1]);
                                }
                            }
                        }
                    }
                },function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });

                //各地域ごとの値の有無
                //東北
                if (ctrl.jobDetail.workPrefectureId2 || ctrl.jobDetail.workPrefectureId3 || ctrl.jobDetail.workPrefectureId4 || ctrl.jobDetail.workPrefectureId5 || ctrl.jobDetail.workPrefectureId6 || ctrl.jobDetail.workPrefectureId7) {
                    ctrl.jobDetail.workPrefectureTohoku = true;
                }
                //関東
                if (ctrl.jobDetail.workPrefectureId8 || ctrl.jobDetail.workPrefectureId9 || ctrl.jobDetail.workPrefectureId10 || ctrl.jobDetail.workPrefectureId11 || ctrl.jobDetail.workPrefectureId12 || ctrl.jobDetail.workPrefectureId13 || ctrl.jobDetail.workPrefectureId14) {
                    ctrl.jobDetail.workPrefectureKantou = true;
                }
                //中部
                if (ctrl.jobDetail.workPrefectureId15 || ctrl.jobDetail.workPrefectureId16 || ctrl.jobDetail.workPrefectureId17 || ctrl.jobDetail.workPrefectureId18 || ctrl.jobDetail.workPrefectureId19 || ctrl.jobDetail.workPrefectureId20 || ctrl.jobDetail.workPrefectureId21 || ctrl.jobDetail.workPrefectureId22 || ctrl.jobDetail.workPrefectureId23) {
                    ctrl.jobDetail.workPrefectureCyubu = true;
                }
                //関西
                if (ctrl.jobDetail.workPrefectureId24 || ctrl.jobDetail.workPrefectureId25 || ctrl.jobDetail.workPrefectureId26 || ctrl.jobDetail.workPrefectureId27 || ctrl.jobDetail.workPrefectureId28 || ctrl.jobDetail.workPrefectureId29 || ctrl.jobDetail.workPrefectureId30) {
                    ctrl.jobDetail.workPrefectureKansai = true;
                }
                //中国
                if (ctrl.jobDetail.workPrefectureId31 || ctrl.jobDetail.workPrefectureId32 || ctrl.jobDetail.workPrefectureId33 || ctrl.jobDetail.workPrefectureId34 || ctrl.jobDetail.workPrefectureId35) {
                    ctrl.jobDetail.workPrefectureCyugoku = true;
                }
                //四国
                if (ctrl.jobDetail.workPrefectureId36 || ctrl.jobDetail.workPrefectureId37 || ctrl.jobDetail.workPrefectureId38 || ctrl.jobDetail.workPrefectureId39) {
                    ctrl.jobDetail.workPrefectureShikoku = true;
                }
                //九州
                if (ctrl.jobDetail.workPrefectureId40 || ctrl.jobDetail.workPrefectureId41 || ctrl.jobDetail.workPrefectureId42 || ctrl.jobDetail.workPrefectureId43 || ctrl.jobDetail.workPrefectureId44 || ctrl.jobDetail.workPrefectureId45 || ctrl.jobDetail.workPrefectureId46 || ctrl.jobDetail.workPrefectureId47) {
                    ctrl.jobDetail.workPrefectureKyusyu = true;
                }

                /**
                 * 依頼主で用意するものを整形
                 */
                ctrl.displayClientPreparation = function(clientPreparation) {
                    return jobUtilService.displayClientPreparation(clientPreparation);
                }

                /**
                 * 依頼主で用意するものに「その他」が含まれているか
                 */
                ctrl.includeEtc = function(clientPreparation) {
                    return jobUtilService.hasEtcInClientPreparation(clientPreparation);
                }

                //案件が掲載中かどうか判定
                ctrl.publicationCheck = function (job) {
                    if(job.recruitmentStartDatetime < now && job.recruitmentEndDatetime > now){
                        return 1;
                    }else if(job.recruitmentEndDatetime < now){
                        return 2;
                    }else {
                        return 0
                    }
                }

                //案件が稼働終了日の1日前〜7日後の間かどうか判定
                ctrl.operationExit = function (workEndDatetime) {
                    if((workEndDatetime - now.getTime())/(1000*60*60*24) <= 1
                        && (now.getTime() - workEndDatetime)/(1000*60*60*24) <= 7){
                        return true;
                    }else{
                        return false;
                    }
                }

                ctrl.getReccomendLevelString = function (level){
                    var recommend_level = "";

                    switch (level){
                        case 0:
                            recommend_level = "通常案件";
                            break;
                        case 1:
                            recommend_level = "おすすめ募集案件";
                            break;
                        case 2:
                            recommend_level = "一押し案件";
                            break;
                        default:
                            recommend_level = "通常案件";
                            break;
                    }

                    return recommend_level;
                }

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();