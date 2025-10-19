(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobAddSettlementDetailsController',
        ['$scope', '$modalInstance', 'job', 'settlement', '$modal', 'prefectureValue', 'approvalStatus', 'passLevel', 'settlementOrderResource', 'consumptionTaxValue', 'modalResolver', 'subscriber', 'creditResource', 'blockUI', 'bootstrapModal', 'creditCardUtilService', 'settlementOrderService',
        function($scope, $modalInstance, job, settlement, $modal, prefectureValue, approvalStatus, passLevel, settlementOrderResource, consumptionTaxValue, modalResolver,subscriber, creditResource, blockUI, bootstrapModal, creditCardUtilService, settlementOrderService) {
            var ctrl = this;

            $scope.vm = {};
            $scope.vm.token = null;

            //job-list-controllerから受け渡し
            ctrl.job = job;
            ctrl.subscriber = subscriber;
            ctrl.settlement = settlement;
            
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
            ctrl.openJobSettlementInputModal = function () {
                $modal.open({
                    templateUrl: 'settlement_input_modal',
                    controller: 'JobAddSettlementInputController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        },
                        settlement : function (){
                            return angular.copy(ctrl.settlement);
                        }
                    }
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
            //消費税率
            //ctrl.consumptionTaxValue = consumptionTaxValue;
            //表示項目の計算を行う
            ctrl.calculate = function(){
                ctrl.consumptionTaxValue = settlementOrderService.getConsumptionTax(ctrl.settlement.transactionDatetime);
                if(ctrl.settlement.matchingCommissionFreeCount == null){
                    ctrl.settlement.matchingCommissionFreeCount = 0;
                }
                if(ctrl.settlement.addFeeTotal == null){
                    ctrl.settlement.addFeeTotal = 0;
                }
                //消費税
                ctrl.settlement.consumptionTaxCost = (ctrl.settlement.remuneration * ctrl.settlement.count) + (ctrl.settlement.matchingCommissionCost * (ctrl.settlement.count-ctrl.settlement.matchingCommissionFreeCount)) + ctrl.settlement.addFeeTotal + ctrl.settlement.overMatchingCommissionCost;
                ctrl.settlement.consumptionTaxCost = Math.floor(ctrl.settlement.consumptionTaxCost * (ctrl.consumptionTaxValue[0]));
            }
            ctrl.calculate();
            
            //合計金額が0円のカード決済の場合、確認画面へ
            ctrl.openJobSettlementConfirmModal = function () {
                $modal.open({
                    templateUrl: 'settlement_confirm_modal',
                        controller: 'JobAddSettlementConfirmController as ctrl',
                        size: 'lg',
                        resolve: {
                            job : function (){
                                return angular.copy(ctrl.job);
                            },
                            credit : function (){
                                return angular.copy(null);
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
            
            // カード情報入力画面
            ctrl.openJobSettlementCardConfirmModal = function () {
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
                    ctrl.openJobSettlementCardConfirmModal();
                }else if(newValue != null && oldValue != null){
                	ctrl.credit.creditCompanyName = creditCardUtilService.checkCreditCardBrand(ctrl.credit.number);
                    ctrl.credit.token = newValue;
                    $modal.open({
                    templateUrl: 'add_settlement_confirm_modal',
                        controller: 'JobAddSettlementConfirmController as ctrl',
                        size: 'lg',
                        resolve: {
                            job : function (){
                                return angular.copy(ctrl.job);
                            },
                            subscriber : function (){
                                return angular.copy(ctrl.subscriber);
                            },
                            credit : function (){
                                return angular.copy(ctrl.credit);
                            },
                            settlement : modalResolver.resolve(function(){
                                    return angular.copy(ctrl.settlement);
                            })
                        }
                    });
                }
            });
        }
    ]);
})();