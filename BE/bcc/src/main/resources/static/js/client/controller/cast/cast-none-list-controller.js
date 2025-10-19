(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CastNoneListController', ['$scope', '$window', '$rootScope', '$timeout', 'googleConversionConfig', "searchCastGenreValue",
        function($scope, $window, $rootScope, $timeout, googleConversionConfig, searchCastGenreValue) {
            var ctrl = this;

            /**
             * 検索のジャンル
             */
            ctrl.searchCastGenre = searchCastGenreValue;

            /**
             * init
             * @param word
             * @param searchType
             */
            ctrl.init = function(word, searchType) {
                ctrl.freeword = word;
                ctrl.searchType = searchType;
            }

            ctrl.submitWord = function() {
                var path = '/client/cast/search';
                path += '?word=' + ctrl.freeword;
                $window.location.href = path;
            }

            /**
             * タグ検索
             */
            ctrl.searchByTags = function(id) {

                let category = ctrl.searchCastGenre[id];

                // パラメーター化
                let param = '';
                category.hasGenre.forEach(tag => {
                    param += '&tags=' + tag.id;
                });
                let requestUri = '/client/cast/search?search=' + encodeURI(ctrl.searchType) + param;
                $window.location.href = requestUri;
            }

            //コンバーションページon
            $rootScope.$on("onConversionPage", function(){
                $window.google_trackConversion(googleConversionConfig);
            });
        }
    ]);
})();
