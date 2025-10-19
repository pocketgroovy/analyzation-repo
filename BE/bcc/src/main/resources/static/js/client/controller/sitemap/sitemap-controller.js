(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('SitemapController',["errorHandler", "$scope", "$rootScope", "$routeParams", "$window",
        function(errorHandler, $scope, $rootScope, $routeParams, $window){
            var ctrl = this;

            ctrl.init = function (castgenreList){

                ctrl.castgenreList = castgenreList;

                //キャスト特集のジャンル表示を分割
                var castgenreListColumn1 = [];
                var castgenreListColumn2 = [];
                for(var i=0 ; i < castgenreList.length; i++){
                //+5は、/feature/～の数
                    if(i < (castgenreList.length+5)/2){
                        castgenreListColumn1.push(castgenreList[i]);
                    }else{
                        castgenreListColumn2.push(castgenreList[i]);
                    }
                }
                ctrl.castgenreListColumn1 = castgenreListColumn1;
                ctrl.castgenreListColumn2 = castgenreListColumn2;

            }

        }]);
})();
