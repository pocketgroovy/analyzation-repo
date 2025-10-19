(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('LineCertificationController',["$scope", "$http", "$window", "lineResource",
        function($scope, $http, $window, lineResource){
            var ctrl = this;

            ctrl.LineAuthentication = function () {
                $window.location.pathname = "/cast/api/line";
            }

            // hblab add 29/04/2021
            ctrl.init = function(sns,hasLine){
                ctrl.sns = sns;
                ctrl.hasLine = hasLine;
            }

            ctrl.DeleteLineAuthentication = function(){
                lineResource.deleteLine(ctrl.sns, function (data) {
                    $window.location.reload();
                }, function (err) {
                    errorHandler.handle(err);
                });

            }

            //画面遷移用
			ctrl.changePage = function (path) {
				$window.location.pathname = path;
			};
    }]);
})();
