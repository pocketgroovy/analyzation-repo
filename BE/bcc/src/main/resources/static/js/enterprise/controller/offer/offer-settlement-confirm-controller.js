(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobSettlementConfirmController',
        ['$modalInstance', 'job', 'settlement', 'credit', '$modal', 'settlementOrderResource', 'modalResolver', 'bootstrapModal', '$window','consumptionTaxValue', 'blockUI', 'settlementOrderService', 'typeId',
        function($modalInstance, job, settlement, credit, $modal, settlementOrderResource, modalResolver, bootstrapModal, $window, consumptionTaxValue, blockUI, settlementOrderService, typeId) {
            var ctrl = this;
            blockUI.stop();

            //job-list-controllerから受け渡し
            ctrl.job = job;
            ctrl.settlement = settlement;
            ctrl.credit = credit;
            ctrl.typeId = typeId;

            ctrl.setCreditCompanyLogo = function(companyName) {
                if (companyName == 'VISA') {
                    return 'logo_visa.png';
                } else if (companyName == 'MasterCard') {
                    return 'logo_mastercard.png';
                } else if (companyName == 'AMEX') {
                    return 'amex-logomark-img-03.png';
                }
            }
            
            // カード情報入力画面
            ctrl.openJobSettlementFinishModal = function () {
                settlementOrderResource.pay({
                    credit : credit,
                    jobId : job.id
                }, function(data){
                    if(data.result){
                        $modal.open({
                            templateUrl: 'modal_settlement_finish',
                            controller: 'JobSettlementFinishController as ctrl',
                            size: 'max600',
                            resolve: {
                                job : function () {
                                    return angular.copy(ctrl.job);
                                },
                                settlement : function(){
                                    return data.result;
                                },
                                typeId : function(){
                                    return angular.copy(ctrl.typeId);
                                }
                            }
                        });
                    }else{
                    	if (credit.creditCompanyName) {
                    		bootstrapModal.alert('ご入力されたクレジットカード情報では決済できませんでした。', '入力内容をご確認ください').result.then(function () {
                    			$window.location.reload();
                    		});
                    	} else {
                    		bootstrapModal.alert('決済を完了できませんでした').result.then(function () {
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
                		bootstrapModal.alert('決済を完了できませんでした').result.then(function () {
                            $window.location.reload();
                        });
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
        }
    ]);
})();