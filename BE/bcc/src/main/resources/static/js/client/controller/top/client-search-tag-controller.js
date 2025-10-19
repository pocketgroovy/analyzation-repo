(function() {
    'use strict';
    let app = angular.module('BijinApp');
    app.controller('ClientSearchTagController', [ '$scope', '$modalInstance', 'searchCastGenreValue',
        function($scope, $modalInstance, searchCastGenreValue) {

            let ctrl = this;
            ctrl.searchCastGenre = searchCastGenreValue;
            ctrl.all = {};
            ctrl.tags = [] // 指定されているタグ

            /**
             * 登録
             */
            ctrl.addTags = function() {
                $modalInstance.close(ctrl.tags);
            }

            /**
             * xボタン
             */
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            /**
             * ALLクリック時の挙動
             * @param genreId
             */
            ctrl.clickAll = function(genreId) {
                let tags = ctrl.searchCastGenre[genreId].hasGenre;
                if (ctrl.all[genreId]) {
                    // 既にallフラグが立ってる場合は、全てのタグを排除してフラグを折る
                    tags.forEach(setTag => {
                        ctrl.tags = ctrl.tags.filter(tag => tag.id !== setTag.id);
                    })
                } else {
                    // allフラグがたっていない場合は入れ込む
                    tags.forEach(setTag => {
                        if (!ctrl.hasTag(setTag.id)) {
                            ctrl.tags.push({id: setTag.id, label: setTag.label});
                        }
                    })
                }
                ctrl.all[genreId] = !ctrl.all[genreId];
            }

            /**
             * タグをクリック
             * @param tagId
             */
            ctrl.clickTag = function(genreId, tagId, tagLabel) {
                if (ctrl.hasTag(tagId)) {
                    ctrl.tags = ctrl.tags.filter(tag => tag.id !== tagId);
                } else {
                    ctrl.tags.push({id: tagId, label: tagLabel});
                }

                // ジャンルallを満たしているか
                let genre = ctrl.searchCastGenre[genreId];
                let tagIds = Object.keys(genre.hasGenre);
                let all = true;
                tagIds.forEach(function(tagId) {
                    if (!ctrl.hasTag(tagId)) {
                        all = false;
                    }
                });
                ctrl.all[genreId] = all;
            }

            /**
             * 指定タグを保持しているか
             * @param tagId
             * @returns {boolean}
             */
            ctrl.hasTag = function(tagId) {
                let find = ctrl.tags.find(tag => tag.id == tagId);
                return typeof find !== 'undefined';
            }

        }]);
})();