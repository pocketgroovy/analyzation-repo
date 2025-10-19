(function(){
	'use strict';

  var app = angular.module('BijinApp');
  app.controller('PaymentStatementMonthDetailController',["$scope","$window","$localStorage", "$timeout",
   function($scope, $window, $localStorage, $timeout){
       var ctrl = this;

       $scope.$storage = $localStorage;
       ctrl.getpaymentDetails = function() {
           if(ctrl.paymentDetail && ctrl.paymentDetail.length === 0) {
            return []
           } else if(ctrl.paymentDetail && ctrl.paymentDetail.length < 6){
          return [...ctrl.paymentDetail,{},{},{},{},{},{}].slice(0,6)
        }
        return [...ctrl.paymentDetail];
       }
  }]);
})();
