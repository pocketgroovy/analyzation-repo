(function(){
    'use strict';

    let app = angular.module('BijinApp');

    /**
     * キャスト一覧はmodal,指名チェック等SPA的なものが多いのでangularでページ出力
     */
    app.controller('CastController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'commonUtilityService', 'prefectureValue', 'enterpriseTagsResource', 'skillResource', 'urlSmallService', 'extendWebsiteResource', 'countryValue',
            function($scope, $modal, $window, bootstrapModal, commonUtilityService, prefectureValue, enterpriseTagsResource, skillResource, urlSmallService, extendWebsiteResource, countryValue) {

                let ctrl = this;
                const MAX_OFFER_SIZE = 10;
                const BASE_PATH = "/enterprise/cast-list";
                ctrl.countryValue = countryValue;
                ctrl.prefectureValue = prefectureValue;
                console.log(prefectureValue);

                ctrl.castGenre = {} // cast_genreマスタ（お仕事希望ジャンル）
                ctrl.checkedProfileCodes = {}; // チェックされたキャスト
                ctrl.checkedCastData = {}; // チェックされたキャストのプロフィールデータ
                ctrl.queryWord = ""; // 検索ワード
                ctrl.sortBy = "0"; // 並び替え

                /**
                 * 初期化
                 * @param page
                 */
                ctrl.init = function(page, castGenre, skillGenre, queryWord, sortBy, entry,selectedTagId, models, tags, isProduction) {
                    ctrl.page = page;
                    ctrl.castGenre = castGenre;
                    ctrl.skillGenre = skillGenre;
                    ctrl.queryWord = queryWord;
                    ctrl.entry = entry;
                    ctrl.selectedTagId = selectedTagId;
                    ctrl.sortBy = String(sortBy);
                    ctrl.page.number++;
                    ctrl.tags = tags;
                    if (models != null && Object.keys(models).length > 0) {
                        ctrl.checkedCastData = models;
                        Object.keys(models).forEach(function(key){
                            ctrl.checkedProfileCodes[key] = true;
                        });
                        ctrl.hasChecked = true;
                    }
                    ctrl.isProduction = isProduction;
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
                    if (ctrl.queryWord) {
                        url = url + '&q=' + ctrl.queryWord;
                    }

                    // order
                    if (ctrl.sortBy) {
                        url = url + '&o=' + ctrl.sortBy;
                    }

                    // entry
                    if (ctrl.entry != null && ctrl.entry == 2) {
                        url = url + '&entry=' + ctrl.entry;
                    }
                    // tagid
                    if (ctrl.selectedTagId != null) {
                        url = url + '&tid=' + ctrl.selectedTagId;
                    }

                    //選択中の指名キャスト
                    if (ctrl.checkedProfileCodes != null && Object.keys(ctrl.checkedProfileCodes).length > 0) {
                        url = url + '&casts=' + Object.keys(ctrl.checkedProfileCodes).join(',');
                    }

                    return url;
                }
                ctrl.changeSort = function() {

                    let url = BASE_PATH;

                    // size
                    if (ctrl.page.size) {
                        url = url + '?s=' + ctrl.page.size;
                    }

                    // query
                    if (ctrl.queryWord) {
                        url = url + '&q=' + ctrl.queryWord;
                    }

                    // order
                    if (ctrl.sortBy) {
                        url = url + '&o=' + ctrl.sortBy;
                    }

                    // entry
                    if (ctrl.entry != null && ctrl.entry == 2) {
                        url = url + '&entry=' + ctrl.entry;
                    }
                    // tagid
                    if (ctrl.selectedTagId != null) {
                        url = url + '&tid=' + ctrl.selectedTagId;
                    }

                    //選択中の指名キャスト
                    if (ctrl.checkedProfileCodes != null && Object.keys(ctrl.checkedProfileCodes).length > 0) {
                        url = url + '&casts=' + Object.keys(ctrl.checkedProfileCodes).join(',');
                    }
                    
                    return url;
                }
                /**
                 * 検索
                 */
                ctrl.search = function() {
                    let url = BASE_PATH;

                    // size
                    if (ctrl.page.size) {
                        url = url + '?s=' + ctrl.page.size;
                    }

                    // order
                    if (ctrl.sortBy) {
                        url = url + '&o=' + ctrl.sortBy;
                    }

                    // entry
                    if (ctrl.entry != null && ctrl.entry == 2) {
                        url = url + '&entry=' + ctrl.entry;
                    }
                    // tagid
                    if (ctrl.selectedTagId != null) {
                        url = url + '&tid=' + ctrl.selectedTagId;
                    }

                    //選択中の指名キャスト
                    if (ctrl.checkedProfileCodes != null && Object.keys(ctrl.checkedProfileCodes).length > 0) {
                        url = url + '&casts=' + Object.keys(ctrl.checkedProfileCodes).join(',');
                    }

                    url = url + "&q=" + ctrl.queryWord
                    $window.location.href = url;
                }

                ctrl.tagSelected = function(tag, cantEntry) {
                    let url = BASE_PATH;

                    // size
                    if (ctrl.page.size) {
                        url = url + '?s=' + ctrl.page.size;
                    }

                    // order
                    if (ctrl.sortBy) {
                        url = url + '&o=' + ctrl.sortBy;
                    }

                    // entry
                    if (cantEntry != null && cantEntry) {
                        url = url + '&entry=2';
                    }
                    // tagid
                    if (tag != null) {
                        url = url + '&tid=' + tag.id;
                    }

                    //選択中の指名キャスト
                    if (ctrl.checkedProfileCodes != null && Object.keys(ctrl.checkedProfileCodes).length > 0) {
                        url = url + '&casts=' + Object.keys(ctrl.checkedProfileCodes).join(',');
                    }

                    url = url + "&q=" + ctrl.queryWord
                    $window.location.href = url;
                }

                /**
                 * ソート
                 */
                ctrl.sort = function() {
                    $window.location.href = ctrl.changeSort();
                }

                ctrl.changePagination = function() {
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
                 * 詳細
                 *
                 * @param userId
                 */
                ctrl.detail = function(cast) {
                    let skill;
                    skillResource.list({profileCode: cast.profileCode}, function(skillList) {
                        skill = skillList;
                        extendWebsiteResource.list({modelId: cast.userId}, function (extendWebsiteList) {
                            $modal.open({
                                templateUrl: 'cast_detail',
                                controller: 'CastDetailController as ctrl',
                                size: 'max900',
                                resolve: {
                                    cast : function() {
                                        return angular.copy(cast);
                                    },
                                    castGenre : function() {
                                        return angular.copy(ctrl.castGenre);
                                    },
                                    skill : function () {
                                        return angular.copy(skill);
                                    },
                                    skillGenre : function() {
                                        return angular.copy(ctrl.skillGenre);
                                    },
                                    extendWebsites : function () {
                                        return angular.copy(extendWebsiteList);
                                    }
                                }
                            });
                        }, function (err) {

                        });
                    }, function(err) {

                    });
                }

                /**
                 * オファー依頼
                 *
                 * @param profileCode
                 */
                ctrl.offer = function(profileCode) {
                    $window.location.href = "/enterprise/offer-nominate?casts=" + profileCode;
                }

                /**
                 * オファー一括依頼
                 */
                ctrl.offerSelected = function() {
                    let profileCodes = Object.keys(ctrl.checkedProfileCodes).join(',');
                    $window.location.href = "/enterprise/offer-nominate?casts=" + profileCodes;
                }

                /**
                 * checkの着脱
                 * @param cast
                 */
                ctrl.checkCast = function(cast) {

                    // 最大チェック容量を超えているか
                    let checkedCastNum = commonUtilityService.countElementInObject(ctrl.checkedProfileCodes, true);
                    if (checkedCastNum > MAX_OFFER_SIZE) {
                        bootstrapModal.alert('指名オファーを一度に送れる人数は最大10名までです。');
                        delete ctrl.checkedProfileCodes[cast.profileCode];
                    }

                    // チェックされているか（プロフィールコードが1つでも指定されているか）
                    ctrl.hasChecked = checkedCastNum > 0 ? true : false;

                    // 指定castがobject内で有効であればデータオブジェクトに登録、そうでなければ削除
                    if (Object.keys(ctrl.checkedProfileCodes).indexOf(cast.profileCode) > -1 && ctrl.checkedProfileCodes[cast.profileCode]) {
                        ctrl.checkedCastData[cast.profileCode] = cast;
                    } else {
                        delete ctrl.checkedCastData[cast.profileCode];
                    }
                }

                /**
                 * チェックされたキャストの削除
                 * @param cast
                 */
                ctrl.removeCast = function(cast) {
                    delete ctrl.checkedProfileCodes[cast.profileCode];
                    ctrl.checkCast(cast);
                }

                /**
                 * 与えられた都道府県IDに沿ったラベルを返却する。
                 *
                 * @param prefectureId
                 * @returns {*}
                 */
                ctrl.getPrefectureLabel = function(prefectureId) {
                    return prefectureValue[prefectureId];
                }

                /**
                 * 与えられた日時から年齢を返す。
                 * model.birthdateの値から計算し年齢を返却。
                 *
                 * @param date
                 * @returns {*}
                 */
                ctrl.getAge = function(date) {
                    let age = ctrl.calcAge(date);
                    return (age === null) ? '-' : age;
                }

                ctrl.calcAge = function(date) {

                    if (date) {
                        var birth = new Date(date); // ここに誕生日を書いてください
                        var y2 = ctrl.paddingZero(birth.getFullYear(), 4);
                        var m2 = ctrl.paddingZero(birth.getMonth() + 1, 2);
                        var d2 = ctrl.paddingZero(birth.getDate(), 2);

                        var today = new Date();
                        var y1 = ctrl.paddingZero(today.getFullYear(), 4);
                        var m1 = ctrl.paddingZero(today.getMonth() + 1, 2);
                        var d1 = ctrl.paddingZero(today.getDate(), 2);

                        return Math.floor((Number(y1 + m1 + d1) - Number(y2 + m2 + d2)) / 10000);
                    } else {
                        return null
                    }
                }

                ctrl.paddingZero = function (num, digit) {
                    return ('0000' + num).slice(-1 * digit);
                }

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                }
            }
        ]);
})();
