(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobAddSettlementConfirmController',
        ['$modalInstance', 'job', 'settlement', 'credit', '$modal', 'creditResource', 'settlementOrderResource', 'modalResolver', 'bootstrapModal', '$window','consumptionTaxValue', 'subscriber', 'blockUI', 'settlementOrderService',
        function($modalInstance, job, settlement, credit, $modal, creditResource, settlementOrderResource, modalResolver, bootstrapModal, $window, consumptionTaxValue, subscriber, blockUI, settlementOrderService) {
            var ctrl = this;
            blockUI.stop();

            //job-list-controllerから受け渡し
            ctrl.job = job;
            ctrl.settlement = settlement;
            ctrl.credit = credit;
            ctrl.subscriber = subscriber;
            

            // カード情報入力画面
            ctrl.openJobSettlementFinishModal = function () {
                settlementOrderResource.updatePayment({
                    id : ctrl.subscriber.messageId,
                    credit : credit
                }, function(data){
                    if(data.result){
                        bootstrapModal.alert('追加決済を完了しました').result.then(function () {
                            $window.location.reload();
                        });
                    }else{
                    	if (credit.creditCompanyName) {
                    		bootstrapModal.alert('ご入力されたクレジットカード情報では決済できませんでした。', '入力内容をご確認ください').result.then(function () {
                    			$window.location.reload();
                    		});
                    	} else {
                    		bootstrapModal.alert('追加決済を完了できませんでした').result.then(function () {
                                $window.location.reload();
                            });
                    	}
                    }
                }, function (err) {
                	if (credit.creditCompanyName) {
                		bootstrapModal.alert('ご入力されたクレジットカード情報では決済できませんでした。', '入力内容をご確認ください').result.then(function () {
                			$window.location.reload();
                		});
                	} else {
                		bootstrapModal.alert('追加決済を完了できませんでした').result.then(function () {
                            $window.location.reload();
                        });
                	}
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
            
            //カード番号を*に置き換え
            ctrl.replaceCardNumber = function(number) {
                var chenged = "";
                if(number != null){
	                for(var i=0;i < number.length;i++){
	                	chenged = chenged + "*";
	                	if((number.length - chenged.length) == 4){
	                		return chenged + number.substr(-4);
	                	}
	                }
                }
                return chenged;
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
        }
    ]);
})();