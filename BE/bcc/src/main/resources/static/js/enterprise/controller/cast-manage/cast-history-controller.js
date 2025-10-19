(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('CastHistoryController',
        ['$scope', '$modal', '$modalInstance', 'prefectureValue', 'jobHistoryResource', 'enterpriseOfferTypeValueResource', 'cast', '$http',
            function ($scope, $modal, $modalInstance, prefectureValue, jobHistoryResource, enterpriseOfferTypeValueResource, cast, $http) {

                let ctrl = this;
                ctrl.cast = cast;
                ctrl.page = {
                    size: 20,
                    number: 1
                }

                // hblab add 01/04/2021
                var offerTypeValue = {};
                enterpriseOfferTypeValueResource.query({}, function (response) {
                    for(var i = 0 ; i < response.length ; i++){
                        offerTypeValue[response[i].value] = response[i].tagName;
                    }
                });
                // end hblab add 01/04/2021

                ctrl.offerTypeValue = offerTypeValue;
                ctrl.prefectureValue = prefectureValue;
                ctrl.sort = "0";

                jobHistoryResource.getPage({
                    userId: ctrl.cast.userId,
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    sort: ctrl.sort
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    // errorHandler.handle(err);
                });

                // 稼働都道府県表示
                ctrl.getWorkPrefectures = function (workPrefectureId) {
                    var prefectureList = workPrefectureId.split(',');
                    var prefectures = "";
                    var count = 0;
                    for (var i = 0; i < prefectureList.length; i++) {
                        if (prefectureList[i] == 1) {
                            if (count == 0) {
                                prefectures = prefectures + prefectureValue[i + 1];
                            } else {
                                prefectures = prefectures + "、" + prefectureValue[i + 1];
                            }
                            count += 1;
                        }
                    }
                    if (count == 47) {
                        return "全国";
                    } else {
                        return prefectures;
                    }
                }

                // 並べ替え
                ctrl.sortSearch = function () {
                    ctrl.page.number = 1;
                    ctrl.load();
                };

                ctrl.load = function() {

                    jobHistoryResource.getPage({
                        userId: ctrl.cast.userId,
                        number: ctrl.page.number - 1,
                        size: ctrl.page.size,
                        sort: ctrl.sort
                    }, function (data) {
                        ctrl.page = data;
                        ctrl.page.number++;
                    }, function (err) {
                        // errorHandler.handle(err);
                    });
                }

                ctrl.changePagination = function() {
                    ctrl.load();
                }

                // 詳細画面
                ctrl.openJobDetailModal = function (job) {
                    $http.get('/enterprise/api/has-tax-code/').then(function (res){
                        ctrl.hasTaxCode = res.data;
                    });
                    $modal.open({
                        templateUrl: 'modal_offer',
                        controller: 'offerNominationDetailController as ctrl',
                        size: 'max900',
                        resolve: {
                            jobId: function () {
                                return angular.copy(job.id);
                            },
                            userId: function () {
                                return angular.copy(ctrl.cast.userId);
                            },
                            jobType: function () {
                                return angular.copy(job.jobType);
                            },
                            listOfferType: function () {
                                return angular.copy(offerTypeValue);
                            },
                            hasTaxCode : function () {
                                return ctrl.hasTaxCode;
                            }
                        }
                    });
                };

                /**
                 * close modal.
                 */
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                };
                ctrl.calcFee = function(fee, tax) {
                    return Math.floor(fee * (1 + (tax / 100)));
                };
            }
        ]);
})();
