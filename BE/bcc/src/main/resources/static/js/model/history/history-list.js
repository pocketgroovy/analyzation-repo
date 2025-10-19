(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.controller('HistoryListController',["$scope", '$localStorage' , "prefectureValue", "historyListResource", "$filter", "passLevel", "subscriberResource", "errorHandler", "$window", "$modal", "$location","$timeout", "paymentRecordResource", "paymentHistoryResource",
    function($scope, $localStorage, prefectureValue, historyListResource, $filter, passLevel, subscriberResource ,errorHandler, $window, $modal, $location,$timeout, paymentRecordResource, paymentHistoryResource){
        var ctrl = this;
        $scope.$storage = $localStorage;
        ctrl.passLevel = passLevel;

        //localStorageを初期化
        $scope.$storage = $localStorage.$default({
          job: null
        });

        ctrl.searchStatusSelect = {0: "すべて"};
        ctrl.isDisabledSelect = true;

        ctrl.jobTypeColumns = {
            0 : "すべて",
            1 : "募集",
            2 : "指名"
        };

        ctrl.subscriberStatusColumns = {
            0 : "すべて",
            1 : "応募中",
            2 : "検討中",
            3 : "決済待ち",
            4 : "起用確定",
            5 : "不採用"
         };

        ctrl.offerStatusColumns = {
            0 : "すべて",
            1 : "回答待ち",
            2 : "辞退",
            3 : "キャスト検討中",
            4 : "承諾（選考待ち）",
            5 : "成立（合格）",
            6 : "不成立"
        };

        ctrl.sortTypes = {
            //値は仮設定
            0 : "降順",
            1 : "昇順"
        };

        ctrl.search = {
                column : null,
                value : null
        };

        ctrl.dateNow = new Date();

        ctrl.isDisplayPaymentRecord = false;
        ctrl.initDisplayPaymentRecord = function() {
        	paymentRecordResource.isExist({
            }, function (data) {
            	ctrl.isDisplayPaymentRecord = data.result;
            }, function (err) {
                errorHandler.castUiHandle(err);
            });
        }

        // ステータス表示
        ctrl.statusCondition = null;
        ctrl.statusRecruit = function (status, settlementOrderId, settlementStatus) {
            switch( status ) {
                case 0: ctrl.statusCondition = '応募中'; break;
                case 2: ctrl.statusCondition = (settlementStatus != 0 && settlementOrderId != null) ? '起用確定' : '決済待ち'; break;
                case 3: ctrl.statusCondition = '検討中'; break;
                case 4: ctrl.statusCondition = '不採用'; break;
            }
            return ctrl.statusCondition;
        }

        ctrl.statusNominate = function (status, recruitmentEndDatetime) {
            switch (status) {
                case 2:
                    ctrl.statusCondition = '不成立';
                    break;
                case 3:
                    ctrl.statusCondition = '辞退';
                    break;
                case 4:
                    ctrl.statusCondition = '不成立';
                    break;
                case 6:
                    if (recruitmentEndDatetime < ctrl.dateNow) {
                        ctrl.statusCondition = '回答期限切れ';
                    } else {
                        ctrl.statusCondition = '回答待ち';
                    }
                    break;
                case 7:
                    ctrl.statusCondition = 'キャスト検討中';
                    break;
                case 8:
                    ctrl.statusCondition = '承諾（選考待ち）';
                    break;
                case 9:
                    ctrl.statusCondition = '承諾中/合格候補';
                    break;
                case 10:
                    ctrl.statusCondition = '成立（合格）';
                    break;
            }
            return ctrl.statusCondition;
        }

        ctrl.statusRecruitClass = function (status, settlementOrderId, settlementStatus) {
            var className = '';
            switch( status ) {
                case 0: className = 'status-white'; break;
                case 2: className = (settlementStatus != 0 && settlementOrderId != null) ? 'status-green' : 'status-white'; break;
                case 3: className = 'status-green'; break;
                case 4: className = 'status-gray'; break;
            }
            return className;
        }
        ctrl.statusNominateClass = function (status) {
            var className = '';
            switch( status ) {
                case 2: className = 'status-gray'; break;
                case 3: className = 'status-gray'; break;
                case 4: className = 'status-gray'; break;
                case 6: className = 'status-white'; break;
                case 7: className = 'status-white'; break;
                case 8: className = 'status-orange'; break;
                case 9: className = 'status-orange'; break;
                case 10: className = 'status-orange'; break;
            }
            return className;
        }

        ctrl.isDisable = function(job) {
            var check = false;
            if (job.jobType == 0) {
                if (job.SubscriberStatus == 4) {
                    check = true;
                }
            } else if(job.jobType == 1) {
                if (job.Status < 5) {
                    check = true;
                }
            }
            return check;
        }

        ctrl.isDisableNotComplete = function(job) {
            var flag = false;
            var today = new Date().getTime();

            if (ctrl.searchType !== 2 && job.settlementOrderId !== null && job.reporterType === 0) {
                if (job.jobType === 0 && job.subscriberStatus === 2 && today >= job.workStartDateTime) {
                    flag = true;
                } else if (job.jobType === 1 && today >= job.workStartDateTime) {
                    flag = true;
                }
            }

            return flag;
        }


        ctrl.isDisableSpecification = function(job, agencyCode) {
            var flag = false;

            if(job?.cancelStatus === "APPROVE") {
                return false;
            }
            if (job.clientId === 38139) {
                return false;
            }
            if (!agencyCode && ctrl.searchType != 1 && job.reporterType == 2) {
                if (job.jobType == 0 && job.settlementOrderId != 0 && job.subscriberStatus== 2) {
                    flag = true;
                } else if(job.jobType == 1 && job.settlementOrderId != 0 && job.status== 10) {
                    flag = true;
                }
            }
            return flag;
        }

        /**
         * ジャンルとリージョンを検索条件に追加
         */
        ctrl.addSearchValue = function(genre, region) {
            ctrl.genre = genre;
            ctrl.region = region;
        }

        /**
         * 検索条件設定
         */
        ctrl.searchWithCondition = function(type) {
            if (type == 'genre') {
                $window.location.href = '/cast/job/search/refine?genre=' + ctrl.genre + '&region=' + ctrl.region + '&type=genre';
            } else if (type == 'region') {
                $window.location.href = '/cast/job/search/refine?genre=' + ctrl.genre + '&region=' + ctrl.region + '&type=region';
            }
        }

        // タブ切り替え時の検索
        ctrl.searchByType = function(searchType) {
            ctrl.page.number = 1;
            ctrl.searchType = searchType;
            ctrl.search.value = null;
            if (ctrl.sortType == 1) {
                ctrl.order = "asc";
            }else if (ctrl.sortType == 0) {
                ctrl.order = "desc";
            }else {
                ctrl.order = null;
            }

            if (ctrl.jobType == "") {
                ctrl.jobType = null;
            }

            //HBLAB 20210516 show payment history
            if (searchType == 4) {
                ctrl.loadPaymentHistory();
            } else {
                ctrl.load();
            }
        };

        ctrl.loadPaymentHistory = function () {
            paymentHistoryResource.getPage({
                number: ctrl.page.number - 1,
                size: ctrl.page.size,
                jobType: ctrl.jobType,
                searchColumn : ctrl.search.column,
                searchValue : ctrl.search.value,
                order : ctrl.order,
                searchType: ctrl.searchType
            }, function (data) {
                ctrl.page = data;
                ctrl.page.number++;
            }, function (err) {
                errorHandler.castUiHandle(err);
            });
        };

        // ページ変換
        // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
        ctrl.load = function () {
          historyListResource.getPage({
                number: ctrl.page.number - 1,
                size: ctrl.page.size,
                jobType: ctrl.jobType,
                searchColumn : ctrl.search.column,
                searchValue : ctrl.search.value,
                order : ctrl.order,
                searchType: ctrl.searchType
            }, function (data) {
                ctrl.page = data;
                ctrl.page.number++;
            }, function (err) {
                errorHandler.castUiHandle(err);
            });
        };

        // 検索時設定
        ctrl.search = function () {
            ctrl.search.column = "subscriberStatus";
            ctrl.search.value = ctrl.subscriberStatus;
            if (ctrl.sortType == 1) {
                ctrl.order = "asc";
            }else if (ctrl.sortType == 0) {
                ctrl.order = "desc";
            } else {
                ctrl.order = null;
            }
            ctrl.page.number = 1;
            ctrl.load();
        };

        // 履歴詳細画面
        ctrl.nextDetail = function (jobType, job) {
            if (jobType == 0) {
                $window.location.pathname = '/cast/history/job/' + job.jobToken;
            } else if (jobType == 1) {
                $window.location.pathname = '/cast/history/offer/' + job.offerToken;
            }
        };

        // 明細書画面
        ctrl.changePaymentDetail = function (jobType, job) {
            if (jobType == 0) {
                $window.open( "/cast/payment/detail/" + job.jobToken, "_blank" ) ;
            } else if (jobType == 1) {
                $window.open( "/cast/payment/detail/" + job.offerJobToken, "_blank" ) ;
            }
        };

        ctrl.showPaymentDetail = function (paymentStatementId) {
            window.open('/cast/payment/statement/' + paymentStatementId, '_blank').focus();
        };

        ctrl.cancelByCast = function (job) {
            return job?.cancelType === "CAST" && job?.cancelStatus === "APPROVE";
        }
        ctrl.cancelByClient = function (job) {
            return job?.cancelType === "CLIENT" && job?.cancelStatus === "APPROVE";
        }

        ctrl.checkHideButton = function (job)  {
        if(!job?.cancelType) {
            return false;
        }
        return job?.cancelStatus === "APPROVE" || job?.cancelStatus === "WAIT";
        }
        // 完了報告画面
        ctrl.changeReport = function (job) {
            $scope.$storage.job = job;
            // 完了報告から仕事詳細に遷移できるようurlを設定
          　if (job.jobType == 0) {
        	  　$scope.$storage.job.jobDetailUrl = '/cast/history/job/' + job.jobToken;
        	  　$scope.$storage.job.MessageUrl = '/cast/message/job/' + job.subscriberId;
            } else if (job.jobType == 1) {
            	$scope.$storage.job.jobDetailUrl = '/cast/history/offer/' + job.offerToken;
            	$scope.$storage.job.MessageUrl = '/cast/message/offer/' + job.offerId;
            }

            $timeout(function () {
              $window.location.pathname = '/cast/report/';
            },1000);
        };

// HBLAB 20210120  back to history list
        ctrl.gotoHistoryInit= function () {
            if($scope.$storage.searchType == 3){
                $scope.$storage.searchType = null
                ctrl.searchByType(3);
            }
        }

        ctrl.onJobTypeChange = function () {
            ctrl.subscriberStatus = "0";
            if (ctrl.jobType === "0") {
                ctrl.isDisabledSelect = true;
                ctrl.searchStatusSelect = {0: "すべて"};
            } else {
                ctrl.isDisabledSelect = false;
                if (ctrl.jobType === "1") ctrl.searchStatusSelect = ctrl.subscriberStatusColumns;
                else ctrl.searchStatusSelect = ctrl.offerStatusColumns;
            }
            ctrl.search();
        };

      }]);
})();
