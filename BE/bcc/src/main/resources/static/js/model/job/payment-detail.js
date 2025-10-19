(function(){
	'use strict';

  var app = angular.module('BijinApp');
  app.controller('paymentDetailController',["$scope","$window",
   function($scope, $window){
       var ctrl = this;

       //案件詳細画面に遷移
       ctrl.getJobDetailPage = function () {
           $window.location.pathname =  '/cast/job/'+ ctrl.job.jobToken;
       };
  }]);
})();
