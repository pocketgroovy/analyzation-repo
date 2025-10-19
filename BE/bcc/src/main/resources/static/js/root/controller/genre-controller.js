(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('GenreController',["errorHandler", "$scope", "$rootScope", "$routeParams", "$window", "$modal", "featureValue", 'costUtilService', 'castCategoryGenreValue',
        function(errorHandler, $scope, $rootScope, $routeParams, $window, $modal, featureValue, costUtilService, castCategoryGenreValue){
            var ctrl = this;

            /**
             * 初期処理
             */
            ctrl.init = function(genreId) {
                ctrl.genreId = genreId;
                ctrl.castCategoryGenre = castCategoryGenreValue;
                ctrl.category = castCategoryGenreValue[genreId];

                ctrl.currentGenre = {};
                var genreIds = Object.keys(castCategoryGenreValue)
                for (var i = 0; i < genreIds.length; ++i) {
                    ctrl.currentGenre[genreIds[i]] = false;
                }
                ctrl.currentGenre[genreId] = true;

                ctrl.navigation = [
                    {label: "トップページ（どんなタレント・キャスティングも、カンタン、スマートに発注）", link: "/"},
                    {label: "キャストジャンル一覧", link: "/category"},
                    {label: ctrl.category.label, link: null}
                ]
            }

            /**
             * 検索
             */
            ctrl.search = function() {
                var path = "/client/home/search";

                //キーワード検索フォームに値が入力されているか判定
                if (ctrl.keyword != "" && ctrl.keyword !== void 0) {
                    path = path + "?keyword=" + ctrl.keyword;
                }

                $window.location.href = path;
            }

            /**
             * アンカーリンク時の挙動
             * @param id
             * @returns {boolean}
             */
            ctrl.scrollToAnchor = function(id) {
                $('body,html').animate({
                    scrollTop: $(id).offset().top,
                },400,'swing');

                ctrl.openMenu = false;
                return false;
            }

            /**
             * モーダルのon/off
             *
             * @param index
             */
            ctrl.toggleModal = function(key) {
                ctrl.modalFlag = !ctrl.modalFlag;
                ctrl.modalFlags[key] = !ctrl.modalFlags[key];
            }

            /**
             * offerTypeのラベル出力
             */
            ctrl.getOfferTypeLabel = function(type) {
                return offerType[type];
            }

            ctrl.topReLoad = function() {
                $window.location.href = "/";
            }

            // 料金シミュレーション システム利用料 算出
            $scope.$watch('ctrl.appearanceFee', function (newValue, oldValue) {
                ctrl.matchingCommissionCost = costUtilService.calcSystemCost(newValue);
            });

            // 料金シミュレーション 合計金額 算出
            $scope.$watchGroup(['ctrl.appearanceFee', 'ctrl.applicantCount'], function (newValue, oldValue) {
                if (newValue[0] != null && newValue[1] != null) {
                    var appearanceFee = newValue[0];
                    var applicantCount = newValue[1];
                    var matchingCommissionCost = ctrl.matchingCommissionCost;

                    ctrl.result = (appearanceFee * applicantCount) + (matchingCommissionCost * applicantCount);
                } else {
                    ctrl.result = null;
                }
            });


            /**
             * 特集リンクのvalue
             */
            ctrl.features = featureValue;

            // 都道府県・ジャンルセレクトボックスの両方が未選択の場合にのみdisabled
            ctrl.btnDisabled = function(){
                if(!ctrl.searchedGenreValue){
                    return true;
                } else {
                    return false;
                }
            }

            // セレクトボックスからの検索
            ctrl.searching = function() {
                if(ctrl.searchedGenreValue == undefined || ctrl.searchedGenreValue == null) {
                    ctrl.searchedGenreValue = "";
                }
            }

            // 人気のジャンルクリック時の検
            ctrl.onlyGenreSearch = function(genreClickValue) {
                ctrl.onlyGenreTag = genreClickValue;
            }

            // モデル詳細画面
            ctrl.openModelModal = function (models) {
                $modal.open({
                    templateUrl: 'home_model_modal',
                    controller: 'HomeModelController as ctrl',
                    size: 'lg',
                    resolve: {
                        model : function () {
                            return angular.copy(models);
                        }
                    }
                });
            };

            //特集画面に遷移
            ctrl.pageChange = function(path){
                $window.location.pathname = path;
            };

        }]);
})();
