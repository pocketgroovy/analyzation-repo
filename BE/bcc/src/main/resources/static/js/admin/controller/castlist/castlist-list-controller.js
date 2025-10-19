(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CastlistListController',
        ['$scope', 'errorHandler', '$modal', '$q', 'bootstrapModal', 'castlistResource', '$window',
        function($scope, errorHandler, $modal, $q, bootstrapModal, castlistResource, $window) {
            var ctrl = this;
            ctrl.showAvailable = {
                0 : "無効",
                1 : "有効",
            };

            ctrl.search = {
                column : null,
                value : null
            }

            ctrl.sort = {
                column : null,
                value : null
            }

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
              castlistResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    searchUrlCode:ctrl.check.urlCodeSelected,
                    searchCastlistName:ctrl.check.castlistNameSelected,
                    searchGenreTagName:ctrl.check.genretagNameSelected,
                    searchTagId : ctrl.check.tagIdSelected,
                    searchValue: ctrl.search.value,
                    sortColumn: ctrl.sort.column,
                    order: ctrl.sort.value
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                });
            };

            // 検索時設定
            ctrl.search = function () {
                ctrl.page.number = 1;
                ctrl.load();
            };

            // ソート時設定
            ctrl.sort = function (sortColumn,value) {
                ctrl.sort.column = sortColumn;
                ctrl.sort.value = value;
                ctrl.page.number = 1;
                ctrl.load();
            };

            // 新規作成
            ctrl.movePage = function () {
                $window.location.href = "/admin/genre";
            }

            // 詳細モーダル
            ctrl.openDetailModal = function (cl, adminRole) {
                $modal.open({
                    templateUrl:'castlist_detail_modal',
                    controller: 'CastlistDetailController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                        tagcastlist : function () {
                            return {
                                cl: angular.copy(cl),
                                adminRole: adminRole
                            }
                        }
                    }
                });
            };

            // 該当キャスト登録モーダル
            ctrl.openCsvCastRegistModal = function (cl, adminRole) {
                $modal.open({
                    templateUrl:'bundle_csvregist_modal',
                    controller: 'CastlistCsvRegistController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                        tagcastlist : function () {
                            return {
                                cl: angular.copy(cl),
                                adminRole: adminRole
                            }
                        }
                    }
                });
            };

            ctrl.openPage = function(path){
                $window.open(path,"_blank");
            };
        }
    ]);
})();