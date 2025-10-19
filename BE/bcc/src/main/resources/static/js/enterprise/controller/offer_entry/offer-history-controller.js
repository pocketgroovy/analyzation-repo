(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('OfferHistoryController',
        ['$scope', '$modal', 'jobPrefectureUtil', 'enterpriseOfferTypeValueResource','offerHistoryResource', 'modelReportResource', 'errorHandler', '$http',
            function($scope, $modal, jobPrefectureUtil, enterpriseOfferTypeValueResource, offerHistoryResource, modelReportResource, errorHandler, $http) {
                let ctrl = this;
                ctrl.nowDate = new Date().getTime();
                ctrl.filterJobType = null;
                ctrl.filterStatus = null;

                const CAST_STATUS_UNSUCCESS = "不成立";
                const CAST_STATUS_NOT_PASS = "辞退";
                const CAST_STATUS_NOT_EXPRIED = "回答待ち";
                const CAST_STATUS_EXPRIED = "回答期限切れ";
                const CAST_STATUS_SUBSTITUTE = "キャスト検討中";
                const CAST_STATUS_UNSETTLED = "承諾（選考待ち）";
                const CAST_STATUS_CONSIDER = "キャスト検討中";
                const CAST_STATUS_SETTLED = "成立（合格）";
                const CANCEL_BY_CAST  = "キャスト都合キャンセル";
                const CANCEL_BY_CLIENT = "クライアント都合キャンセル";

                // hblab add 01/04/2021


                var offerType = {};
                enterpriseOfferTypeValueResource.query({}, function (response) {
                    for(var i = 0 ; i < response.length ; i++){
                        offerType[response[i].value] = response[i].tagName;
                    }
                });
                // end hblab add 01/04/2021
                ctrl.offerTypeList = [];

                ctrl.searchOfferTypeList = [];

                // 初期処置
                ctrl.init = function(page) {
                    ctrl.page = page;
                    ctrl.page.number ++;
                };

                ctrl.canReport = function (workStartDatetime) {
                    let now = new Date();
                    return now > workStartDatetime;
                };

                ctrl.filterByJobType = function(jobType) {
                    ctrl.page.number = 1;
                    ctrl.filterJobType = jobType;
                    ctrl.getPage();
                };

                ctrl.filterByStatus = function(status) {
                    ctrl.page.number = 1;
                    ctrl.filterStatus = status;
                    ctrl.getPage();
                };

                /**
                 * ページ切り替え
                */
                ctrl.changePagination = function () {
                    ctrl.getPage();
                }
                
                ctrl.getPage = function() {
                    offerHistoryResource.getListPage({
                        pageNumber: ctrl.page.number,
                        jobType: ctrl.filterJobType,
                        statusNumber: ctrl.filterStatus,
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
                
                // オファータイプラベル取得
                ctrl.getOfferTypeLabel = function(type) {
                    return offerType[type];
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
                                return angular.copy(job.modelId);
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
                    });
                };

                ctrl.offerStatusLabel = function(jobType, status) {
                    if (status == 2 || status == 3 || status == 4) {
                        return "不合格";
                    }

                    if (status == 6) {
                        return "未回答";
                    }

                    if (status == 7 || status == 8 || status == 9) {
                        return "検討中";
                    }

                    if (status == 10) {
                        return "成立";
                    }

                    return "";
                };

                ctrl.openReportModal = function (job) {
                    var $modalInstance = $modal.open({
                        templateUrl: 'modal_report_for_model',
                        controller: 'ReportForModelController as ctrl',
                        size: 'max780',
                        resolve: {
                            job : function () {
                                return angular.copy(job);
                            }
                        }
                    });
                    //Hblab 20210121 Reload page according to previous search terms
                    $modalInstance.result.then(function () {
                        ctrl.getPage();
                    }, function () {
                    });
                }

                ctrl.openReportDetailModal = function (job) {
                    modelReportResource.getReport({id: job.reportId}, function (data) {
                        $modal.open({
                            templateUrl: 'modal_confirm_report_for_model',
                            controller: 'ConfirmReportForModelController as ctrl',
                            size: 'max780',
                            resolve: {
                                report : function () {
                                    return angular.copy(data.result)
                                },
                                jobName : function () {
                                    return angular.copy(job.jobName)
                                }
                            }
                        });
                    }, function(err){
                        errorHandler.handle(err);
                    });
                }

                ctrl.getCastStatusLabel = function (status) {
                    return status;
                }

                ctrl.getCastStatusClass = function (status) {
                    switch (status) {
                        case CAST_STATUS_UNSUCCESS:
                        case CAST_STATUS_NOT_PASS:
                            return "cast-status status-unsuccess";
                        case CAST_STATUS_UNSETTLED:
                            return "cast-status status-unsettled";
                        case CAST_STATUS_SETTLED:
                            return "cast-status status-settled";
                        case CANCEL_BY_CAST:
                        case CANCEL_BY_CLIENT:
                            return "cast-status status-cancel";
                        default:
                            return "cast-status status-consider";
                    }
                }

                ctrl.showPaymentDetail = function (job) {
                    window.open(`/enterprise/payment/detail/${job.modelId}/${job.jobId}`, "_blank");
                }
            }
        ]);
})();
