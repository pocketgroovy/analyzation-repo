(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobListController', ['$localStorage','$scope', '$modal', '$q', 'errorHandler', 'jobResource', 'approvalStatus','$rootScope', '$window','googleConversionConfig', '$location', '$timeout', 'bootstrapModal', 'jobStatusDisplayValue', 'jobStatusGuideTextValue', 'clientOfferTypeValueResource', 'jobPrefectureUtil', 'settlementOrderResource', 'modalResolver',
        function($localStorage, $scope, $modal, $q, errorHandler, jobResource, approvalStatus, $rootScope, $window, googleConversionConfig, $location, $timeout, bootstrapModal, jobStatusDisplayValue, jobStatusGuideTextValue, clientOfferTypeValueResource, jobPrefectureUtil, settlementOrderResource, modalResolver) {
            var ctrl = this;
            var now = new Date();
            ctrl.jobStatusDisplayValue = jobStatusDisplayValue;
            ctrl.jobStatusGuideTextValue = jobStatusGuideTextValue;
            ctrl.sortColumn = 'registerDatetime';

            //【UIリニューアル】URLから選択中のタブを取得
            ctrl.tabCode = location.search.substring(5);

            $scope.$storage = $localStorage;

            $scope.substringLink = function(txt){
                var firstLink = "\[link\]";
                var lastLink = "\[\/link\]";
                var substringStr = txt.replace(firstLink , "");
                substringStr = substringStr.replace(lastLink , "");
                return substringStr;
            }

            ctrl.words = function (input, chars) {
                if (isNaN(chars)) return input;
                if (chars <= 0) return '';
                if (input && input.length > chars) {
                    input = input.substring(0, chars);
                    return input + '…';
                }
                return input;
            };

            ctrl.search = {
                    column : null,
                    type : 1,
                    value : null
            };

            ctrl.sort = {
                    column : 'registerDatetime',
                    value : 'desc'
            };

            // js/client/value/配下のJSから取得
            ctrl.approvalStatus = approvalStatus;

            //コンバーションページon
            $rootScope.$on("onConversionPage", function(){
                $window.google_trackConversion(googleConversionConfig);
            }) ;

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
            	jobResource.getPage({
                    number: ctrl.page.number > 0 ? ctrl.page.number - 1 : 0,
                    size: ctrl.page.size,
                    requestNum : (ctrl.tabCode == null || ctrl.tabCode == 0) ? null : ctrl.tabCode,
                    jobType : (ctrl.jobType == null || ctrl.jobType == 0) ? null : ctrl.jobType,
                    searchValue : ctrl.search.value,
                    searchType : ctrl.search.type,
                    searchColumn : ctrl.search.column,
                    sortColumn: ctrl.sort.column,
                    order: ctrl.sort.value
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                });
            };

            // クリア時設定
            ctrl.clear = function () {
                ctrl.tabCode = 0;
                ctrl.jobType = 0;
                ctrl.search.value = null;
                ctrl.search.type = 1;
                ctrl.sort.column = null;
                ctrl.sort.value = null;
                ctrl.page.number = 1;
                ctrl.valueList = null;
                ctrl.load();
            };

            //【UIリニューアル】編集
            ctrl.edit = function(job, flag) {

                if (job.jobType == 0) {
                	if (flag) {
                		$timeout(function(){
                			$window.location.href = '/client/recruitment/' + job.jobToken + '?mode=copy';
                		}, 100)
                	} else {
                		$timeout(function(){
                			$window.location.href = '/client/recruitment/' + job.jobToken + '?mode=edit';
                		}, 100)
                	}
                } else {
                    $timeout(function(){
                        $window.location.href = '/client/cast-offer/1/' + job.jobToken;
                    }, 100)
                }
            }

            //応募者一覧
            ctrl.openSubscriberModal = function(job){
                // どのページからモーダルを開いたかのチェックナンバー
                job.openModalCheckNum = 0; // 0 == /client/job/, 1 == job_detail
                $modal.open({
                    templateUrl: 'job_subscriber_modal',
                    controller: 'JobSubscriberController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(job);
                        }
                    }
                });
            }

            //【UIリニューアル】案件ステータス表示
            ctrl.addJobStatusText = function(job, index) {
                var statusArea = document.getElementById('jobStatus_' + index);
                var statusElem = angular.element(statusArea);

                if (job.jobType == 0) {
                    if (job.jobStatusCode == 1) {
                        // 下書き
                        statusElem.attr('class', 'offer-list_status--white');
                    } else if (job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 11) {
                        // 取下げ / 否認
                        statusElem.attr('class', 'offer-list_status--gray');
                    } else {
                        // 進行中の募集
                        statusElem.attr('class', 'offer-list_status--green');
                    }
                } else {
                    if (job.jobStatusCode == 1) {
                        // 下書き
                        statusElem.attr('class', 'offer-list_status--white');
                    } else if (job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 13 || job.jobStatusCode == 14 || job.jobStatusCode == 11) {
                        // 取下げ / 否認 / 不成立（キャスト） / 不成立（回答期限） / 完了
                        statusElem.attr('class', 'offer-list_status--gray');
                    } else {
                        // 進行中の指名
                        statusElem.attr('class', 'offer-list_status--orange');
                    }
                }
                return ctrl.jobStatusDisplayValue[job.jobStatusCode];
            }

            // 【UIリニューアル】ステータスバー表示
            ctrl.setStatusBarImg = function(job) {
                // 下書き / 事務局取下げ / 事務局否認 / 完了 / 不成立（キャスト） / 不成立（回答期限）
                if (job.jobStatusCode == 1 || job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 11 || job.jobStatusCode == 13 || job.jobStatusCode == 14) {
                    return "status copy 10.png";
                } else {
                    if (job.jobType == 0) {
                        // 稼働開始日後
                        if (job.workStartDatetime < now) {
                            return "status copy 8.png";
                        // 掲載終了日後
                        } else if (job.recruitmentEndDatetime < now) {
                            return "status copy 6.png";
                        // 掲載開始日後
                        } else if (job.recruitmentStartDatetime < now) {
                            return "status copy 4.png";
                        // 申請中～掲載開始
                        } else {
                            return "status copy 2.png";
                        }
                    } else {
                        // 稼働開始日後
                        if (job.workStartDatetime < now) {
                            return "status copy 17.png";
                        // 掲載終了日後
                        } else if (job.recruitmentEndDatetime < now) {
                            return "status copy 15.png";
                        // 掲載開始日後
                        } else if (job.recruitmentStartDatetime < now) {
                            return "status copy 13.png";
                        // 申請中～掲載開始
                        } else {
                            return "status copy 11.png";
                        }
                    }
                }
            }

            // hblab add 01/04/2021
            var offerTypeValue = {};
            clientOfferTypeValueResource.query({}, function (response) {
                for(var i = 0 ; i < response.length ; i++){
                    offerTypeValue[response[i].value] = response[i].tagName;
                }
            });
            // end hblab add 01/04/2021

            //【UIリニューアル】案件タイプ編集
            ctrl.projectType = function (offerType, workPrefectureId) {
                var text = "";
                // オファータイプ
                if (offerType) {
                    text = offerTypeValue[offerType];
                }
                // 稼働都道府県
                if (workPrefectureId) {
                    if (text.length > 0) {
                        text += "・";
                    }
                    text += jobPrefectureUtil.getWorkPrefecturesText(workPrefectureId);
                }
                return text;
            }
            
            ctrl.sort = function(sortColumn,order){
            	ctrl.sort.column = sortColumn;
            	ctrl.sort.value = order;
            	ctrl.page.number = 1;
            	ctrl.load();
            }
            
            ctrl.search = function(){
            	ctrl.page.number = 1;
            	ctrl.load();
            }

            ctrl.checkAnnounced = (job) => {
                const now = new Date().getTime()
                let inputTime = job.selectionAnnouncement
                const weekTime = 8 * 24 * 60 * 60 * 1000
                if (now > (inputTime + weekTime)) return false
                return true
              }

            //【UIリニューアル】案件詳細画面
            ctrl.openDetailPage = function(displayType, job) {
                if (displayType == 1) {
                    $scope.$storage.displayDetailMode = 1;
                }else if (displayType == 2) {
                    $scope.$storage.displayDetailMode = 2;
                }else {
                    $scope.$storage.displayDetailMode = 0;
                }
                $timeout(function(){
                    sessionStorage.setItem("onReload", "false");
                    $window.location.pathname = 'client/job/' + job.jobToken;
                },500)
            };

            //【UIリニューアル】決済詳細画面遷移
            ctrl.openJobSettlementDetailModal = function (job) {
                $modal.open({
                    templateUrl: 'settlement_detail_modal',
                    controller: 'JobSettlementDetailsController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(job);
                        },
                        settlement : modalResolver.resolve(function(){
                            if(job.jobType == 0){
                                return settlementOrderResource.getCaluculateJob({id : job.id});
                            }else{
                                return settlementOrderResource.getCaluculateOffer({id : job.id});
                            }
                        })
                    }
                });
            }

            //【UIリニューアル】完了報告画面遷移
            ctrl.openJobReportPage = function(jobToken) {
                $timeout(function(){
                    $window.location.pathname = 'client/job/report/' + jobToken;
                },500)
            }
            
          //helpモーダルを生成
            ctrl.openHelpModal = function(){
                bootstrapModal.help('<img src="/images/model/client-icon.png" style="width:100%" alt=""/>',null,"アイコンの説明",0,0).result.then(function () {
                });
            }

            //案件削除
            ctrl.deleteJob = function (Job) {
                jobResource.postDeleteJob({ 
                    id: Job.id, 
                    },
                    function (data) {
                        bootstrapModal.alert('案件を削除しました。').result.then(function () {
                            if(data.result == true){
                                ctrl.counts = data.counts;
                                ctrl.load();
                            }
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                    }
                );
            }
            
        }
    ]);
})();