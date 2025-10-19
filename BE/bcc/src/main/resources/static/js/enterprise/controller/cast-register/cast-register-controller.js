(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CastRegisterController',
        ['$scope', 'castResource', 'occupationValueForEnterprise', 'prefectureGroupValue', 'prefectureGroupValueForEnterprise', 'hasChildValue', 'hasMarriageValue','errorHandler', '$timeout', 'bootstrapModal', '$q', '$window', 'castTypeValue', 'birthplaceValueForEnterprise', 'skillResource', 'resizeImage', 'countryValue', 'yubinbangoService',
        function($scope, castResource, occupationValueForEnterprise, prefectureGroupValue, prefectureGroupValueForEnterprise, hasChildValue, hasMarriageValue, errorHandler, $timeout, bootstrapModal, $q, $window, castTypeValue, birthplaceValueForEnterprise, skillResource, resizeImage, countryValue, yubinbangoService) {

            let ctrl = this;

            // cast
            ctrl.cast = {
                gender : null,
                hasChild : null,
                hasMarriage : null,
                productionAffiliation : true,
                zipFront: null,
                zipRear: null,
                currentPrefecturesId: 0,
                prefectureId: 0,
                occupation: "",
                instagramFollowerCount: null,
                tiktokFollowerCount: null,
                youtubeChannelRegisteredCount: null,
                twitterFollowerCount: null
            }

            ctrl.countryValue = countryValue;
            ctrl.wishWorkAll = false;

            // skill
            ctrl.skill = [];

            ctrl.isSkillMax = false;
            let skillNo = 0;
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

            ctrl.cast.extendWebsites = [];

            ctrl.addSkill = function() {
                ctrl.showSkill[skillNo] = true;
                if (skillNo == (ctrl.showSkill.length - 1)) {
                    ctrl.isSkillMax = true;
                }
                skillNo++;
            }

            ctrl.addExtendWebsite = function() {
                let extendWebsiteDump = {
                    id: 0,
                    modelId: null,
                    websiteTitle: null,
                    url: null,
                    followerCount: null
                }
                if (ctrl.cast.extendWebsites.length < 5) {
                    ctrl.cast.extendWebsites.push(extendWebsiteDump);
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

            ctrl.occupationValue = occupationValueForEnterprise;
            ctrl.prefectureGroupValue = prefectureGroupValue;
            ctrl.prefectureGroupValueForEnterprise = prefectureGroupValueForEnterprise;
            ctrl.birthplaceValueForEnterprise = birthplaceValueForEnterprise;
            ctrl.hasChildValue = hasChildValue;
            ctrl.hasMarriageValue = hasMarriageValue;
            ctrl.castTypeValue = castTypeValue;
            ctrl.change = false;
            ctrl.watch = false;

            // 活動希望エリア
            ctrl.wishWorkPrefectureIds = {};
            prefectureGroupValue.forEach(prefecture => {
                ctrl.wishWorkPrefectureIds[prefecture.key] = false;
            })

            //生年月日 入力値リセット
            ctrl.birthReset = function() {
                ctrl.birthYear = "";
                ctrl.birthMonth = "";
                ctrl.birthDay = "";
            }

            //キャストジャンル
            ctrl.isMatchCastGenreId = function(genreItem, castGenreIdList) {
                if (castGenreIdList!=null) {
                    for (var i = 0; i < castGenreIdList.length; i++) {
                        if (castGenreIdList[i] == genreItem.id) {
                            return true;
                        }
                    }
                }
            }

            //仕事希望ジャンル
            ctrl.wishWorkGenre = function(item) {
                var result = false;
                for (var key in item) {
                    if(item[key] == true) {
                        result = true;
                    }
                }
                return result;
            }

            //活動経験
            ctrl.pastExperience = function(item) {
                var result = false;
                for (var key in item) {
                    if(item[key] == true) {
                        result = true;
                    }
                }
                return result;
            }

            /**
             * 活動希望都道府県に一個でもtrueがあればtrueを返す
             * @param item
             * @returns {boolean}
             */
            ctrl.wishWorkPrefecture = function(item) {
                let result = false;
                for (let key in item) {
                    if (item[key] == true) {
                        result = true;
                    }
                }
                return result;
            }

            /**
             * 「全国」チェックボックス押下
             */
            ctrl.prefectureAll = function() {
                if (ctrl.wishWorkAll) {
                    // 全国押下（全てチェック）
                    prefectureGroupValue.forEach(function(prefecture) {
                        ctrl.wishWorkPrefectureIds[prefecture.key] = true;
                    });
                } else {
                    // 全国押下（全て外す）
                    prefectureGroupValue.forEach(function(prefecture) {
                        ctrl.wishWorkPrefectureIds[prefecture.key] = false;
                    });
                }
            }

            /**
             * 活動希望エリアの各都道府県を押下
             */
            ctrl.selectWishPrefecture = function() {
                if (ctrl.isAllPrefecture()) {
                    ctrl.wishWorkAll = true;
                } else {
                    ctrl.wishWorkAll = false;
                }
                ctrl.changeFlag();
            }

            /**
             * 全ての活動希望エリアにチェックがついてるか
             * @returns {boolean}
             */
            ctrl.isAllPrefecture = function() {
                let allSelected = Object.keys(ctrl.wishWorkPrefectureIds).find(key => !ctrl.wishWorkPrefectureIds[key])
                return typeof allSelected === 'undefined' ? true : false;
            }

            //登録ボタン制御
            ctrl.isDisableJudge = function (genreItem, experienceItem, wishPrefItem) {
                var r1 = ctrl.wishWorkGenre(genreItem);
                var r2 = ctrl.pastExperience(experienceItem);
                var r3 = ctrl.wishWorkPrefecture(wishPrefItem);
                var r4 = ctrl.cast.bmsImageHash1;
                var r5 = ctrl.cast.image2;

                if (r1 && r2 && r3 && (r4!=null && r4.length>0) && (r5!=null && r5.length>0)) {
                    return true;
                } else {
                    return false;
                }
            }

            //性別の項目にクリックされたときの処理
            ctrl.inputGender = function (value) {
                ctrl.cast.gender = value;
            }

            //子どもの項目にクリックされたときの処理
            ctrl.inputHasChild = function(key) {
                ctrl.cast.hasChild = key;
            }

            //既婚・未婚の項目にクリックされたときの処理
            ctrl.inputHasMarriage = function (key) {
                ctrl.cast.hasMarriage = key;
            }

            //プロダクション所属の項目でクリックされた時の処理
            ctrl.inputProductionAffiliation = function (value) {
                ctrl.cast.productionAffiliation = value;
            }

            //性別の項目にクリックされたときの処理
            ctrl.inputCheckBoxBoolean = function (column, value) {
                column = value;
            }

            //ラジオボタン用チェックを入れるべきか判定
            ctrl.isMatch = function(checkValue, key){
                if(key == 'null')key = null;
                return angular.equals(checkValue, key)
            }

            ctrl.isMatchExperience = function(checkValue, key){
                if(checkValue){
                    var ary = checkValue.split(',');
                    return _.contains(ary,key);
                }
            }

            ctrl.isMatchWishWorkPrefectureIds = function(checkValue, key){
                if(checkValue){
                    var ary = checkValue.split(',');
                    if (ary[key - 1] == '1') {
                    	return true;
                    } else {
                    	return false;
                    }
                }
            }

            ctrl.changeFlag = function() {
                ctrl.watch = !ctrl.watch;
            }

            //郵便番号を分割して表示
            ctrl.separateZip = function(zip) {
                let zipArray = zip.split('-');
                ctrl.cast.zipFront = zipArray[0];
                ctrl.cast.zipRear = zipArray[1];
            }

            //生成時に
            ctrl.birthCheck = function(date,datetype){
            	if(date != null){
	                var birth = new Date(date);
	                if(datetype == 'year'){
	                    ctrl.birthYear = birth.getFullYear();
	                }else if(datetype == 'month'){
	                    ctrl.birthMonth = birth.getMonth()+1;
	                }else if(datetype == 'day'){
	                    ctrl.birthDay = birth.getDate();
	                }
            	}
            }

            // 郵便番号変更
            if (ctrl.cast.zip) {
                ctrl.cast.zipFront = ctrl.cast.zip.substr(0, 3);
                ctrl.cast.zipRear = ctrl.cast.zip.substr(4, 8);
            }

            // 生年月日用のプルダウンの値
            let time = new Date();
            let year = time.getFullYear();
            ctrl.year = [];
            ctrl.month = [];
            ctrl.day = [];
            ctrl.NowYear = year;
            ctrl.birthReset();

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

            // 変更監視
            $scope.$watchGroup(["ctrl.cast.bmsImageHash1", "ctrl.cast.image2", "ctrl.cast.image3", "ctrl.cast.image4", "ctrl.birthYear", "ctrl.birthMonth", "ctrl.birthDay", "ctrl.cast.gender", "ctrl.cast.occupation", "ctrl.watch", "ctrl.cast.typeId"], function(){
                if (ctrl.cast.bmsImageHash1 && ctrl.cast.image2 && ctrl.cast.image3 && ctrl.cast.image4 && ctrl.birthYear && ctrl.birthDay && ctrl.birthMonth && ctrl.cast.gender && ctrl.cast.occupation, ctrl.cast.typeId) {
                    let count = 0;
                    for (let key in ctrl.experiences) {
                        if (ctrl.experiences[key]) {
                            count++;
                        }
                    }
                    ctrl.change = count > 0 ? true : false;
                } else {
                    ctrl.change = false;
                }
            });

            /**
             * キャストの保存
             *
             * @param validate
             * @param cast
             */
            ctrl.save = function(validate, cast, skill) {

                let hasBustShot = false;
                let bustShot = document.getElementById("bustShot");
                if (bustShot != null && bustShot.getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
                    hasBustShot = true;
                }



                // 必須チェック
                if (validate || !hasBustShot) {
                    /*
                    bootstrapModal.alert('入力内容を確認してください');
                    return false;
                     */
                }

                if (cast.email == "")cast.email = null;
                if (cast.password == "")cast.password = null;

                // キャストジャンルの設定値を格納
            	let castGenreList = [];
            	for (let key in ctrl.castGenreIds){
                    if(ctrl.castGenreIds[key])castGenreList.push(parseInt(key));
                }
            	cast.castGenreList = castGenreList;

                // 活動実績のチェックボックスの値を格納
                let activeExperiences = [];
                for (let key in ctrl.experiences) {
                    if(ctrl.experiences[key])activeExperiences.push(key);
                }
                cast.experience = activeExperiences.join(',');

                // 活動希望都道府県の値を格納
                let wishWorkPrefectureList = [];
                for (let key in ctrl.wishWorkPrefectureIds) {
                	if (ctrl.wishWorkPrefectureIds[key]) {
                		wishWorkPrefectureList.push('1');
                	} else {
                		wishWorkPrefectureList.push('0');
                	}
                }
                cast.wishWorkPrefectureId = wishWorkPrefectureList.join(',');

                // 郵便番号結合
                if (ctrl.cast.hasOwnProperty('zipFront') && ctrl.cast.zipFront !== null && ctrl.cast.zipFront !== '' && ctrl.cast.hasOwnProperty('zipRear') && ctrl.cast.zipRear !== null && ctrl.cast.zipRear !== '') {
                    ctrl.cast.zip = ctrl.cast.zipFront + '-' + ctrl.cast.zipRear;
                }

                // 郵便番号が未入力の場合(編集時)に-を非表示にする
                if (ctrl.cast.hasOwnProperty('zipFront') && ctrl.cast.zipFront == '' && ctrl.cast.hasOwnProperty('zipRear') && ctrl.cast.zipRear == '') {
            		ctrl.cast.zip = '';
                }

                // 生年月日の値を格納
                if (ctrl.birthYear != null && ctrl.birthMonth != null && ctrl.birthDay != null && ctrl.birthYear != "" && ctrl.birthMonth != "" && ctrl.birthDay != "") {
	                if (!Number.isNaN(ctrl.birthYear) && !Number.isNaN(ctrl.birthMonth) && !Number.isNaN(ctrl.birthDay)) {
	                    cast.birthdate = ctrl.birthYear + "-" + (ctrl.birthMonth < 10 ? ('0' + ctrl.birthMonth) : ctrl.birthMonth) + "-" + (ctrl.birthDay < 10 ? ('0' + ctrl.birthDay) : ctrl.birthDay),"yyyy-mm-dd";
	                }
                } else {
                	// 相関チェック
                	if ((ctrl.birthYear != null && ctrl.birthYear != "") || (ctrl.birthMonth != null && ctrl.birthMonth != "") || (ctrl.birthDay != null && ctrl.birthDay != "")) {
                		bootstrapModal.alert('生年月日の入力情報が不正です', null, '閉じる').result.then(function () {
	                    });
                		return;
                	}
                }

                //文字列になっている値をparseInt
                cast.bust = parseInt(cast.bust);
                cast.hip = parseInt(cast.hip);
                cast.waist = parseInt(cast.waist);
                cast.weight = parseInt(cast.weight);

                //任意画像
                if (document.getElementById("addImage1") != null) {
                    if (document.getElementById("addImage1").getElementsByClassName("dropzoneImageThumb")[0] == undefined) {
                        ctrl.cast.image3 = "delete";
                    }
                } else {
                    ctrl.cast.image3 = "delete";
                }

                if (document.getElementById("addImage2") != null) {
                    if (document.getElementById("addImage2").getElementsByClassName("dropzoneImageThumb")[0] == undefined) {
                        ctrl.cast.image4 = "delete";
                    }
                } else {
                    ctrl.cast.image4 = "delete";
                }

                //「編集」用
                if (cast.userId) {
                    cast.id = cast.userId;
                }

                var promisedTasks = [];
                ["bmsImageHash1", "image2", "image3", "image4"].forEach(function (imageName) {
                    if (imageName === "image2" && (!cast[imageName] || cast[imageName] == "delete" || !(cast[imageName] instanceof Array) || cast[imageName][0] == undefined)) {
                    return;
                    }
                    if (cast[imageName] && cast[imageName] != "delete") {
                        if (cast[imageName] != null && typeof cast[imageName] == "object") {

                            promisedTasks.push(resizeImage.resize(cast[imageName][0], cast[imageName][0].name, 240));
                        } else {
                            promisedTasks.push(resizeImage.resize(new Blob([angular.toJson(cast[imageName][0])], {type: "application/json"}), "", 0));
                        }
                    } else {
                        promisedTasks.push(resizeImage.resize(new Blob([angular.toJson(cast[imageName][0])], {type: "application/json"}), "", 0));
                    }
                });
                // Request
                Promise.all(promisedTasks).then(function (data) {
                    cast.smallImages = data;
                    castResource.edit({cast: cast, id: cast.userId}, function (registeredCast) {
                        let userId = registeredCast.userId;
                        let profileCode = registeredCast.profileCode;

                        if (typeof skill !== "undefined" && skill != null) {
                            Object.keys(skill).forEach(function (key) {
                                let skillData = skill[key];

                                skillData.userId = userId;
                                skillData.profileCode = profileCode;
                                skillData.pin = 0;
                                skillData.encId = "";
                                skillResource.update(skillData, function (data) {

                                }, function (err) {
                                    errorHandler.castUiHandle(err);
                                    console.log(err);
                                });

                            });
                        }

                        bootstrapModal.alert('プロフィールが更新されました').result.then(function () {
                            $window.location.pathname = '/enterprise/cast-list';
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                });

                //$window.location.pathname = '/enterprise/cast-list';
            }

            ctrl.validateExtendWebsite = function() {
                let validated =true;
                let followerRegex = new RegExp("^[0-9]+$");
                ctrl.cast.extendWebsites.forEach(function (extendWebsite) {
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

            //helpモーダルを生成
            ctrl.openHintModal = function(){
                var modalHeader = "<span>どんな事を記入すればいいの？</span>";
                var modalBody = "<span>クライアントに自信を持ってアピールできるスキル・資格・特技など、<br/>あなたがどんな人物なのか【特徴】を記入してください。</span><br/>"
                               + "<p>&nbsp;</p>"
                               + "<span>※「よろしくお願いします」などのあいさつのみはNGです。</span>"
                               + "<p>&nbsp;</p>"
                               + "<span>（例）東京出身25歳♡女優として多数の映画に出演</span><br/>"
                               + "<span>（例）学生です。コスプレモデルとして活動中</span><br/>"
                               + "<span>（例）YouTubeやMixChannelなどで動画を配信中</span>";
                bootstrapModal.hint(modalBody,modalHeader,0,5).result.then(function () {
                });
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
    }])
    .config(["datepickerConfig", "datepickerPopupConfig", function(datepickerConfig, datepickerPopupConfig) {
        // カレンダーUIの設定
      angular.extend(datepickerConfig, {
        showWeeks: false,
        formatDay: 'd'
      });

      angular.extend(datepickerPopupConfig, {
        currentText: '今日',
        clearText: 'クリア',
        closeText: '閉じる'
      });
    }]);
})();
