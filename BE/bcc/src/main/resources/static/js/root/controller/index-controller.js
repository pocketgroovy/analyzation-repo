(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('HomeIndexController',["errorHandler", "$scope", "$rootScope", "$routeParams", "$window", 'clientResource',
        function(errorHandler, $scope, $rootScope, $routeParams, $window, clientResource){
            var ctrl = this;

            ctrl.cast1;
            ctrl.cast2;
            ctrl.cast3;

            ctrl.init = function() {
                ctrl.getCast1();
            }

            ctrl.getCast1 = function() {
                if (ctrl.cast1) {
                    return null;
                }
                clientResource.getCastByTagId({tagId : 856},
                    function (data) {
                        ctrl.cast1 = data;
                    })
                }, function (err) {
                errorHandler.handle(err);
            };

            ctrl.getCast2 = function() {
                if (ctrl.cast2) {
                    return null;
                }
                clientResource.getCastByTagId({tagId : 858},
                    function (data) {
                        ctrl.cast2 = data;
                    })
            }, function (err) {
                errorHandler.handle(err);
            };

            ctrl.getCast3 = function() {
                if (ctrl.cast3) {
                    return null;
                }
                clientResource.getCastByTagId({tagId : 857},
                    function (data) {
                        ctrl.cast3 = data;
                    })
            }, function (err) {
                errorHandler.handle(err);
            };

        }]);
})();
