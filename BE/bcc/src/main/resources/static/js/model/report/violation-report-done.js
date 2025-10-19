(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ViolationReportDoneController',["$scope","$rootScope", '$localStorage', "errorHandler", "$window", "reportResource",
        function($scope, $rootScope, $localStorage, errorHandler, $window, reportResource){
            var ctrl = this;
            $scope.$storage = $localStorage;

            //画面遷移
            			ctrl.changePage = function (path) {
            					$window.location.pathname = path;
            			};


            // 戻る
            ctrl.return = function(){
                $window.history.back();
            }


        }])
})();
