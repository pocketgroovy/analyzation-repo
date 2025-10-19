(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('TalentSearchController', ['$scope', '$window', '$rootScope', '$timeout', 'googleConversionConfig', "featureValue", "$sessionStorage", "talentGenreValue",
        function($scope, $window, $rootScope, $timeout, googleConversionConfig, featureValue, $sessionStorage, talentGenreValue) {
            var ctrl = this;
            var searchParams = [];

            ctrl.$storage = $sessionStorage.$default({
                word: ''
            });

            // clear
            delete $sessionStorage.word;
            delete $sessionStorage.sort;
            delete $sessionStorage.page;
            delete $sessionStorage.minAge;
            delete $sessionStorage.maxAge;
            delete $sessionStorage.minMediaCount;
            delete $sessionStorage.maxMediaCount;


            ctrl.init = function(page){
                ctrl.page = page;
            }

            // search by word
            ctrl.searchByWord = function(word) {

                if (word === undefined) {
                    word = '';
                }

                // wordによる再検索の為、全ての条件クリア
                ctrl.clearSessionStorage();

                ctrl.$storage.word = word;
                $window.location.href = '/client/search/talent?word=' + ctrl.$storage.word
            }

            /**
             * 特集リンクのvalue
             */
            ctrl.features = featureValue;

            /**
             * ジャンルリスト
             */
            ctrl.genres = talentGenreValue;

            //コンバーションページon
            $rootScope.$on("onConversionPage", function(){
                $window.google_trackConversion(googleConversionConfig);
            });

            //フリーワード検索（エンターキー押下時）
            ctrl.searchPressEnter = function(keyCode, freeword) {
                if (keyCode == 13) {
                    ctrl.search(freeword);
                }
            }

            // storageのクリア
            ctrl.clearSessionStorage = function() {
                delete $sessionStorage.word;
                delete $sessionStorage.sort;
                delete $sessionStorage.page;
                delete $sessionStorage.minAge;
                delete $sessionStorage.maxAge;
                delete $sessionStorage.minMediaCount;
                delete $sessionStorage.maxMediaCount;
            }
        }
    ]);
})();
