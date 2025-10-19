(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ViolationReportController',["$scope","$rootScope", '$localStorage', "errorHandler", "$window", "reportResource", "violationReportValue",
        function($scope, $rootScope, $localStorage, errorHandler, $window, reportResource, violationReportValue){
            var ctrl = this;
            $scope.$storage = $localStorage;


            // 違反種別データ取得・格納
            ctrl.violationReportValue = violationReportValue;

            
            //画面遷移
            ctrl.changePage = function (path) {
            		$window.location.pathname = path;
            };

            ctrl.save = function (violation) {
                violation.id = ctrl.report.id;

                reportResource.violation(violation,function(data){
                    $window.location.pathname = "/cast/violation/confirm";
                },function(err){
                    errorHandler.castUiHandle(err);
                });
            }


            // 戻る
            ctrl.return = function(){
                $window.location.pathname = "/cast/history";
            }


        }])
})();
