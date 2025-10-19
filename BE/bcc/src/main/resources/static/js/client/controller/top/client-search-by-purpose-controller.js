(function() {
    'use strict';
    let app = angular.module('BijinApp');
    app.controller('ClientSearchByPurposeController', [ '$scope', '$window', '$modalInstance', '$modal', 'type', 'modelSearchResource', 'searchCastByPurposeValue', 'searchCastByPurposeCategoryValue', 'searchCastByPurposeAreaValue',
        function($scope, $window, $modalInstance, $modal, type, modelSearchResource, searchCastByPurposeValue, searchCastByPurposeCategoryValue, searchCastByPurposeAreaValue) {

            let ctrl = this;

            // 初期化
            ctrl.total = 0;
            ctrl.type = type;
            ctrl.currentTags = angular.copy(searchCastByPurposeValue[ctrl.type]);
            ctrl.category = searchCastByPurposeCategoryValue;
            ctrl.showAgeInput = false;
            ctrl.ageSelected = false;
            ctrl.searchCastArea = searchCastByPurposeAreaValue;

            // 検索パラメータ
            ctrl.searchType = 1; // OR検索
            ctrl.sortColumn = 'priority'; // 並べ替え（default: model.priority）
            ctrl.order = 'desc'; // 並べ替え順序（default: desc 降順）
            ctrl.isYoutubeUrl = false // 動画検索（default: false 動画の所持を確認しない）
            ctrl.genderList = []; // 性別。複数選べるがここでは1つずつ。
            ctrl.minAge = ""; // 年齢下限（default: '' 0を指定するとサーバー側で指定排除されるため、送信時は0へ）
            ctrl.maxAge = ""; // 年齢上限（default: '' 0を指定するとサーバー側で指定排除されるため、送信時は0へ）
            ctrl.selectAllPrefecture = true; // 全国選択
            ctrl.areas = {
                1: true,
                2: true,
                3: true,
                4: true,
                5: true,
                6: true
            }; // エリア選択
            ctrl.currentPrefectureId = [];

            /**
             * 初期起動関数
             */
            ctrl.init = function() {
                if (ctrl.type == 7) {
                    ctrl.sortColumn = 'instagram';
                }
                else if (ctrl.type == 9) {
                    ctrl.showAgeInput = true;
                    ctrl.ageSelected = true;
                    ctrl.minAge = 16;
                    ctrl.maxAge = 25;
                }
                ctrl.searchModelsByTag();
            }

            /**
             * モーダルクローズ（dismiss）
             */
            ctrl.dismiss = function() {
                $modalInstance.dismiss();
            }

            /**
             * 目的変更
             */
            ctrl.changePurpose = function() {
                ctrl.init();
                ctrl.currentTags = angular.copy(searchCastByPurposeValue[ctrl.type]);
            }

            /**
             * タグの削除
             * @param id
             */
            ctrl.deleteTag = function(id) {
                ctrl.currentTags = ctrl.currentTags.filter(tag => tag.id !== id);
                ctrl.searchModelsByTag();
            }

            /**
             * タグの追加モーダルオープン
             */
            ctrl.openAddTag = function() {
                let modal = $modal.open({
                    templateUrl: 'tag',
                    controller: 'ClientSearchTagController as ctrl',
                    size: 'top-purpose'
                });

                modal.result.then(
                    function(tags) {
                        const base = angular.copy(ctrl.currentTags);
                        tags.forEach(tag => {
                            let duplicate = base.find(selected => parseInt(tag.id) === selected.id);
                            if (typeof duplicate === 'undefined') {
                                ctrl.currentTags.push(tag);
                            }
                        })
                        ctrl.searchModelsByTag();
                    }
                );
            }

            /**
             * 動画設定
             * @param set
             */
            ctrl.setMovie = function(set) {
                ctrl.isYoutubeUrl = set;
                ctrl.searchModelsByTag();
            }

            /**
             * 性別設定
             * @param gender
             */
            ctrl.setGender = function(gender) {
                ctrl.genderList = []; // ここでは1つの値しかセットできないので常に初期化していい
                if (gender == null) {
                    ctrl.genderList = "";
                } else {
                    ctrl.genderList.push(gender);
                }
                ctrl.searchModelsByTag();
            }

            /**
             * 年齢リセット
             */
            ctrl.resetAge = function() {
                ctrl.showAgeInput = false;
                ctrl.minAge = "";
                ctrl.maxAge = "";
                ctrl.searchModelsByTag();
            }

            /**
             * 年齢変更時リクエスト
             */
            ctrl.changeAge = function() {
                ctrl.searchModelsByTag();
            }

            /**
             * 全国押下
             */
            ctrl.prefectureAll = function() {
                Object.keys(ctrl.areas).forEach(key => {
                    ctrl.areas[key] = !ctrl.selectAllPrefecture;
                })
                ctrl.selectAllPrefecture = !ctrl.selectAllPrefecture
                ctrl.makePrefectureList();
                ctrl.searchModelsByTag();
            }

            /**
             * 各地域押下
             * @param areaId
             */
            ctrl.selectArea = function(areaId) {
                ctrl.areas[areaId] = !ctrl.areas[areaId];
                ctrl.selectAllPrefecture = ctrl.isAllArea();
                ctrl.makePrefectureList();
                ctrl.searchModelsByTag();
            }

            /**
             * 1つでもfalseを持つエリアがあるかどうか
             * @returns {boolean}
             */
            ctrl.isAllArea = function() {
                let area = Object.keys(ctrl.areas).find(key => !ctrl.areas[key]);
                return typeof area === 'undefined' ? true : false;
            }

            /**
             * エリアを都道府県に変換
             */
            ctrl.makePrefectureList = function() {
                ctrl.currentPrefectureId = [];
                Object.keys(ctrl.areas).forEach(key => {
                    if (ctrl.areas[key]) {
                        ctrl.currentPrefectureId = ctrl.currentPrefectureId.concat(ctrl.searchCastArea[key]);
                    }
                })
            }


            /**
             * バックエンドリクエスト（件数取得）
             */
            ctrl.searchModelsByTag = function () {

                // 在住都道府県設定
                let currentPrefectureId = "";
                if (!ctrl.selectAllPrefecture && ctrl.currentPrefectureId.length > 0) {
                    currentPrefectureId = ctrl.currentPrefectureId;
                }

                modelSearchResource.getPage({
                    pageNumber: 0,
                    pageSize: 2,
                    typeId: 0,
                    word: "",
                    minHeight: 0,
                    maxHeight: 0,
                    minAge: (ctrl.minAge == '' || ctrl.minAge == null) ? 0 : parseInt(ctrl.minAge),
                    maxAge: (ctrl.maxAge == '' || ctrl.maxAge == null) ? 0 : parseInt(ctrl.maxAge),
                    averageEvaluation: 0,
                    appointments: 0,
                    isYoutubeUrl: ctrl.isYoutubeUrl,
                    //currentPrefectureId: "",
                    currentPrefectureList: currentPrefectureId,
                    occupation: "",
                    performance: "",
                    bornPrefectureId: "",
                    genreTagName: "",
                    sortColumn: ctrl.sortColumn,
                    order: ctrl.order,
                    genderList: (Array.isArray(ctrl.genderList) && ctrl.genderList.length > 0) ? ctrl.genderList : "",
                    referencePrice: "",
                    minReferencePrice: 0,
                    maxReferencePrice: 0,
                    searchType: ctrl.searchType,
                    tags: (Array.isArray(ctrl.currentTags) && ctrl.currentTags.length > 0) ? ctrl.currentTags.map(tag => tag.id) : ""
                }, function (data) {
                    ctrl.total = data.totalElements;
                }, function (err) {
                    //errorHandler.handle(err);
                    console.log(err);
                });
            };

            /**
             * タグ検索
             */
            ctrl.search = function() {

                let requestUri = '/client/cast/search?search=' + encodeURI(ctrl.searchType);

                // パラメータ
                let param = '';
                if (ctrl.currentTags.length > 0) {
                    ctrl.currentTags.forEach(tag => {
                        param += '&tags=' + tag.id;
                    })
                }

                let minAge = (ctrl.minAge == '' || ctrl.minAge == null || ctrl.minAge == 0) ? 0 : parseInt(ctrl.minAge);
                param += '&minAge=' + minAge;
                let maxAge = (ctrl.maxAge == '' || ctrl.maxAge == null || ctrl.maxAge == 0) ? 0 : parseInt(ctrl.maxAge);
                param += '&maxAge=' + maxAge;
                param += '&isYoutubeUrl=' + ctrl.isYoutubeUrl;
                param += '&sortColumn=' + ctrl.sortColumn;
                param += '&order=' + ctrl.order;
                if (Array.isArray(ctrl.genderList) && ctrl.genderList.length > 0) {
                    ctrl.genderList.forEach(gender => {
                        param += '&gender=' + gender;
                    })
                }

                if (!ctrl.selectAllPrefecture && ctrl.currentPrefectureId.length > 0) {
                    ctrl.currentPrefectureId.forEach(id => {
                        param += '&currentPrefectureId=' + id;
                    })
                }

                // 実行
                $window.location.href = requestUri + param;
            }

        }]);
})();