(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('TagController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'prefectureValue', 'enterpriseTagsResource',
            function($scope, $modal, $window, bootstrapModal, prefectureValue, enterpriseTagsResource) {

                let ctrl = this;
                ctrl.page = {};
                const BASE_PATH = "/enterprise/cast-tag";

                // 検索ワード
                ctrl.searchWord = '';
                ctrl.sortBy = 'createdBy';

                ctrl.init = function(page, size, query, order, total) {
                    ctrl.page.number = page;
                    ctrl.page.size = size;
                    ctrl.page.totalElements = total;
                    ctrl.searchWord = query;
                    ctrl.sortBy = order;
                }

                ctrl.changePagination = function() {
                    $window.location.href = ctrl.makeUrl();
                }

                ctrl.makeUrl = function() {

                    let url = BASE_PATH;

                    // page
                    if (ctrl.page.number) {
                        url = url + '?p=' + ctrl.page.number;
                    }

                    // size
                    if (ctrl.page.size) {
                        url = url + '&s=' + ctrl.page.size;
                    }

                    // query
                    if (ctrl.searchWord) {
                        url = url + '&q=' + ctrl.searchWord;
                    }

                    // order
                    if (ctrl.sortBy) {
                        url = url + '&o=' + ctrl.sortBy;
                    }

                    return url;
                }

                /**
                 * タグ検索
                 */
                ctrl.searchTags = function(link) {
                    // 検索ワードを入力したので、全てクリアで検索でok
                    $window.location.href = link + '?q=' + ctrl.searchWord;
                }

                /**
                 *
                 */
                ctrl.selectSort = function(link) {
                    $window.location.href = ctrl.makeUrl();
                }

                /**
                 * タグの登録
                 */
                ctrl.registerTag = function() {
                    $modal.open({
                        templateUrl: 'tag_create',
                        controller: 'TagCreateController as ctrl',
                        size: 'max900'
                    });
                }

                /**
                 * タグの編集
                 */
                ctrl.editTag = function(tagId) {

                    // tagを取得
                    enterpriseTagsResource.get({id: tagId},
                        function(tag) {
                            let profileCodes = [];
                            const tagInfo = tag.find(tag => tag.id === tagId);
                            tagInfo.modelTags.forEach(function(relationTag) {
                                    profileCodes.push(relationTag.profileCode);
                                })
                            tagInfo.profileCodes = profileCodes.join(',');
                            $modal.open({
                                templateUrl: 'tag_edit',
                                controller: 'TagEditController as ctrl',
                                size: 'max900',
                                resolve: {
                                    tag: function() {
                                        return angular.copy(tagInfo);
                                    }
                                }
                            });
                        }, function(error) {
                            //errorHandler(error);
                        }
                    );
                }

                ctrl.deleteTag = function(tagId) {
                    bootstrapModal.confirm('タグを削除しますか？', 'タグの削除').result.then(function() {
                        enterpriseTagsResource.delete({id: tagId},
                            function() {
                                bootstrapModal.alert('タグを削除しました', 'タグの削除').result.then(function() {
                                    $window.location.reload();
                                })
                            }, function(error) {
                            }
                        );

                    }, function(err) {
                        //errorHandler.handle(err);
                    });

                }

            }
        ]);
})();
