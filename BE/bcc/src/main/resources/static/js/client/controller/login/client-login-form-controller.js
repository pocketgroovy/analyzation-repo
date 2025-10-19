(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('LoginFormController', ['$scope', 'blockUI',
        function ($scope, blockUI) {
            var ctrl = this;

            ctrl.click = function () {
                var form = document.getElementById("login-form");
                form.addEventListener('submit', function (evt) {
                    blockUI.start();
                    var submit = document.getElementById('btn__login');
                    submit.disabled = true;
                }, false);
            }
        }
    ]);
})();