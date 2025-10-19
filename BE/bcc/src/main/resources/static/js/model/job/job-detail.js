(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.controller('JobDetailController',["$scope", "enterpriseSnsDraftResource", "offerStatusForCast", "subscriberStatusForCast", "$rootScope", "$localStorage", "$routeParams", "$filter", "$location", "prefectureValue", "passLevel", "$modal", "$window","$timeout", "offerListResource", "bootstrapModal", "jobUtilService", "castOfferTypeValueResource",
      function($scope, enterpriseSnsDraftResource, offerStatusForCast, subscriberStatusForCast, $rootScope, $localStorage, $routeParams, $filter, $location, prefectureValue, passLevel, $modal, $window, $timeout, offerListResource, bootstrapModal, jobUtilService, castOfferTypeValueResource){
          var ctrl = this;
          $scope.$storage = $localStorage;
          ctrl.passLevel = passLevel;
          ctrl.draftList = []

        //localStorageを初期化
          $scope.$storage = $localStorage.$default({
              job: null
          });

          // hblab add 01/04/2021
          var offerTypeValue = {};
          castOfferTypeValueResource.query({}, function (response) {
              for(var i = 0 ; i < response.length ; i++){
                  offerTypeValue[response[i].value] = response[i].tagName;
              }
          });
          // end hblab add 01/04/2021
          
          ctrl.offerTypeValues = offerTypeValue;

          ctrl.dateNow = new Date().getTime();
          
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


          ctrl.transportationFeeType = {
              0 : "--",
              1 : "固定",
              2 : "実費支給"
              //3 : "その他"
          }

          $scope.$watchGroup(["ctrl.jobDetail", "ctrl.subscriber", "ctrl.offer"], function(){
              //都道府県IDを分割
              if(ctrl.jobDetail.workPrefectureId){
                  ctrl.jobDetail.workPrefectureIdArr = ctrl.jobDetail.workPrefectureId.split(",");
                  ctrl.jobDetail.workPrefectureCount = 0
                  ctrl.jobDetail.workPrefectureIdList = "";
                  for(var j = 1;j <= 47;j++){
                      if(j != 1) ctrl.jobDetail.workPrefectureIdList += " ";
                      ctrl.jobDetail["workPrefectureId" + j] = ctrl.jobDetail.workPrefectureIdArr[j - 1] > 0 ? true : false;
                      ctrl.jobDetail.workPrefectureIdArr[j - 1] == 1 ? ctrl.jobDetail.workPrefectureCount += 1 : false ;
                      ctrl.jobDetail.workPrefectureIdList += ctrl.jobDetail["workPrefectureId" + j] ? prefectureValue[j] + " " : "";
                  }
              }

              ctrl.calcLabel = function () {
                var statusArea = document.getElementById("castStatus");
                var statusElem = angular.element(statusArea);
                var status;
                if (ctrl.jobDetail.jobType == 0) {
                  status = ctrl.subscriber.subscriberStatus
                  if (
                    ctrl.subscriber.subscriberStatus == 2 &&
                    ctrl.subscriber.settlementStatus == 0
                  ) {
                    status = 6;
                  } else if (ctrl.subscriber.subscriberStatus == 2) {
                    statusElem.addClass("green");
                  } else if (ctrl.subscriber.subscriberStatus == 4) {
                    statusElem.addClass("gray");
                  }
                  return subscriberStatusForCast[status];
                } else {
                  status = ctrl.offer.status
                  if (status == 6 || status == 8 || status == 9 || status == 10) {
                    statusElem.addClass("orange");
                  } else if (status == 2 || status == 3 || status == 4) {
                    statusElem.addClass("gray");
                  }
                  if (
                    status === 6 &&
                    formatDate(ctrl.offer.recruitmentEndDatetime) < formatDate(new Date())
                  ) {
                    return "回答期限切れ";
                  }
                  return offerStatusForCast[status];
                }
              }

              if (ctrl.jobDetail.jobType == 0) {
                enterpriseSnsDraftResource.getListPostDraft({jobId: ctrl.subscriber.job.id, modelId: ctrl.subscriber.modelId}, function(data){
                    ctrl.draftList = data.data;
                }, function(err){
                    errorHandler.handle(err);
                });
              } else {
                enterpriseSnsDraftResource.getListPostDraft({jobId: ctrl.jobDetail.id, modelId: ctrl.auth.userId}, function(data){
                    ctrl.draftList = data.data;
                }, function(err){
                    errorHandler.handle(err);
                });
              }
          });

          // 応募画面
          // hblab update 4/3/2021
          ctrl.openInputModal = function (job,auth) {
              if(job.offerItem.auditionFlag == 1 && job.offerItem.auditionExternalLinkFlag == 1){
                  $window.open(job.url);
              }else {
                  $window.location.pathname = '/cast/job-input/' + job.jobId;
              }
          };
          // hblab end update 4/3/2021

          // 完了報告画面
          ctrl.reportCheck = function (job) {
              $scope.$storage.job = job;
              // 完了報告から仕事詳細に遷移できるようurlを設定
              $scope.$storage.job.jobDetailUrl = $location.path();
              $timeout(function () {
                  $window.location.pathname = '/cast/report/';
              },1000);
          };

          // メッセージ詳細画面
          ctrl.getMessageExchange = function (jobDetail) {
            var originLink = $window.location.origin
              if(jobDetail.jobType == 0){
                  $window.location.href = originLink + '/cast/message/job/' + ctrl.subscriber.id;
              }else{
                  $window.location.href = originLink + '/cast/message/offer/' + ctrl.offer.id;
              }
          };

          ctrl.adjustMessageText = function (text) {
            //テキスト整形
            if (text != null) {
                if (text.length > 40) {
                    return text.substr(0, 40) + "...";
                } else {
                    return text;
                }
            } else {
                return "＊添付ファイル";
            }
          }

          ctrl.checkShowSidebar = function () {
            var params = $location.search();
            var isShow = params.isShow;
            if(isShow != null && isShow == "true") return true
            return false
          }

          ctrl.changeReportPage = function (jobDetail) {
            var originLink = $window.location.origin
            if(jobDetail.jobType == 0){
                $window.location.href = originLink + '/cast/post/job/' + ctrl.subscriber.id;
            }else{
                $window.location.href = originLink + '/cast/post/offer/' + ctrl.offer.id;
            }
          };

          ctrl.changePage = function (text) {
            var originLink = $window.location.origin
                $window.location.href = originLink + text;
          };

          ctrl.changeJobdetailPage = function (jobDetail) {
            if(jobDetail.jobType == 0){
                $window.location.pathname = '/cast/job/' + jobDetail.jobToken;
            }else{
                $window.location.pathname = '/cast/offer/' + jobDetail.jobToken;
            }
          };

          ctrl.checkShowDot = function () {
              if (ctrl.draftList && ctrl.draftList.length !== 0) {
                  const check = ctrl.draftList.some((item) => {
                      return (item.status == 2 || item.status == 3 || item.status == 4) && !item.view
                  })
                  return check;
              }
              return false
          }

          // エントリー詳細画面
          ctrl.entryDetail = function () {
// HBLAB 20210120 add jobId
              $window.location = '/cast/history/entry/'+ ctrl.jobDetail.jobId;
          };          

          // 戻る
          ctrl.return = function(){
              $window.location.pathname = '/cast/' + (ctrl.jobDetail.canApply ? 'job' : 'history');
          }

          //お仕事完了しているかチェック
          ctrl.jobfixCheck = function (job,offer,subscriber) {
        	  
              var check = false;
              var now = new Date();
              // 募集
              if (job.jobType == 0　&& job.workStartDatetime < now && subscriber != null) {
                  if (subscriber.subscriberStatus == 2 && subscriber.settlementStatus != 0 && !subscriber.reportFlag) {
                      check = true;
                  }
              //指名
              }else if (job.jobType == 1 && job.workStartDatetime < now) {
                  if (offer.status == 10 && !offer.checkCastHasReport && offer.settlementOrderId != null && !offer.approvalPendingFlag) {
                      check = true;
                  }
              }

              return check;
          }
          
          // 稼働開始日以降かチェック
          ctrl.hasStarted = function (job,offer,subscriber) {
              var check = false;
              var now = new Date();
              if(job.workStartDatetime < now.getTime()){
                  check = true;
              }
              if(job.jobType == 0 && subscriber.reportFlag){
            	  check = false;
              }else if(job.jobType == 1 && offer.reportFlag){
            	  check = false;
              }
              return check;
          }

          //掲載開始日以降かチェック
          ctrl.isRecruitmentStart = function (job) {
        	  var check = false;
              var now = new Date();
              if(job.recruitmentStartDatetime <= now.getTime()){
                  check = true;
              }
              return check;
          }

          //掲載開始日以前かチェック
          ctrl.isRecruitmentEnd = function (job) {
        	  var check = false;
              var now = new Date();
              if(job.recruitmentEndDatetime >= now.getTime()){
                  check = true;
              }
              return check;
          }

          // 表示報酬計算
          ctrl.calcFeeCCI = function(fee, tax, ratio, inProduction, taxCode) {
              if (inProduction) {
                if (taxCode) {
                    return Math.floor(fee * (1 + (tax / 100)) * (ratio / 100));
                } else {
                    return Math.floor(fee * (ratio / 100));
                }
              } else {
                if (taxCode) {
                    return Math.floor(fee * (1+(tax / 100)));
                } else {
                    return fee;
                }
              }
          }

          ctrl.calcFee = function(fee, tax, ratio, inProduction){
              if (inProduction) {
                  return Math.floor(fee * (1 + (tax / 100)) * (ratio / 100));
              } else {
                  return Math.floor(fee * (ratio / 100));
              }
          }

        // 指名オファーステータス更新モーダルを開く
        ctrl.openOfferReplyModal = function(offer, status) {
        	$modal.open({
        		templateUrl: 'offer_reply_modal',
        		controller: 'OfferReplyModalController as ctrl',
        		size: 'lg',
        		resolve: {
        			offer : function() {
        				return angular.copy(offer);
        			},
        			status : function() {
        				return angular.copy(status);
        			}
        		}
        	});
        }


        // 指名オファーを断った場合
        ctrl.openOfferRejectModal = function (offer, status) {
            $modal.open({
                templateUrl: 'offer_reject_modal',
                controller: 'OfferRejectModalController as ctrl',
                size: 'lg',
                resolve: {
                    offer: function () {
                        return angular.copy(offer);
                    },
                    status: function () {
                        return angular.copy(status);
                    }
                }
            });
        }
        
        //明細書画面
        ctrl.openPaymentDetailPage = function (job) {
            $window.location.pathname = '/cast/payment/detail/' + job.jobToken;
        }
  }]);
})();
