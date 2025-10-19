(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('GenreListController',
        ['$scope', 'errorHandler', '$modal', '$q', 'bootstrapModal', 'genreResource', 'genreStatusResource', '$window', 'castlistResource', 'inputValidator',
        function($scope, errorHandler, $modal, $q, bootstrapModal, genreResource, genreStatusResource, $window, castlistResource, inputValidator) {
            var ctrl = this;

            ctrl.ganreStatus = {
                0 : "無効",
                1 : "有効",
                3 : "削除"
            };

            ctrl.negativeStatus = {
                0 : "ポジティブ",
                1 : "ネガティブ",
                null : "どちらでもない"
            };

            ctrl.searchval = {
            	genreTag : null,
            	genreTagId : null
            };

            ctrl.sort = {
            	column : null,
            	value : null
            };

            ctrl.check = {
            	genreSelected : null,
                genreIdSelected : null
            }

            ctrl.hintForId = {
            	place : "部分一致"
            }

            ctrl.searchval.statusFlag = "1";

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
              genreResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    genreTag: ctrl.searchval.genreTag,
                    sortColumn: ctrl.sort.column,
                    order: ctrl.sort.value,
                    negativeFlag: ctrl.searchval.negativeFlag,
                    status: ctrl.searchval.statusFlag,
                    genreTagId: ctrl.searchval.genreTagId ? inputValidator.checkContainFullNumber(ctrl.searchval.genreTagId) ? ctrl.searchval.genreTagId : 0 : null
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                });
            };

            // 検索時設定
            ctrl.search = function () {
            	ctrl.searchval.genreTag = ctrl.check.genreSelected ? ctrl.searchText : null;
                ctrl.searchval.negativeFlag = ctrl.negativeSearchValue;
                ctrl.searchval.statusFlag = ctrl.statusSearchValue;
                ctrl.searchval.genreTagId = ctrl.check.genreIdSelected ? ctrl.searchText : null;
            	ctrl.sort.column = null;
                ctrl.sort.value = null;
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

            // 新規登録・タグ名編集
            ctrl.openCreateModal = function (genre) {
                if (genre==null) {
                    $modal.open({
                        templateUrl: 'genre_create_modal',
                        controller: 'GenreRegisterController as ctrl',
                        size: 'lg',
                        backdrop: 'static',
                        resolve: {
                          genre : function () {
                                return {
                                    genre: null,
                                    newFlag: 1
                                }
                            }
                        }
                    }).result.then(
                        function() {
                            ctrl.load();
                        }
                    );
                } else {
                    $modal.open({
                        templateUrl: 'genre_create_modal',
                        controller: 'GenreRegisterController as ctrl',
                        size: 'lg',
                        backdrop: 'static',
                        resolve: {
                          genre : function () {
                                return {
                                    genre: angular.copy(genre),
                                    newFlag: 0
                                }
                            }
                        }
                    }).result.then(
                        function() {
                            ctrl.load();
                        }
                    );
                }
            };

            // tagモーダル
            ctrl.openTagModal = function (genre) {
                $modal.open({
                    templateUrl:'genre_tag_modal',
                    controller: 'GenreRegisterController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                      genre : function () {
                            return {
                                genre: angular.copy(genre)
                            }
                        }
                    }
                }).result.then(
                    function() {
                        ctrl.load();
                    }
                );
            };

            // キャスト登録モーダル
            ctrl.openCsvCastRegistModal = function (genre) {
                $modal.open({
                    templateUrl:'bundle_csvregist_modal',
                    controller: 'GenreCsvRegistController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                        genre : function () {
                            return angular.copy(genre);
                        }
                    }
                });
            };

            // castlist新規作成モーダル
            ctrl.openCastlistModal = function (genre) {
                castlistResource.exist({
                    tagId : genre.id
                }, function(data){
                    if (data!=null && data.id>0){
                        // 既存の場合は一覧へ遷移
                        $window.location.href = "/admin/castlist";
                    }else{
                        $modal.open({
                            templateUrl:'castlist_edit_modal',
                            controller: 'CastlistEditController as ctrl',
                            size: 'lg',
                            backdrop: 'static',
                            resolve: {
                                tagcastlist : function () {
                                    return {
                                        genre: angular.copy(genre),
                                        newFlag: 1
                                    }
                                }
                            }
                        });
                    }
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            //ステータス変更
            ctrl.changeStatus = function(genreId, newStatus) {
                genreStatusResource.updateStatus({id: genreId, status: newStatus}, function (data) {
                    bootstrapModal.alert('ステータスを変更しました').result.then(function () {
                        ctrl.load();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };
            
            //タグ削除
            ctrl.deleteTag = function(genreId) {
            	genreStatusResource.deleteTag({id: genreId}, function (data) {
                    bootstrapModal.alert('タグを削除しました').result.then(function () {
                        ctrl.load();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

        }
    ]);
})();