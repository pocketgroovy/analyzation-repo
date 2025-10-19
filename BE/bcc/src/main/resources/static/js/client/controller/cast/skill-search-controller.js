(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('SkillSearchController', ['$scope', '$window', '$rootScope', '$timeout', 'googleConversionConfig', "featureValue", "talentGenreValue",
        function($scope, $window, $rootScope, $timeout, googleConversionConfig, featureValue, talentGenreValue) {
            var ctrl = this;

            /**
             * 検索語を取得
             *
             * @param word
             */
            ctrl.init = function(word){
                ctrl.freeword = word;
            }

            /**
             * フリーワードによるスキル検索
             * @param word
             */
            ctrl.searchByWord = function(word) {
                if (word === undefined) { word = ''; }
                ctrl.word = word;
                $window.location.href = '/client/cast/skill_list?word=' + ctrl.word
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

        }
    ]);
})();
