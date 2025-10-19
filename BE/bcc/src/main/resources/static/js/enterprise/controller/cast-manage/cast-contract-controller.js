(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('CastContractController',
        ['$scope', '$modal', '$modalInstance', 'cast', 'copyrightAgreementResource', 'enterpriseOfferTypeValueResource', '$http',
            function($scope, $modal, $modalInstance, cast, copyrightAgreementResource, enterpriseOfferTypeValueResource, $http) {

                let ctrl = this;
                ctrl.cast = cast;

                ctrl.page = {
                    size: 20,
                    number: 1
                }
                ctrl.filter = "0";

                copyrightAgreementResource.getPage({
                    userId: ctrl.cast.userId,
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    filter: ctrl.filter
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    // errorHandler.handle(err);
                });

                ctrl.changeDate = function (date) {
                    return new Date(new Date(date).toLocaleString('ja-JP', {timeZone: 'Japan'}));
                }


                // 並べ替え
                ctrl.search = function () {
                    ctrl.page.number = 1;
                    ctrl.load();
                };

                ctrl.load = function() {

                    copyrightAgreementResource.getPage({
                        userId: ctrl.cast.userId,
                        number: ctrl.page.number - 1,
                        size: ctrl.page.size,
                        filter: ctrl.filter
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

                // hblab add 13/04/2021
                var offerType = {};
                enterpriseOfferTypeValueResource.query({}, function (response) {
                    for(var i = 0 ; i < response.length ; i++){
                        offerType[response[i].value] = response[i].tagName;
                    }
                });
                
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
                            listOfferType : function () {
                                return angular.copy(offerType);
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
                ctrl.dismiss = function() {
                    $modalInstance.dismiss();
                };
                ctrl.calcFee = function(fee, tax) {
                    return Math.floor(fee * (1 + (tax / 100)));
                };
            }
        ]);
})();
