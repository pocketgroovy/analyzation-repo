(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.directive('passwordMatch', [function () {
        return {
            restrict: 'A',
            scope:true,
            require: 'ngModel',
            link: function (scope, elem , attrs,control) {
                scope.$watch(function () {
                    // (undefined == "") を true にする
                    var first = scope.$eval(attrs.passwordMatch) || "";
                    var second = scope.$eval(attrs.ngModel) || "";
                    return first == second;
                }, function (valid) {
                    control.$setValidity("passwordMatch", valid);
                });
            }
        };
    }]);
})();