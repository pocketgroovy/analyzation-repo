(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('Calculator1Controller', ['$scope', 'blockUI', 'calculatorResource','$sessionStorage','$window','errorHandler',
        function ($scope, blockUI, calculatorResource, $sessionStorage, $window, errorHandler) {
            var ctrl = this;
            ctrl.error = false;
            ctrl.isGroup = false;
            ctrl.name = null;
            ctrl.validText = function () {
                if (!ctrl.name || ctrl.name.length < 3 || ctrl.validLatin(ctrl.name)) {
                    ctrl.error = true;
                } else {
                    ctrl.error = false;
                }
            }

            ctrl.search = function () {
                calculatorResource.get({castName: ctrl.name, isGroup : ctrl.isGroup}, function (data) {
                    if (data.error || !data.id) {
                        ctrl.error = true;
                    } else {
                        sessionStorage.setItem('id', data.id);
                        sessionStorage.setItem('searchKey', ctrl.name);
                        ctrl.name = null;
                        $window.location.pathname = "calculator/2";
                    }
                })
            }

            ctrl.validLatin = function (text) {
                let pattern = /[a-zA-Z]/i;
                let result = text.match(pattern);
                return result && result.length > 0 ? true : false;
            }
        }
    ]);
})();