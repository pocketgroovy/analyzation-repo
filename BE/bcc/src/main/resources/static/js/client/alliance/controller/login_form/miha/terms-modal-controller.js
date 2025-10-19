(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('TermsModalController', ["$scope", "$rootScope", "$location", "$modalInstance", 
        function ($scope, $rootScope, $location, $modalInstance) {
            var ctrl = this;

            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            ctrl.ok = function () {
                $modalInstance.close();
            }
        
        }]);

})();
