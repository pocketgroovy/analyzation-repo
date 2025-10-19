(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('offerNotificationController', 
        ['$scope', '$modal', 'jobPrefectureUtil', 'enterpriseOfferTypeValueResource','offerNominationResource', 'messageResource', '$window', '$localStorage', '$http',
            function($scope, $modal, jobPrefectureUtil, enterpriseOfferTypeValueResource, offerNominationResource, messageResource, $window, $localStorage, $http) {
                let ctrl = this;
                ctrl.nowDate = new Date().getTime();
                ctrl.sortColumn = 'registerDatetime';
                ctrl.refineValue = '';
                $scope.$storage = $localStorage;
                ctrl.init = function(page) {
                    ctrl.page = page;
                    ctrl.page.number ++;
                };
                
                // 未回答かどうか
                ctrl.isUnAnswered = function (job) {
                    return job.status == 6;
                }
                
                // オファーステータスラベル取得
                ctrl.offerStatusLabel = function (status, end_date) {
                    switch (status) {
                        case 2:
                        case 4:
                            return "不成立";
                        case 3:
                            return "辞退";
                        case 6:
                            if (end_date < ctrl.nowDate) {
                                return "回答期限切れ";
                            } else {
                                return "回答待ち";
                            }
                        case 7:
                            return "キャスト検討中";
                        case 8:
                            return "承諾（選考待ち）";
                        case 9:
                            return "検討中";
                        case 10:
                            return "成立（合格）";
                    }
                }
                
                // 有効期限切れかどうか
                ctrl.isExpiredAnswer = function(recruitmentEndDatetime) {
                    return recruitmentEndDatetime < ctrl.nowDate;
                }
                
                // 絞り込み
                ctrl.refine = function(value) {
                    ctrl.page.number = 1;
                    ctrl.refineValue = value;
                    ctrl.getOffeNominationListPage();
                };
                
                // 並び替え
                ctrl.sort = function(sortColumn) {
                    ctrl.page.number = 1;
                    ctrl.sortColumn = sortColumn;
                    ctrl.getOffeNominationListPage();
                };


                /**
                 * ページ切り替え
                */
                ctrl.changePagination = function () {
                    ctrl.getOffeNominationListPage();
                }
                
                ctrl.getOffeNominationListPage = function() {
                    offerNominationResource.getListPage({
                        pageNumber: ctrl.page.number,
                        sortColumn: ctrl.sortColumn,
                        offerStatus: ctrl.refineValue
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
                
                // 詳細画面
                ctrl.openJobDetailModal = function (job) {

                    ctrl.jobChoose = job;
                    $http.get('/enterprise/api/has-tax-code/').then(function (res){
                        ctrl.hasTaxCode = res.data;
                    });

                    $modal.open({
                        templateUrl: 'modal_offer',
                        controller: 'offerNominationDetailController as ctrl',
                        size: 'max900',
                        resolve: {
                            jobId : function () {
                                return angular.copy(job.jobId);
                            },
                            userId : function () {
                                return angular.copy(job.userId);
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
                };

                ctrl.clickDisibleTag = function () {
                    var disableWarnings =  $scope.$storage.disableWarning;
                    if(!disableWarnings){
                        disableWarnings = [];
                    }
                    var obj = { id : 'disableWarning' + ctrl.jobChoose.jobToken + ctrl.jobChoose.offerId , value : true};
                    var oldData = disableWarnings.filter(function(warnning) {
                        if(warnning.id !== 'disableWarning' + ctrl.jobChoose.jobToken + ctrl.jobChoose.offerId){
                            return warnning;
                        }
                    });
                    disableWarnings = oldData;
                    disableWarnings.push(obj);
                    $scope.$storage.disableWarning = disableWarnings;
                };

                ctrl.closeModal = function($event){
                    if( !$event || $('#modalContent').has($event.target).length === 0 ){
                        $('#myModal').css('display','none');
                    }
                };

                ctrl.calcFee = function(fee, tax) {
                    return Math.floor(fee * (1 + (tax / 100)));
                }
            }
        ]);
})();
