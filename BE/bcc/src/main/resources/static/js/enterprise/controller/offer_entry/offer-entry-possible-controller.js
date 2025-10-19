(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('OfferEntryPossibleController', 
        ['$scope', '$modal', 'jobPrefectureUtil', 'enterpriseOfferTypeValueResource','offerEntryPossibleResource', '$http',
            function($scope, $modal, jobPrefectureUtil, enterpriseOfferTypeValueResource, offerEntryPossibleResource, $http ) {
                let ctrl = this;
                ctrl.nowDate = new Date().getTime();
                ctrl.sortColumn = 'registerDatetime';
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
                ctrl.init = function(page,listOfferType) {
                    ctrl.page = page;
                    ctrl.page.number ++;
                    for(var i = 0 ; i < listOfferType.length ; i++){
                        var offerTypes = {};
                        offerTypes["value"] = listOfferType[i].value;
                        offerTypes["name"] = listOfferType[i].label;
                        offerTypes["checkFlg"] = false;
                        ctrl.offerTypeList[i] = offerTypes;
                    }
                };




                // リセット
                ctrl.reset = function () {

                    ctrl.offerTypeList.forEach( function( offerType ) {
                        offerType.checkFlg = false;
                    });
                    ctrl.searchOfferTypeList = [];
                    ctrl.area = null;
                    ctrl.page.number = 1;
                    ctrl.getPage();
                }
                                                                
                // 検索
                ctrl.search = function() {
                    ctrl.page.number = 1;
                    ctrl.searchOfferTypeList = [];
                    ctrl.offerTypeList.forEach( function( offerType ) {
                        if (offerType.checkFlg) {
                            ctrl.searchOfferTypeList.push(offerType.value);
                        }
                    });
                    ctrl.getPage();
                };
                
                // 並び替え
                ctrl.sort = function(sortColumn) {
                    ctrl.page.number = 1;
                    ctrl.sortColumn = sortColumn;
                    ctrl.getPage();
                };

                const allSpan = document.getElementById('allSpan');
                const recommendSpan = document.getElementById('recommendSpan');

                ctrl.filterAll = function () {
                    allSpan.classList.remove('inactive');
                    recommendSpan.classList.add('inactive');

                    ctrl.page.number = 1;
                    ctrl.filter = null;
                    ctrl.getPage();
                };

                ctrl.filterOpenForRecommend = function () {
                    recommendSpan.classList.remove('inactive');
                    allSpan.classList.add('inactive');

                    ctrl.page.number = 1;
                    ctrl.filter = "openForRecommend";
                    ctrl.getPage();
                };

                /**
                 * ページ切り替え
                */
                ctrl.changePagination = function () {
                    ctrl.getPage();
                }
                
                ctrl.getPage = function() {
                    offerEntryPossibleResource.getListPage({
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
                ctrl.openJobDetailModal = function (job) {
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
                }

            }
        ]);
})();
