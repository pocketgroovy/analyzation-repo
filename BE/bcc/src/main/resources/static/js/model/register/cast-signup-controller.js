(function() {
    'use strict';
    var app = angular.module('BijinApp');

    app.config(["$locationProvider", function($locationProvider) {
                 $locationProvider.html5Mode(true);
    }]);

    app.controller('CastSignUpController', [ '$scope', '$location',
        function($scope, $location) {
            var ctrl = this;
            $scope.errors = $location.search()['errors'];

            //castトップ画面遷移
            ctrl.castTop = function() {
                window.location.href = "/cast"
            }

        ctrl.check = function($event) {
            var error = "";

            if (error != "") error += "<br />";
            if (ctrl.cast.password != ctrl.cast.password2) {
                error += "パスワードが一致しません。入力した情報をご確認ください。";
            }

            if (error != "") error += "<br />";
            if (!ctrl.cast.checkBox) {
                error += "利用規約を確認の上、同意するにチェックを入れてください。";
            }

            if (error != "") {
                $scope.errors = error;
                $event.preventDefault();
            }
        }

	}]);
})();