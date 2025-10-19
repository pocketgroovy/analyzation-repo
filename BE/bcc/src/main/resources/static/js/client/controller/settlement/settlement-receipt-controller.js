(function(){
	'use strict';

	var app = angular.module('BijinApp', []);
    app.filter('floor', function() {
    return function(input) {
        return new Intl.NumberFormat('ja-JP').format(Math.floor(input));
    };
});
	app.controller('SettlementReceiptController', ['$scope', 
		function($scope) {
			var ctrl = this;
            ctrl.pagePrint = 0
            ctrl.getToday = function() {
                return new Date();
            }
            ctrl.clickPrint = function (number){
                ctrl.pagePrint = number
                setTimeout(() => {
                    window.print(); return false;
                }, 1000);
            }
            ctrl.checkPrint = function (number){
                return number !== ctrl.pagePrint
            }
            ctrl.matchingCommissionCostFreeFlag = false;
            ctrl.isFreeFlag = function(settlement) {
                var cost = settlement.matchingCommissionCost * (settlement.count - settlement.matchingCommissionFreeCount) + settlement.overMatchingCommissionCost;
                if (cost === 0) {
                    ctrl.matchingCommissionCostFreeFlag = true;
                }
            }
            ctrl.idReverse = "";
            ctrl.reverseStringID = function(id){
                console.log(ctrl.listSettlement.length)
                const ArrId = id.toString().split('');
                if (ArrId.length < 5){
                     const numOfZeros = 5 - ArrId.length;
                    const zeros = '0'.repeat(numOfZeros); 
                     ctrl.idReverse =  zeros + ArrId.reverse().join("")  ;
                }else{
                      ctrl.idReverse =  ArrId.reverse().join("");
                }
            }

            ctrl.clientIdDisplay = function (clientId) {
                const paddedClientID = clientId.toString().padStart(6, '0');
                return `CC${paddedClientID}`;
            };

            ctrl.round = function(value) {
                return Math.ceil(value);
            };
		}
	]);
})();
