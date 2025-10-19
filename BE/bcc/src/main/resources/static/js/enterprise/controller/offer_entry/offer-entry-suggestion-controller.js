(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('OfferEntrySuggestionController',
        ['$scope', '$modal', 'jobPrefectureUtil', 'enterpriseOfferTypeValueResource', 'offerEntrySuggestionResource', '$http', '$rootScope',
            function ($scope, $modal, jobPrefectureUtil, enterpriseOfferTypeValueResource, offerEntrySuggestionResource, $http, $rootScope) {
               
                let ctrl = this;
                ctrl.nowDate = new Date().getTime();
                ctrl.sortColumn = 'registerDatetime';
                
                $rootScope.sharedData = "Data shared from Controller1";
                ctrl.isConfirmAction = true;
                var offerType = {};
                enterpriseOfferTypeValueResource.query({}, function (response) {
                    for (var i = 0; i < response.length; i++) {
                        offerType[response[i].value] = response[i].tagName;
                    }
                });
                ctrl.searchOfferTypeList = [];

                // 初期処置
                ctrl.init = function (page) {
                    ctrl.page = page;
                    ctrl.page.number++;
                };

                
                // 並び替え
                ctrl.sort = function (sortColumn) {
                    ctrl.page.number = 1;
                    ctrl.sortColumn = sortColumn;
                    ctrl.getPage();
                };

                /**
                 * ページ切り替え
                 */
                ctrl.changePagination = function () {
                    ctrl.getPage();
                };

                ctrl.getPage = function () {
                    offerEntrySuggestionResource.getListPage({
                        pageNumber: ctrl.page.number,
                        sortColumn: ctrl.sortColumn,
                        area: ctrl.area,
                        offerTypeList: ctrl.searchOfferTypeList,
                        filter: ctrl.filter
                    }, function (data) {
                        ctrl.page = data;
                        ctrl.page.number++;
                    }, function (err) {
                        // errorHandler.handle(err);
                    });
                };

                // 稼働都道府県表示
                ctrl.getWorkPrefectures = function (workPrefectureId) {
                    var text = "";
                    if (workPrefectureId) {
                        text = jobPrefectureUtil.getWorkPrefecturesText(workPrefectureId);
                    };
                    return text;
                };

                // オファータイプラベル取得
                ctrl.getOfferTypeLabel = function (type) {
                    return offerType[type];
                };


                // 詳細画面
                ctrl.openJobDetailModal = function (job, event) {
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
                    $modalInstance.result.then(function () {
                    }, function () {
                        ctrl.getPage();
                    });
                };

                ctrl.confirmSuggest = function ($event) {
                    $event.stopPropagation()
                }
            }
        ]);
})();
