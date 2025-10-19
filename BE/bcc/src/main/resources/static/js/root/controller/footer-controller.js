(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientFooterController',["errorHandler", "$scope", "$rootScope", "$routeParams", "$window", 'clientResource',
        function(errorHandler, $scope, $rootScope, $routeParams, $window, clientResource){
            var footer = this;

            footer.keyword = "";

            footer.keywordSearch = function() {

                var path = "/client/home/search";

                //キーワード検索フォームに値が入力されているか判定
                if (footer.keyword != "" && footer.keyword !== void 0) {
                    path = path + "?keyword=" + footer.keyword;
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
