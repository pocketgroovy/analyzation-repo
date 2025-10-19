(function() {
    'use strict';
    var app = angular.module('BijinApp');

    app.config(["$locationProvider", function($locationProvider) {
                 $locationProvider.html5Mode(true);
    }]);

    app.controller('PasswordInputController', [ '$scope', '$location',
        function($scope, $location) {
            var ctrl = this;
            $scope.errors = $location.search()['errors'];

        ctrl.check = function($event) {
            var error = "";

            if (ctrl.cast.password != ctrl.cast.password2) {
                error = "パスワードが一致しません。";
            }

            if (error != "") {
                $scope.errors = error;
                $event.preventDefault();
            }
        }

	}]);
})();