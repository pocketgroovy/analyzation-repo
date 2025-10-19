(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobSettlementDetailsController',
        ['$modalInstance', 'job', 'settlement', '$modal', 'settlementOrderResource', 'consumptionTaxValue', 'modalResolver', 'settlementOrderService',
        function($modalInstance, job, settlement, $modal, settlementOrderResource, consumptionTaxValue, modalResolver, settlementOrderService) {
            var ctrl = this;

            //job-list-controllerから受け渡し
            ctrl.job = job;
            ctrl.settlement = settlement;

            // カード情報入力画面
            ctrl.openJobSettlementInputModal = function () {
                $modal.open({
                    templateUrl: 'settlement_input_modal',
                    controller: 'JobSettlementInputController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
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
	                    controller: 'JobSettlementConfirmController as ctrl',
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
        }
    ]);
})();