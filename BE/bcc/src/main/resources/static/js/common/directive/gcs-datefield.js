(function(){
    'use strict';
var app = angular.module('BijinApp');

app.directive('gcsDatefield', function () {
        return {
            require: 'ngModel',
            link: function (scope, element, attrs, ngModelCtrl) {

                var dateFormat = 'YYYY/MM/DD';

                ngModelCtrl.$parsers.push(function (viewValue) {
                    var parsedMoment = moment(viewValue, dateFormat,true);
                    var valid = ngModelCtrl.$isEmpty(viewValue) ? true : parsedMoment.isValid();
                    ngModelCtrl.$setValidity('datefield', valid);
                    return viewValue ;
                });

                ngModelCtrl.$formatters.push(function (modelValue) {
                    var parsedMoment = moment(modelValue, dateFormat, true);
                    var valid = ngModelCtrl.$isEmpty(modelValue) ? true : parsedMoment.isValid();
                    ngModelCtrl.$setValidity('datefield', valid);

                    return modelValue;
                });
            }
        };
    });
})();