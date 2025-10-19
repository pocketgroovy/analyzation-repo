(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('organizerLoginController', [
        function() {
            var ctrl = this;

            ctrl.openEnterprice = function () {
                window.location.href = window.location.origin + "/enterprise/";
            }
        }
    ]);
})();