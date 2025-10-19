(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('CastEditController',
        ['$scope', '$modal', '$window', 'castResource', 'errorHandler', 'bootstrapModal', '$modalInstance', 'cast', 'castGenre', 'skill', 'skillGenre', 'prefectureGroupValue',　'prefectureGroupValueForEnterprise', 'birthplaceValueForEnterprise', 'occupationValueForEnterprise', 'prefectureValue', 'hasChildValue', 'hasMarriageValue', 'skillResource', 'callerScreen', 'resizeImage', 'extendWebsites', 'extendWebsiteResource', 'countryValue', 'yubinbangoService',
            function($scope, $modal, $window, castResource, errorHandler, bootstrapModal, $modalInstance, cast, castGenre, skill, skillGenre, prefectureGroupValue, prefectureGroupValueForEnterprise, birthplaceValueForEnterprise, occupationValueForEnterprise, prefectureValue, hasChildValue, hasMarriageValue, skillResource, callerScreen, resizeImage, extendWebsites, extendWebsiteResource, countryValue, yubinbangoService) {

                let ctrl = this;
                ctrl.cast = cast;
                ctrl.skill = skill;
                ctrl.skillGenre = skillGenre;
                ctrl.countryValue = countryValue;
                //clear cache in cloudfront when change image
                ctrl.hasMarriage = ctrl.cast.hasMarriage == null ? 'null' : ''+ctrl.cast.hasMarriage ;
                ctrl.hasChild = ctrl.cast.hasChild == null ? 'null' : ''+ctrl.cast.hasChild;
                ctrl.gender = ctrl.cast.gender ? ctrl.cast.gender : 'null';
                ctrl.showDialog = [];
                ctrl.showDialogFlag = false;
                if (ctrl.cast.bmsImageHash1 != null) {
                    ctrl.cast.bmsImageHash1 = ctrl.cast.bmsImageHash1 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.cast.image2 != null) {
                    ctrl.cast.image2 = ctrl.cast.image2 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.cast.image3 != null) {
                    ctrl.cast.image3 = ctrl.cast.image3 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.cast.image4 != null) {
                    ctrl.cast.image4 = ctrl.cast.image4 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }

                let skillNo = ctrl.skill.length;
                ctrl.isSkillMax = false;
                ctrl.showSkill = [
                    false,
                    false,
                    false,
                    false,
                    false,
                    false,
                    false,
                    false,
                ];

                ctrl.validated = true;

                // init
                for (let i = 0; i < ctrl.skill.length; i++) {
                    ctrl.showSkill[i] = true;
                }

                ctrl.addSkill = function() {
                    ctrl.showSkill[skillNo] = true;
                    if (skillNo == (ctrl.showSkill.length - 1)) {
                        ctrl.isSkillMax = true;
                    }
                    skillNo++;
                }

                // extend website
                ctrl.extendWebsites;
                if (extendWebsites == null){
                    ctrl.extendWebsites = [];
                } else {
                    ctrl.extendWebsites = extendWebsites;
                }

                ctrl.isExtendWebsitesMax = false;

                ctrl.addExtendWebsite = function() {
                    let extendWebsiteDump = {
                        id: 0,
                        modelId: null,
                        websiteTitle: null,
                        url: null,
                        followerCount: null
                    }
                    if (ctrl.extendWebsites.length < 5) {
                        ctrl.extendWebsites.push(extendWebsiteDump);
                    }
                }

                // 初期化
                ctrl.init = function() {
                    if(ctrl.cast){
                        if(ctrl.cast.height == 0)ctrl.cast.height = "";
                        if(ctrl.cast.weight == 0)ctrl.cast.weight = "";
                        if(ctrl.cast.bust == 0)ctrl.cast.bust = "";
                        if(ctrl.cast.waist == 0)ctrl.cast.waist = "";
                        if (ctrl.cast.instagramFollowerCount == 0) ctrl.cast.instagramFollowerCount = "";
                        if (ctrl.cast.tiktokFollowerCount == 0) ctrl.cast.tiktokFollowerCount = "";
                        if (ctrl.cast.youtubeChannelRegisteredCount == 0) ctrl.cast.youtubeChannelRegisteredCount = "";
                        if (ctrl.cast.twitterFollowerCount == 0) ctrl.cast.twitterFollowerCount = "";
                    }
                }

                ctrl.isCorrectUrlFormat = function(url) {
                    let urlRegex = new RegExp("^(http)(s)?:\\/\\/.*");
                    if (urlRegex.test(url)){
                        return true;
                    }
                    return false;
                }

                ctrl.isCorrectFollowNumberFormat = function(followNumber) {
                    let urlRegex = new RegExp("^[0-9]+$");
                    return urlRegex.test(followNumber);

                }

                ctrl.validateExtendWebsite = function() {
                    let validated =true;
                    let followerRegex = new RegExp("^[0-9]+$");
                    ctrl.extendWebsites.forEach(function (extendWebsite) {
                        extendWebsite.followerCount = extendWebsite.followerCount == "" ? null : extendWebsite.followerCount;
                        if (extendWebsite.websiteTitle && extendWebsite.websiteTitle.replace(/\s+/g, '') !== "") {
                            if (!extendWebsite.url || extendWebsite.url.replace(/\s+/g, '') === "") {
                                validated = false;
                            } else if (extendWebsite.url.indexOf("http://") != 0 && extendWebsite.url.indexOf("https://") != 0) {
                                validated = false;
                            }
                            if (!extendWebsite.followerCount) {
                                validated = false;
                            }
                            if (extendWebsite.followerCount && !followerRegex.test(extendWebsite.followerCount)) {
                                validated = false;
                            }
                        }
                        if (extendWebsite.url && extendWebsite.url.replace(/\s+/g, '') !== "") {
                            if (extendWebsite.url.indexOf("http://") != 0 && extendWebsite.url.indexOf("https://") != 0) {
                                validated = false;
                            }
                            if (!extendWebsite.websiteTitle || extendWebsite.websiteTitle.replace(/\s+/g, '') === "") {
                                validated = false;
                            }
                            if (!extendWebsite.followerCount) {
                                validated = false;
                            }
                            if (extendWebsite.followerCount && !followerRegex.test(extendWebsite.followerCount)) {
                                validated = false;
                            }
                        }
                        if (extendWebsite.followerCount) {
                            if (!followerRegex.test(extendWebsite.followerCount)) {
                                validated = false;
                            }
                            if (!extendWebsite.url || extendWebsite.url.replace(/\s+/g, '') === "") {
                                validated = false;
                            } else if (extendWebsite.url.indexOf("http://") != 0 && extendWebsite.url.indexOf("https://") != 0) {
                                validated = false;
                            }
                            if (!extendWebsite.websiteTitle || extendWebsite.websiteTitle.replace(/\s+/g, '') === "") {
                                validated = false;
                            }
                        }

                        ctrl.validated = validated;
                    })
                };

                /**
                 * 全ての活動希望エリアにチェックがついてるか
                 * @returns {boolean}
                 */
                ctrl.isAllPrefecture = function() {
                    let allSelected = Object.keys(ctrl.tmp.wishWorkPrefectureIds).find(key => !ctrl.tmp.wishWorkPrefectureIds[key])
                    return typeof allSelected === 'undefined' ? true : false;
                }


                // 値初期化
                ctrl.tmp = {} // 一時格納用
                ctrl.prefectureGroupValue = prefectureGroupValue;
                ctrl.prefectureGroupValueForEnterprise = prefectureGroupValueForEnterprise;
                ctrl.birthplaceValue = birthplaceValueForEnterprise; // 出身都道府県
                ctrl.occupationValue = occupationValueForEnterprise;
                ctrl.watch = false;

                // 活動希望エリア
                ctrl.tmp.wishWorkPrefectureIds = {};
                ctrl.cast.wishWorkPrefectureId.split(',').forEach(function(selected, index) {
                    ctrl.tmp.wishWorkPrefectureIds[index + 1] = selected == '1';
                })

                ctrl.wishWorkAll = ctrl.isAllPrefecture();

                //生年月日 入力値リセット
                ctrl.birthReset = function() {
                    ctrl.tmp.birthYear = "";
                    ctrl.tmp.birthMonth = "";
                    ctrl.tmp.birthDay = "";
                }

                // 生年月日用のプルダウンの値
                let time = new Date();
                let year = time.getFullYear();
                ctrl.year = [];
                ctrl.month = [];
                ctrl.day = [];
                ctrl.NowYear = year;

                ctrl.year.push("");
                ctrl.month.push("");
                ctrl.day.push("");

                for (let y = year; y >= 1900; y--) {
                    ctrl.year.push(y);
                }
                for (let m = 1; m <= 12; m++) {
                    ctrl.month.push(m);
                }
                for (let d = 1; d <= 31; d++) {
                    ctrl.day.push(d);
                }

                // 郵便番号
                if (ctrl.cast.hasOwnProperty('zip') && ctrl.cast.zip !== null) {
                    // separate
                    let separatedZip = ctrl.cast.zip.split('-');
                    ctrl.cast.zipFront = separatedZip[0];
                    ctrl.cast.zipRear = separatedZip[1];
                }

                ctrl.changeFlag = function() {
                    ctrl.watch = !ctrl.watch;
                }

                /**
                 * ラジオボタン用チェックを入れるべきか判定
                 *
                 * @param checkValue
                 * @param key
                 * @returns {[]}
                 */
                ctrl.match = function(checkValue, key){
                    if(key == 'null')key = null;
                    return angular.equals(checkValue, key)
                }

                /**
                 * 活動経験
                 * @param checkValue
                 * @param key
                 * @returns {*|boolean|(function(...[*]=))}
                 */
                ctrl.containsExperience = function(castHasExperiencesString, experienceKey) {
                    if (castHasExperiencesString) {
                        let castHasExperiences = castHasExperiencesString.split(',');
                        return _.contains(castHasExperiences, experienceKey);
                    }
                }

                /**
                 * お仕事希望ジャンルに現在設定されている値
                 *
                 * @param genre
                 * @param castGenreIds
                 * @returns {boolean}
                 */
                ctrl.containsGenreId = function(genre, castGenreIds) {
                    if (castGenreIds.indexOf(genre.id) > -1) {
                        return true;
                    }
                }

                /**
                 * CheckBoxに一個でもチェックがある場合にtrueを返す
                 * @param item
                 * @returns {boolean}
                 */
                ctrl.checkBoxValidate = function(item) {
                    let result = false;
                    for (let key in item) {
                        if (item[key] == true) {
                            result = true;
                        }
                    }
                    return result;
                }

                /**
                 * 活動希望都道府県に現在設定されている値
                 *
                 * @param castHasPrefectureIdString
                 * @param prefectureKey ex: [ {key: 1, value: "北海道", group: "北海道・東北"}, ... ]
                 * @returns {boolean}
                 */
                ctrl.containsPrefectureId = function(castHasPrefectureIdString, prefectureKey) {
                    if (castHasPrefectureIdString) {
                        let castHasPrefectureIds = castHasPrefectureIdString.split(',');
                        if (castHasPrefectureIds[prefectureKey - 1] == '1') {
                            return true;
                        } else {
                            return false;
                        }
                    }
                }

                /**
                 * 「全国」チェックボックス押下
                 */
                ctrl.prefectureAll = function() {
                    if (ctrl.wishWorkAll) {
                        // 全国押下（全てチェック）
                        prefectureGroupValue.forEach(function(prefecture) {
                            ctrl.tmp.wishWorkPrefectureIds[prefecture.key] = true;
                        });
                    } else {
                        // 全国押下（全て外す）
                        prefectureGroupValue.forEach(function(prefecture) {
                            ctrl.tmp.wishWorkPrefectureIds[prefecture.key] = false;
                        });
                    }
                }

                ctrl.selectWishPrefecture = function() {
                    if (ctrl.isAllPrefecture()) {
                        ctrl.wishWorkAll = true;
                    } else {
                        ctrl.wishWorkAll = false;
                    }
                    ctrl.changeFlag();
                }



                /**
                 * 格納されている誕生日を年月日に分けて一時領域に格納
                 */
                ctrl.initBirthday = function() {
                    // separate
                    if (typeof ctrl.cast.birthdate !== 'undefined' && ctrl.cast.birthdate != null) {
                        let separated = ctrl.cast.birthdate.split('-');
                        ctrl.tmp.birthYear = parseInt(separated[0]) == null ? "" : parseInt(separated[0]);
                        ctrl.tmp.birthMonth = parseInt(separated[1]) == null ? "" : parseInt(separated[1]);
                        ctrl.tmp.birthDay = parseInt(separated[2]) == null ? "" : parseInt(separated[2]);
                    }
                }

                /**
                 * 指定プロパティに値挿入
                 */
                ctrl.input = function(data) {
                    ctrl.gender = data;
                }

                /**
                 * お仕事希望ジャンルの表示
                 *
                 * @param castGenreIds
                 */
                ctrl.displayCastGenre = function(castGenreIds) {
                    let genreNames = [];
                    castGenre.forEach(function(genre) {
                        if (castGenreIds.indexOf(genre.id) > -1) {
                            genreNames.push(genre.name);
                        }
                    })
                    return genreNames.join(',');
                }

                //既婚・未婚の項目にクリックされたときの処理
                ctrl.inputHasMarriage = function (key) {
                    ctrl.hasMarriage = key;
                }

                //子どもの項目にクリックされたときの処理
                ctrl.inputHasChild = function (key) {
                    ctrl.hasChild = key;
                }

                ctrl.validateSkill = function () {
                    for (let i = 0; i < ctrl.skill.length; i++) {
                        if (!ctrl.skill[i]) {
                            ctrl.showDialog[i] = false;
                        } else {
                            if ((ctrl.skill[i].skillGenreId && ctrl.skill[i].title && ctrl.skill[i].referencePrice && ctrl.skill[i].period && ctrl.skill[i].detail) || (!ctrl.skill[i].skillGenreId && !ctrl.skill[i].title && !ctrl.skill[i].referencePrice && !ctrl.skill[i].period && !ctrl.skill[i].detail && !ctrl.skill[i].achivementUrl && !ctrl.skill[i].caution)) {
                                ctrl.showDialog[i] = false;
                            } else {
                                ctrl.showDialog[i] = true;
                            }
                        }
                    }
                }

                /**
                 * 保存
                 */
                ctrl.save = function() {

                    // 値準備
                    // console.log(resizeImage.resize(ctrl.cast["image4"][0],ctrl.cast["image4"][0].name,240));

                    if (ctrl.showSkill.length >= 1) {
                        ctrl.validateSkill();
                    }

                    for (const element of ctrl.showDialog) {
                        if (element === true) {
                            ctrl.showDialogFlag = true;
                            break;
                        } else {
                            ctrl.showDialogFlag = false;
                        }
                    }

                    if (ctrl.showDialogFlag) {
                        bootstrapModal.alert('スキル情報が正しくありません。');
                        return;

                    } else {
                        // 生年月日の値を格納
                        if (ctrl.tmp.birthYear != null && ctrl.tmp.birthMonth != null && ctrl.tmp.birthDay != null && ctrl.tmp.birthYear != "" && ctrl.tmp.birthMonth != "" && ctrl.tmp.birthDay != "") {
                            ctrl.cast.birthdate = ctrl.tmp.birthYear + "-" + ctrl.tmp.birthMonth + "-" + ctrl.tmp.birthDay;
                        } else {
                            // 相関チェック
                            if ((ctrl.tmp.birthYear != null && ctrl.tmp.birthYear != "") || (ctrl.tmp.birthMonth != null && ctrl.tmp.birthMonth != "") || (ctrl.tmp.birthDay != null && ctrl.tmp.birthDay != "")) {
                                bootstrapModal.alert('生年月日の入力情報が不正です', null, '閉じる').result.then(function () {
                                });
                                return;
                            } else {
                                ctrl.cast.birthdate = null;
                            }
                        }

                        // キャストジャンルの設定値を格納
                        let castGenreList = [];
                        for (let genreId in ctrl.tmp.castGenreIds) {
                            if (ctrl.tmp.castGenreIds[genreId]) {
                                castGenreList.push(parseInt(genreId));
                            }
                        }
                        ctrl.cast.castGenreList = castGenreList;

                        // 活動希望都道府県の値を格納
                        let wishWorkPrefectureList = [];
                        for (let key in ctrl.tmp.wishWorkPrefectureIds) {
                            if (ctrl.tmp.wishWorkPrefectureIds[key]) {
                                wishWorkPrefectureList.push('1');
                            } else {
                                wishWorkPrefectureList.push('0');
                            }
                        }
                        ctrl.cast.wishWorkPrefectureId = wishWorkPrefectureList.join(',');

                        // 活動実績のチェックボックスの値を格納
                        let activeExperiences = [];
                        for (let key in ctrl.tmp.experiences) {
                            if (ctrl.tmp.experiences[key]) {
                                activeExperiences.push(key);
                            }
                        }
                        ctrl.cast.experience = activeExperiences.join(',');

                        // 郵便番号結合
                        if (ctrl.cast.hasOwnProperty('zipFront') && ctrl.cast.zipFront !== null && ctrl.cast.zipFront !== '' && ctrl.cast.hasOwnProperty('zipRear') && ctrl.cast.zipRear !== null && ctrl.cast.zipRear !== '') {
                            ctrl.cast.zip = ctrl.cast.zipFront + '-' + ctrl.cast.zipRear;
                        }

                        // 郵便番号が未入力の場合(編集時)に-を非表示にする
                        if (ctrl.cast.hasOwnProperty('zipFront') && ctrl.cast.zipFront == '' && ctrl.cast.hasOwnProperty('zipRear') && ctrl.cast.zipRear == '') {
                            ctrl.cast.zip = '';
                        }

                        // 編集判断用に[id]プロパティが必須
                        ctrl.cast.id = ctrl.cast.userId;
                        // skill edit
                        ctrl.skill.forEach(function (skillData) {

                            // 新規追加
                            if (!skillData.encId) {
                                skillData.userId = ctrl.cast.userId;
                                skillData.profileCode = ctrl.cast.profileCode;
                                skillData.pin = 0;
                                skillData.encId = "";
                            }
                            if (skillData.skillGenreId) {
                                skillResource.update(skillData, function (data) {

                                }, function (err) {
                                    errorHandler.castUiHandle(err);
                                    console.log(err);
                                });
                            }

                            if (skillData.id && skillData.encId && !skillData.skillGenreId && !skillData.title && !skillData.referencePrice && !skillData.period && !skillData.detail && !skillData.achivementUrl && !skillData.caution) {
                                skillResource.delete({
                                    encId: skillData.encId
                                }, function (data) {

                                }, function (err) {
                                    errorHandler.castUiHandle(err);
                                    console.log(err);
                                });
                            }

                        });

                        if (ctrl.extendWebsites) {
                            extendWebsiteResource.update({modelId: ctrl.cast.userId}, ctrl.extendWebsites, function () {

                            }, function (err) {
                                errorHandler.castUiHandle(err);
                                console.log(err);
                            });
                        }
                        var promisedTasks = [];
                        ["bmsImageHash1", "image2", "image3", "image4"].forEach(function (imageName) {
                            if (ctrl.cast[imageName] && ctrl.cast[imageName] != "delete") {
                                if (ctrl.cast[imageName] != null && typeof ctrl.cast[imageName] == "object") {

                                    promisedTasks.push(resizeImage.resize(ctrl.cast[imageName][0], ctrl.cast[imageName][0].name, 240));
                                } else {
                                    promisedTasks.push(resizeImage.resize(new Blob([angular.toJson(ctrl.cast[imageName])], {type: "application/json"}), "", 0));
                                }
                            } else {
                                promisedTasks.push(resizeImage.resize(new Blob([angular.toJson(ctrl.cast[imageName])], {type: "application/json"}), "", 0));
                            }
                        });
                        // promisedTasks.push(resizeImage.resize(ctrl.cast["image4"][0],ctrl.cast["image4"][0].name,240));

                        // Request
                        Promise.all(promisedTasks).then(function (data) {
                            ctrl.cast.smallImages = data;
                            ctrl.cast.hasMarriage = ctrl.changeTextToBoolean(ctrl.hasMarriage);
                            ctrl.cast.hasChild = ctrl.changeTextToBoolean(ctrl.hasChild);
                            ctrl.cast.gender = ctrl.gender == 'null' ? null : ctrl.gender;
                            castResource.edit({cast: ctrl.cast, id: ctrl.cast.userId}, function (data) {
                                bootstrapModal.alert('プロフィールが更新されました').result.then(function () {

                                    if (callerScreen != null && callerScreen == "entryCastSelect") {
                                        $modalInstance.dismiss();
                                    } else {
                                        $window.location.reload();
                                    }
                                });
                            }, function (err) {
                                errorHandler.handle(err);
                            });

                        });

                    }
                }

                ctrl.changeTextToBoolean = function (str){
                    if(str == 'null'){
                        return null;
                    }
                    if(str == 'true'){
                        return true;
                    }
                    if(str == 'false'){
                        return false;
                    }
                    return str;
                }

                // Displays the retrieved address values 
                ctrl.getAddressFromzipcode = function () {
                    var addressList = Object.entries(yubin).find(e => e[0] == ctrl.cast.zipFront + ctrl.cast.zipRear);
                    var address1 = "";
                    var address2 = "";
                    if (addressList) {
                        // display data processing 
                        address1 += addressList[1][1] ? addressList[1][1] : "";

                        address1 += addressList[1][2] ? addressList[1][2] : "";
                        address2 += addressList[1][3] ? addressList[1][3] : "";

                        // zone location assignment 
                        ctrl.cast.currentPrefecturesId = parseInt(addressList[1][0]);
                    }
                    ctrl.cast.address1 = address1;
                    ctrl.cast.address2 = address2;

                }

                // Get file address and assign data
                ctrl.getYubinbango = function () {
                    if (ctrl.cast.zipFront) {
                        yubinbangoService.addScriptyYubinbango(ctrl.cast.zipFront);
                    }
                }

                if(ctrl.cast.zipFront){
                    ctrl.getYubinbango();
                }

                /**
                 * close modal.
                 */
                ctrl.dismiss = function() {
                    $modalInstance.dismiss();
                }

            }
        ]);
})();
