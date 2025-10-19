(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('OfferTopController', ['$localStorage','$scope', '$modal', '$q', 'jobResource', 'approvalStatus','$rootScope', '$window','googleConversionConfig', '$location', '$timeout', 'bootstrapModal', 'jobStatusDisplayValue', 'jobStatusGuideTextValue', 'enterpriseOfferTypeValueResource', 'jobPrefectureUtil', 'settlementOrderResource', 'modalResolver', 'jobDetailResource', 'reportResource', 'errorHandler', 'urlSmallService',
        function($localStorage, $scope, $modal, $q, jobResource, approvalStatus, $rootScope, $window, googleConversionConfig, $location, $timeout, bootstrapModal, jobStatusDisplayValue, jobStatusGuideTextValue, enterpriseOfferTypeValueResource, jobPrefectureUtil, settlementOrderResource, modalResolver, jobDetailResource, reportResource, errorHandler, urlSmallService) {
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

            // hblab add 01/04/2021
            var offerTypeValue = {};
            enterpriseOfferTypeValueResource.query({}, function (response) {
                for(var i = 0 ; i < response.length ; i++){
                    offerTypeValue[response[i].value] = response[i].tagName;
                }
            });
            // end hblab add 01/04/2021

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
                    searchColumn : ctrl.search.column,
                    searchType : ctrl.search.type,
                    sortColumn: ctrl.sort.column,
                    order: ctrl.sort.value
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    // errorHandler.handle(err);
                });
            };

            // 検索時設定
            ctrl.search = function () {
                ctrl.search.requestNum = ctrl.search.requestNum;
                ctrl.search.jobName = ctrl.search.jobName;
                ctrl.sort.column = null;
                ctrl.sort.value = null;
                ctrl.page.number = 1;
                ctrl.load();
            };

            // クリア時設定
            ctrl.clear = function () {
                ctrl.tabCode = 0;
                ctrl.jobType = 0;
                ctrl.search.value = null;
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
                			$window.location.href = '/enterprise/offer-recruit/' + job.jobToken + '?mode=copy';
                		}, 100)
                	} else {
                		$timeout(function(){
                			$window.location.href = '/enterprise/offer-recruit/' + job.jobToken + '?mode=edit';
                		}, 100)
                	}
                } else {
                    $timeout(function(){
                        $window.location.href = '/enterprise/offer-nominate/1/' + job.jobToken;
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
                        statusElem.attr('class', 'prt-offerlist__statuslabel prt-offerlist__statuslabel--white');
                    } else if (job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 11) {
                        // 取下げ / 否認
                        statusElem.attr('class', 'prt-offerlist__statuslabel prt-offerlist__statuslabel--disabled');
                    } else {
                        // 進行中の募集
                        statusElem.attr('class', 'prt-offerlist__statuslabel prt-offerlist__statuslabel--green');
                    }
                } else {
                    if (job.jobStatusCode == 1) {
                        // 下書き
                        statusElem.attr('class', 'prt-offerlist__statuslabel prt-offerlist__statuslabel--white');
                    } else if (job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 13 || job.jobStatusCode == 14 || job.jobStatusCode == 11) {
                        // 取下げ / 否認 / 不成立（キャスト） / 不成立（回答期限） / 完了
                        statusElem.attr('class', 'prt-offerlist__statuslabel prt-offerlist__statuslabel--disabled');
                    } else {
                        // 進行中の指名
                        statusElem.attr('class', 'prt-offerlist__statuslabel prt-offerlist__statuslabel--yellow');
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
            
            // オファータイプ
            ctrl.getOfferTypeName = function (offerType) {                
                var text = "";
                if (offerType) {
                    text = offerTypeValue[offerType];
                }
                return text;
            }

            // 稼働都道府県
            ctrl.getWorkPrefectureName = function (workPrefectureId) {
                var text = "";
                if (workPrefectureId) {
                    text = jobPrefectureUtil.getWorkPrefecturesText(workPrefectureId);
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
            	ctrl.valueList = ctrl.search.value;
            	ctrl.load();
            }

            //【UIリニューアル】決済詳細画面遷移
            ctrl.openJobSettlementDetailModal = function (job) {

                $modal.open({
                    templateUrl: 'modal_settlement_confirm',
                    controller: 'JobSettlementConfirmController as ctrl',
                    size: 'max600',
                    resolve: {
                        job: function () {
                            return angular.copy(job);
                        },
                        credit: function () {
                            return angular.copy(null);
                        },
                        typeId : function () {
                            return angular.copy(ctrl.typeId);
                        },
                        settlement: modalResolver.resolve(function () {
                            if (job.jobType == 0) {
                                return settlementOrderResource.getCaluculateJob({ id: job.id });
                            } else {
                                return settlementOrderResource.getCaluculateOffer({ id: job.id });
                            }
                        })
                    }
                });
            }

            //【UIリニューアル】完了報告画面遷移
            ctrl.openJobReportPage = function (jobToken) {

                reportResource.getPage({ jobToken: jobToken }, function (data) {

                    $modal.open({
                        templateUrl: 'modal_job_report',
                        controller: 'JobReportController as ctrl',
                        size: 'max900',
                        resolve: {
                            jobDetailMap: function () {
                                return data;
                            }
                        }
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });

            }


            // メッセージボタン押下
            ctrl.clickMessage = function (job, displayType) {
                $scope.$storage.displayMessageMode = 1;
                ctrl.openOfferDetailModal(job, displayType);
            }


            //案件削除
            ctrl.deleteJob = function (Job){
                jobResource.postDeleteJob({ 
                    id: Job.id
                    },
                    function (data) {
                        bootstrapModal.alert('案件を削除しました。').result.then(function () {
                            if(data.result == true){
                                ctrl.load();
                            }
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                    }
                );
            }

                        
            // オファー詳細モーダル
            ctrl.openOfferDetailModal = function (job, displayType) {

                if (displayType == 1) {
                    $scope.$storage.displayDetailMode = 1;
                } else {
                    $scope.$storage.displayDetailMode = 0;
                }

                jobDetailResource.getPage({ jobToken: job.jobToken }, function (data) {

                    var $modalInstance = $modal.open({
                        templateUrl: 'modal_offerdetail',
                        controller: 'JobDetailController as ctrl',
                        size: 'max1300',
                        resolve: {
                            jobDetailMap : function () {
                                return data;
                            },
                            offerType : function () {
                                return angular.copy(offerTypeValue);
                            }
                        }
                    });

                    //Hblab 20210121 Reload page according to previous search terms
                    $modalInstance.result.then(function () {

                    }, function () {
                        let urlWithoutHash = window.location.href.split('#')[0];
                        let urlObj = new URL(urlWithoutHash);
                        let searchParams = urlObj.searchParams;

                        let reload = false;

                        if (searchParams.has("redirect")) {
                            searchParams.delete("redirect");
                            reload = true;
                        }

                        if (searchParams.has("report")) {
                            searchParams.delete("report");
                            reload = true
                        }

                        if (searchParams.has("post")) {
                            searchParams.delete("post");
                            reload = true
                        }

                        let newUrl = urlObj.toString();
                        $scope.$storage.displayMessageMode = 0;
                        $scope.$storage.displayCastDetailMode = 0

                        // Replace the current URL without refreshing the page
                        if(reload){
                            window.location.href = newUrl;
                        }else {
                            ctrl.load();
                        }

                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });

                ctrl.changeUrlImageToIcon = function (url) {
                    urlSmallService.changeUrlImageToIcon(url);
                }

            }

            const urlSearchParams = new URLSearchParams(window.location.search);
            ctrl.isRedirect = urlSearchParams.get("redirect");
            if (ctrl.isRedirect) {
                ctrl.openOfferDetailModal(JSON.parse(localStorage.messageDetail), 1)
            }

        }
    ]);
})();