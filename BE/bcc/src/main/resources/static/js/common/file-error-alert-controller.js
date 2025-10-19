(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AlertModalController',
            ['$modalInstance', '$scope',
            function($modalInstance, $scope) {
                $scope.ok = function() {
                    $modalInstance.close();
                };
        }
    ]);
})();