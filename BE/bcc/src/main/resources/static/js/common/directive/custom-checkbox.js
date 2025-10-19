(function () {
    'use strict';
    var app = angular.module('BijinApp');

    app.directive('customCheckbox', function () {
        return {
            require: '^ngModel',
            scope: "=",
            link: function (scope, element, attrs, ngModelCtrl) {
                scope.$watch(attrs.ngModel, function(){
                    ngModelCtrl.$viewValue ? element.parent().children().eq(1).addClass('checked') : element.parent().children().eq(1).removeClass('checked checkedHover checkedFocus'); //.eq(1)はlabel
                });

                function init(){
                    ngModelCtrl.$viewValue ? element.parent().children().eq(1).addClass('checked') : element.parent().children().eq(1).removeClass('checked checkedHover checkedFocus'); //.eq(1)はlabel
                }
                init();
            }
        };
    });
})();
