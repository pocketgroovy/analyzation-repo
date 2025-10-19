(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ReportDoneController',["$scope","$rootScope", '$localStorage', "errorHandler", "$window", "reportResource",
        function($scope, $rootScope, $localStorage, errorHandler, $window, reportResource){
            var ctrl = this;

            //画面遷移
            ctrl.changePage = function (path) {
            		$window.location.pathname = path;
            };

            //支払い画面に遷移
            ctrl.getPaymentPage = function () {
                if(ctrl.report.subscriber)$window.location.pathname = '/cast/job/payment/' + ctrl.report.subscriber.job.jobToken;
                //TODO: offer用に修正予定
                if(ctrl.report.offer)$window.location.pathname = '/cast/job/payment/' + ctrl.report.offer.jobToken;
            };

            //通報画面に遷移
            ctrl.getViolationPage = function () {
                $window.location.pathname =  '/cast/violation/'+ ctrl.report.id;
            };

            // 戻る
            ctrl.return = function(){
                $window.history.back();
            }


        }])
})();
