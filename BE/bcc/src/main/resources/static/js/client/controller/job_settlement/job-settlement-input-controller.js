(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobSettlementInputController',
        ['$scope', '$modalInstance', 'job', '$modal', 'creditResource', 'settlementOrderResource', 'modalResolver', 'bootstrapModal', '_', 'blockUI', 'creditCardUtilService',
        function($scope, $modalInstance, job, $modal, creditResource, settlementOrderResource, modalResolver, bootstrapModal, _, blockUI, creditCardUtilService) {
            var ctrl = this;

            $scope.vm = {};
            $scope.vm.token = null;

            //job-list-controllerから受け渡し
            ctrl.job = job;

            ctrl.creditCompanyName = [
                "VISA",
                "MasterCard",
                "AMEX"
            ]

            ctrl.limitMonth = _.range(1,12+1);

            var startYear = parseInt(new moment().format("YY"));
            var endYear = parseInt(new moment().format("YY"))+20;
            ctrl.limitYear = _.range(startYear,endYear+1);
            ctrl.credit = {
                limitYear : parseInt(new moment().format("YY")),
                limitMonth : 1
            };

            // カード情報入力画面
            ctrl.openJobSettlementConfirmModal = function () {
                creditResource.check(ctrl.credit, function(data){
                    if(data.result){
                        SpsvApi.spsvCreateToken (
                                ctrl.credit.number,
                                ctrl.credit.limitYear,
                                ctrl.credit.limitMonth,
                                ctrl.credit.securityCode,"","",
                                "","","");
                    }else{
                    	$scope.vm = {};
                        $scope.vm.token = null;
                    	blockUI.stop();
                        bootstrapModal.alert('クレジットカード情報をご確認のうえ再入力してください');
                    }
                }, function (err) {
                	$scope.vm = {};
                    $scope.vm.token = null;
                	blockUI.stop();
                    bootstrapModal.alert('クレジットカード情報をご確認のうえ再入力してください');
                });
            }

            // カード情報入力画面
            ctrl.openJobSettlementConfirmModalByToken = function () {
                    blockUI.start();
                    SpsvApi.spsvCreateToken (
                            ctrl.credit.number,
                            ctrl.credit.limitYear,
                            ctrl.credit.limitMonth,
                            ctrl.credit.securityCode,"","",
                            "","","");
            }

            $scope.$watch("vm.token", function (newValue, oldValue) {
                if(newValue != null && oldValue == null){
                    ctrl.credit.token = newValue;
                    ctrl.openJobSettlementConfirmModal();
                }else if(newValue != null && oldValue != null){
                	ctrl.credit.creditCompanyName = creditCardUtilService.checkCreditCardBrand(ctrl.credit.number);
                    ctrl.credit.token = newValue;
                    $modal.open({
                    templateUrl: 'settlement_confirm_modal',
                        controller: 'JobSettlementConfirmController as ctrl',
                        size: 'lg',
                        resolve: {
                            job : function (){
                                return angular.copy(ctrl.job);
                            },
                            credit : function (){
                                return angular.copy(ctrl.credit);
                            },
                            settlement : modalResolver.resolve(function(){
                                if(ctrl.job.jobType == 0){
                                    return settlementOrderResource.getCaluculateJob({id : job.id});
                                }else{
                                    return settlementOrderResource.getCaluculateOffer({id : job.id});
                                }
                            })
                        }
                    });
                }
            });

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();