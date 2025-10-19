(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientFooterController',["errorHandler", "$scope", "$rootScope", "$routeParams", "$window", 'clientResource',
        function(errorHandler, $scope, $rootScope, $routeParams, $window, clientResource){
            var footer = this;

            footer.keywordSearch = function () {

                var path = "/client/home/search";

                //キーワード検索フォームに値が入力されているか判定
                if (footer.searchParam.keyword != "") {
                    path = path + "?keyword=" + footer.searchParam.keyword;
                }

                $window.location.href = path;
            };

            footer.getCastgenreList = function() {

                clientResource.getCastgenreList({}, function (data) {
                    footer.castgenreList = data;
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });

            }

        }]);
})();
