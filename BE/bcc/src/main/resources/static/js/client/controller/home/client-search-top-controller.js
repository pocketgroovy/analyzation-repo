(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientSearchTopController', ["errorHandler", "$scope", "$rootScope", "$window", "$modal", "homeSearchResource", "$timeout", "bootstrapModal", "$location", "$anchorScroll", 'searchCastGenreValue',
        function (errorHandler, $scope, $rootScope, $window, $modal, homeSearchResource, $timeout, bootstrapModal, $location, $anchorScroll, searchCastGenreValue) {
            var ctrl = this;
            ctrl.searchCastGenre = searchCastGenreValue;
            // 検索方法（デフォルトはOR検索）
            ctrl.searchType = 1;

            // 検索結果数
            ctrl.total = 0;

            ctrl.all = {};
            ctrl.tagIds = [];

            ctrl.init = function() {
                Object.keys(ctrl.searchCastGenre).forEach(function(genreId) {
                    ctrl.all[genreId] = false;
                });
            }

            /**
             * キーワードで検索
             */
            ctrl.keywordSearch = function () {
                var path = "/client/home/search";
                if (ctrl.keyword != "" && ctrl.keyword !== void 0) {
                    path = path + "?keyword=" + encodeURIComponent(ctrl.keyword);
                }
                $window.location.href = path;                
            }
  
            /**
             * ALLクリック時の挙動
             * @param genreId
             */
            ctrl.clickAll = function (genreId) {
                let tags = ctrl.searchCastGenre[genreId].hasGenre;
                if (ctrl.all[genreId]) {
                    // 既にallフラグが立ってる場合は、全てのタグを排除してフラグを折る
                    tags.forEach(tag => {
                        let index = ctrl.tagIds.indexOf(tag.id);
                        ctrl.tagIds.splice(index, 1);
                    });
                } else {
                    // allフラグがたっていない場合は入れ込む
                    tags.forEach(tag => {
                        let index = ctrl.tagIds.indexOf(tag.id);
                        if (index < 0) {
                            ctrl.tagIds.push(tag.id);
                        }
                    });
                }
                ctrl.all[genreId] = !ctrl.all[genreId];

                // 件数出す為にバックエンドへリクエスト
                if (ctrl.tagIds.length > 0) {
                    ctrl.searchModelsByTag();
                } else {
                    ctrl.total = 0;
                }
            }

            /**
             * タグをクリック
             * @param tagId
             */
            ctrl.clickTag = function (genreId, tagId) {
                let index = ctrl.tagIds.indexOf(tagId);
                if (index >= 0) {
                    ctrl.tagIds.splice(index, 1);
                } else {
                    ctrl.tagIds.push(tagId);
                }

                // ジャンルallを満たしているか
                let all = true;
                let tags = ctrl.searchCastGenre[genreId].hasGenre;
                tags.forEach(tag => {
                    let i = ctrl.tagIds.indexOf(tag.id);
                    if (i < 0) {
                        all = false;
                    }
                });
                ctrl.all[genreId] = all;

                // 件数出す為にバックエンドへリクエスト
                if (ctrl.tagIds.length > 0) {
                    ctrl.searchModelsByTag();
                } else {
                    ctrl.total = 0;
                }

            }

            /**
             * 検索方法を変更した場合にも検索をリクエスト
             *
             * @param searchType
             */
            ctrl.selectSearchType = function () {

                // 件数出す為にバックエンドへリクエスト
                if (ctrl.tagIds.length > 0) {
                    ctrl.searchModelsByTag();
                } else {
                    ctrl.total = 0;
                }
            }

            /**
             * リクエスト
             */
            ctrl.searchModelsByTag = function () {

                homeSearchResource.getTagCount({
                    search: ctrl.searchType,
                    tags: ctrl.tagIds.length > 0 ? ctrl.tagIds : ""
                }, function (data) {
                    ctrl.total = data.count;
                }, function (err) {
                });
            };

            /**
             * タグ検索
             */
            ctrl.searchByTags = function() {

                // パラメーター化
                var param = '';
                ctrl.tagIds.forEach(function(tagId) {
                    param += '&tags=' + tagId;
                });
                var requestUri = '/client/home/search?search=' + encodeURI(ctrl.searchType) + param;
                $window.location.href = requestUri;
            }

            ctrl.init();
        }
    ]);
})();
