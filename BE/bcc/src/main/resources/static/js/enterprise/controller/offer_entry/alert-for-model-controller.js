(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('AlertForModelController',
        ['$window',
            function ($window) {
                let ctrl = this;
                ctrl.closeModal = function () {
                    $window.location.reload();
                }
            }
        ]);
})();
