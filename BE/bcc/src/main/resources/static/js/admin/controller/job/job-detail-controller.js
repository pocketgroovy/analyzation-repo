(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobDetailController',
        ['$modalInstance', 'job', 'jobSubscriberResource', '$modal', 'prefectureValue', 'approvalStatus', 'passLevel', 'jobResource','errorHandler','bootstrapModal','$window', 'adminOfferTypeValueResource', 'jobUtilService', 'agencyResource', 'organizerResource', 'jobNotPublicTagResource', 'clientResource',
        function($modalInstance, job, jobSubscriberResource, $modal, prefectureValue, approvalStatus, passLevel, jobResource, errorHandler, bootstrapModal, $window, adminOfferTypeValueResource, jobUtilService, agencyResource, organizerResource, jobNotPublicTagResource, clientResource) {
            var ctrl = this;
            var now = new Date();

            // job-list-controllerから受け渡し
            ctrl.job = job;

            if (ctrl.job.openForRecommend && ctrl.job.openForRecommend === true){
                ctrl.job.openForRecommend = 1;
            } else {
                ctrl.job.openForRecommend = 0;
            }

            if (job.clientId != null) {
                clientResource.getClient({clientId: job.clientId}, function (clientData) {
                    ctrl.job.client = clientData;
                });
            }
            // 承認ステータスの読み込み
            ctrl.approvalStatus = approvalStatus;

            // パスレベルの読み込み
            ctrl.passLevel = passLevel;

            // hblab add 01/04/2021
            var offerTypeValue = {};
            adminOfferTypeValueResource.query({}, function (response) {
                for(var i = 0 ; i < response.length ; i++){
                    offerTypeValue[response[i].value] = response[i].tagName;
                }
            });
            // end hblab add 01/04/2021

            ctrl.editClientId  = 100000;
            ctrl.customClientId = function () {
            ctrl.editClientId = ctrl.editClientId + ctrl.job.clientId;
                return "CC"+ctrl.editClientId.toString().replace(1,0);
            }
            ctrl.clientIdResult = ctrl.customClientId();
            
            // offer-type表現
            ctrl.offerTypes = offerTypeValue;

            //都道府県IDを分割
            if(ctrl.job.workPrefectureId){
                var workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
                for(var i = 1;i <= 47;i++){
                    ctrl.job["workPrefectureId" + i] = workPrefectureIdArr[i - 1] > 0 ? true : false;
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
                if (ctrl.agency != null && ctrl.job.showAgencyList != null) {
                	for (var i = 0; i < ctrl.agency.length; i++) {;
                		for (var j = 0; j < ctrl.job.showAgencyList.length; j++) {
                			if (ctrl.agency[i][0] == ctrl.job.showAgencyList[j]) {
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
                if (ctrl.production != null && ctrl.job.showAgencyList != null) {
                	for (var i = 0; i < ctrl.production.length; i++) {;
                		for (var j = 0; j < ctrl.job.showAgencyList.length; j++) {
                			if (ctrl.production[i][0] == ctrl.job.showAgencyList[j]) {
                				ctrl.productionList.push("[" + ctrl.production[i][0] + "] " + ctrl.production[i][1]);
                			}
                		}
                	}
                }
            },function (err) {
                errorHandler.handle(err);
                console.log(err);
            });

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

            //各地域ごとの値の有無
            //東北
            if(ctrl.job.workPrefectureId2 || ctrl.job.workPrefectureId3 || ctrl.job.workPrefectureId4 || ctrl.job.workPrefectureId5 || ctrl.job.workPrefectureId6 || ctrl.job.workPrefectureId7){
                ctrl.job.workPrefectureTohoku = true;
            }
            //関東
            if(ctrl.job.workPrefectureId8 || ctrl.job.workPrefectureId9 || ctrl.job.workPrefectureId10 || ctrl.job.workPrefectureId11 || ctrl.job.workPrefectureId12 || ctrl.job.workPrefectureId13 || ctrl.job.workPrefectureId14){
                ctrl.job.workPrefectureKantou = true;
            }
            //中部
            if(ctrl.job.workPrefectureId15 || ctrl.job.workPrefectureId16 || ctrl.job.workPrefectureId17 || ctrl.job.workPrefectureId18 || ctrl.job.workPrefectureId19 || ctrl.job.workPrefectureId20 || ctrl.job.workPrefectureId21 || ctrl.job.workPrefectureId22 || ctrl.job.workPrefectureId23){
                ctrl.job.workPrefectureCyubu = true;
            }
            //関西
            if(ctrl.job.workPrefectureId24 || ctrl.job.workPrefectureId25 || ctrl.job.workPrefectureId26 || ctrl.job.workPrefectureId27 || ctrl.job.workPrefectureId28 || ctrl.job.workPrefectureId29 || ctrl.job.workPrefectureId30){
                ctrl.job.workPrefectureKansai = true;
            }
            //中国
            if(ctrl.job.workPrefectureId31 || ctrl.job.workPrefectureId32 || ctrl.job.workPrefectureId33 || ctrl.job.workPrefectureId34 || ctrl.job.workPrefectureId35){
                ctrl.job.workPrefectureCyugoku = true;
            }
            //四国
            if(ctrl.job.workPrefectureId36 || ctrl.job.workPrefectureId37 || ctrl.job.workPrefectureId38 || ctrl.job.workPrefectureId39){
                ctrl.job.workPrefectureShikoku = true;
            }
            //九州
            if(ctrl.job.workPrefectureId40 || ctrl.job.workPrefectureId41 || ctrl.job.workPrefectureId42 || ctrl.job.workPrefectureId43 || ctrl.job.workPrefectureId44 || ctrl.job.workPrefectureId45 || ctrl.job.workPrefectureId46 || ctrl.job.workPrefectureId47){
                ctrl.job.workPrefectureKyusyu = true;
            }
            
            ctrl.transportationFeeType = {
                0 : "--",
                1 : "固定",
                2 : "実費支給"
                //3 : "その他"
            }

            jobSubscriberResource.getPage({id: ctrl.job.id, number: 0, size: 20},
                function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                }
            );

            //応募者一覧
            ctrl.openSubscriberModal = function(job){
                $modalInstance.dismiss();
                $modal.open({
                    templateUrl: 'job_subscriber_modal',
                    controller: 'JobSubscriberController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(job);
                        },
                    }
                });
            }
            
            // 承認画面
            ctrl.decision = function (job) {
                $modal.open({
                    templateUrl: 'job_decision_modal',
                    controller: 'JobDecisionController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        }
                    }
                });
            };
            
            // 否認画面
            ctrl.denial = function (job) {
                $modal.open({
                    templateUrl: 'job_denial_modal',
                    controller: 'JobDenialController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        }
                    }
                });
            };
            
            // 取下げ画面
            ctrl.cancel = function (job) {
                $modal.open({
                    templateUrl: 'job_cancel_modal',
                    controller: 'JobCancelController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        }
                    }
                });
            };

         // 編集
            ctrl.openEditModal = function(flag) {
                $modalInstance.dismiss();
                $modal.open({
                    templateUrl: 'job_edit_modal',
                    controller: 'JobRegisterController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                    	job : function () {
                            return {
                                job : angular.copy(ctrl.job),
                                newFlag : flag
                            }
                        },
                        agency: function() {
                    		return angular.copy(ctrl.agency);
                        },
                        production: function() {
                        	return angular.copy(ctrl.production);
                        }
                    }
                });
            };

            //自動メッセージ編集モーダル
            ctrl.openEditSettlementCompleteAutoMessageModal = function (job) {
                $modal.open({
                    templateUrl: 'job_edit_settlement_complete_auto_message_modal',
                    controller: 'JobEditSettlementCompleteAutoMessageController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        },
                        offerId : function () {
                            return angular.copy(null);
                        }
                    }
                });
            };
            
            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
            
            //集計対象フラグ更新
            ctrl.changeFlg = function (flag){
            	jobResource.postIncludeFlg({id: ctrl.job.id, includeFlg: flag},
                        function (data) {
            				bootstrapModal.alert('ステータスが保存されました').result.then(function () {
            					ctrl.job = data;
            					$window.location.reload();
            				});
                        }, function (err) {
                        	errorHandler.handle(err);
                        }
                    );
            }

            ctrl.getOpenForRecommend = function (value){
                var string = "";

                switch (value){
                    case 0:
                        string = "受け入れない";
                        break;
                    case 1:
                        string = "受け入れる";
                        break;
                }

                return string;
            };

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

            jobNotPublicTagResource.findAllTagsByJobId({
                jobId: ctrl.job.id
            }, function (data) {
                ctrl.tagNotPublicList = data.toString();
            })
        }
    ]);
})();