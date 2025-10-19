(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('OfferEntryAlreadyController', 
        ['$scope', '$modal', 'jobPrefectureUtil', 'enterpriseOfferTypeValueResource','offerEntryAlreadyResource', '$http',
            function($scope, $modal, jobPrefectureUtil, enterpriseOfferTypeValueResource, offerEntryAlreadyResource, $http) {
                let ctrl = this;
                ctrl.nowDate = new Date().getTime();
                ctrl.sortColumn = 'registerDatetime';

                // 初期処置
                ctrl.init = function(page) {
                    ctrl.page = page;
                    ctrl.page.number ++;
                };

                                                                
                // 検索
                ctrl.search = function() {
                    ctrl.page.number = 1;
                    ctrl.getPage();
                };
                
                // 並び替え
                ctrl.sort = function(sortColumn) {
                    ctrl.page.number = 1;
                    ctrl.sortColumn = sortColumn;
                    ctrl.getPage();
                };

                /**
                 * ページ切り替え
                */
                ctrl.changePagination = function () {
                    ctrl.getPage();
                }
                
                ctrl.getPage = function() {
                    offerEntryAlreadyResource.getListPage({
                        pageNumber: ctrl.page.number,
                        sortColumn: ctrl.sortColumn,
                        filterColumn: ctrl.filterColumn
                    }, function (data) {
                        ctrl.page = data;
                        ctrl.page.number++;
                    }, function (err) {
                        // errorHandler.handle(err);
                    });
                };
                
                // 稼働都道府県表示
                ctrl.getWorkPrefectures = function(workPrefectureId) {
                    var text = "";
                    if (workPrefectureId) {
                        text = jobPrefectureUtil.getWorkPrefecturesText(workPrefectureId);
                    };
                    return text;
                }
                // hblab add 01/04/2021
                var offerType = {};
                enterpriseOfferTypeValueResource.query({}, function (response) {
                    for(var i = 0 ; i < response.length ; i++){
                        offerType[response[i].value] = response[i].tagName;
                    }
                });
                // end hblab add 01/04/2021

                // オファータイプラベル取得
                ctrl.getOfferTypeLabel = function(type) {
                    return offerType[type];
                }
                
                // ステータスラベル
                ctrl.getStatusLabel = function(job) {
                    if(job.reportCount > 0 && job.reportCount == (job.entryCount - job.rejectCount)) {
                        return "完了";
                    } else if (job.confirmCount > 0) {
                        return "起用確定";
                    } else if (job.rejectCount > 0 && 0 == (job.entryCount - job.rejectCount)) {
                        return "エントリー終了";
                    } else {
                        return "エントリー済み";
                    }
                }

                // 詳細画面
                ctrl.openDetailPage = function (job) {
                    $http.get('/enterprise/api/has-tax-code/').then(function (res){
                        ctrl.hasTaxCode = res.data;
                    });
                    var $modalInstance = $modal.open({
                        templateUrl: 'modal_offer',
                        controller: 'offerNominationDetailController as ctrl',
                        size: 'max900',
                        resolve: {
                            jobId : function () {
                                return angular.copy(job.jobId);
                            },
                            userId : function () {
                                return null;
                            },
                            jobType : function () {
                                return angular.copy(job.jobType);
                            },
                            listOfferType : function () {
                                return angular.copy(offerType);
                            },
                            hasTaxCode : function () {
                                return ctrl.hasTaxCode;
                            }
                        }
                    });
                    //Hblab 20210121 Reload page according to previous search terms
                    $modalInstance.result.then(function () {

                    }, function () {
                        ctrl.getPage();
                    });
                };
                ctrl.calcFee = function(fee, tax) {
                    return Math.floor(fee * (1 + (tax / 100)));
                };
               
            }
        ]);
})();
