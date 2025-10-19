(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('ModelEditController',
		['$modalInstance', 'model', '$modal', 'userGenreResource', 'agencyResource', 'prefectureValue', 'approvalStatus', 'passLevel', '_', 'bootstrapModal', '$window', 'errorHandler', 'occupationValueForEnterprise', 'prefectureGroupValue', 'prefectureGroupValueForEnterprise', 'hasChildValueForEnterprise', 'hasMarriageValueForEnterprise', 'productionAffiliation', 'genderValueForEnterprise', 'castExperienceValue', 'isOpenProfile', 'castTypeValue', 'birthUtilService', 'birthplaceValueForEnterprise', 'castDisplayPriorityValue', 'resizeImage', 'countryValue',
		function($modalInstance, model, $modal, userGenreResource, agencyResource, prefectureValue, approvalStatus, passLevel, _, bootstrapModal, $window, errorHandler, occupationValueForEnterprise, prefectureGroupValue, prefectureGroupValueForEnterprise, hasChildValueForEnterprise, hasMarriageValueForEnterprise, productionAffiliation, genderValueForEnterprise, castExperienceValue, isOpenProfile, castTypeValue, birthUtilService, birthplaceValueForEnterprise, castDisplayPriorityValue, resizeImage, countryValue) {
			var ctrl = this;

            ctrl.occupationValue = occupationValueForEnterprise;
            ctrl.prefectureGroupValue = prefectureGroupValue;
            ctrl.prefectureGroupValueForEnterprise = prefectureGroupValueForEnterprise;
            ctrl.birthplaceValue = birthplaceValueForEnterprise;
            ctrl.hasChildValue = hasChildValueForEnterprise;
            ctrl.hasMarriageValue = hasMarriageValueForEnterprise;
            ctrl.castTypeValue = castTypeValue;
            ctrl.castDisplayPriorityValue = castDisplayPriorityValue;

            ctrl.radioItem = genderValueForEnterprise;
            ctrl.radioItem2 = castExperienceValue;
            ctrl.radioItem3 = productionAffiliation;
            ctrl.radioItem4 = isOpenProfile;

			// 受け渡し
			ctrl.model = model;
            ctrl.cast = model;
            ctrl.countryValue = countryValue;
            ctrl.showOptions = false;
            ctrl.filteredAffiliations= [];
            ctrl.selectedValue = null;

            ctrl.filterFunction = function () {
                ctrl.showOptions = true;
                const searchValue = ctrl.searchValue === ctrl.selectedValue?.name ? "" : ctrl.searchValue;
                ctrl.filteredAffiliations = (ctrl.affiliations || []).filter(({ name }) =>
                    name?.toLowerCase().indexOf(searchValue.toLowerCase()) !== -1);
            };

            ctrl.clickItem = function (value) {
                ctrl.selectedValue = value;
                ctrl.searchValue = value.name;
                ctrl.agencyCode = value.agencyCode;

                setTimeout(function () {
                    document.getElementById("listName")?.classList.remove("show");
                    ctrl.showOptions = false;
                }, 100);
            };

            ctrl.focusSearch = function () {
                ctrl.filteredAffiliations = ctrl.affiliations;
                ctrl.showOptions = true;
            };

            ctrl.blurSearch = function () {
                if (!ctrl.selectedValue) {
                    ctrl.searchValue = '';
                } else {
                    ctrl.searchValue = ctrl.selectedValue.name;
                }
                setTimeout(function () {
                    ctrl.showOptions = false;
                }, 0);
            };

            if(ctrl.model.agencyCode != null && ctrl.model.agencyCode != '') {
                ctrl.agencyCode = ctrl.model.agencyCode;
            } else {
                ctrl.agencyCode = ctrl.model.organizerAgencyCode;
            }

            ctrl.init = function () {
                ctrl.getAgencyList();
                if(ctrl.cast){
                    if(ctrl.cast.height == 0)ctrl.cast.height = "";
                    if(ctrl.cast.weight == 0)ctrl.cast.weight = "";
                    if(ctrl.cast.bust == 0)ctrl.cast.bust = "";
                    if(ctrl.cast.waist == 0)ctrl.cast.waist = "";
                    if(ctrl.cast.hip == 0)ctrl.cast.hip = "";
                    if (ctrl.cast.instagramFollowerCount == 0) ctrl.cast.instagramFollowerCount = "";
                    if (ctrl.cast.tiktokFollowerCount == 0) ctrl.cast.tiktokFollowerCount = "";
                    if (ctrl.cast.youtubeChannelRegisteredCount == 0) ctrl.cast.youtubeChannelRegisteredCount = "";
                    if (ctrl.cast.twitterFollowerCount == 0) ctrl.cast.twitterFollowerCount = "";
                    //clear cache in cloudfront when change image
                    if (ctrl.cast.bmsImageHash1 != null){
                        ctrl.cast.bmsImageHash1= ctrl.cast.bmsImageHash1 + "?v=" + Math.floor((Math.random() * 100) + 1);
                    }
                    if (ctrl.cast.image2 != null){
                        ctrl.cast.image2 = ctrl.cast.image2 + "?v=" + Math.floor((Math.random() * 100) + 1);
                    }
                    if (ctrl.cast.image3 != null){
                        ctrl.cast.image3 = ctrl.cast.image3 + "?v=" + Math.floor((Math.random() * 100) + 1);
                    }
                    if (ctrl.cast.image4 != null){
                        ctrl.cast.image4 = ctrl.cast.image4 + "?v=" + Math.floor((Math.random() * 100) + 1);
                    }
                }
            }

            ctrl.genreTagIds = _.map(ctrl.model.genretags, function(tag){ return parseInt(tag.id)});

            ctrl.isMatchCastGenreId = function(genreItem, castGenreIdList) {
            	for (var i = 0; i < castGenreIdList.length; i++) {
            		if (castGenreIdList[i] == genreItem.id) {
            			return true;
            		}
            	}
            }

            //設定可能なエージェント一覧取得
            ctrl.getAgencyList = function () {
                agencyResource.getAffiliationList({}, function (data) {
                    ctrl.affiliations = data.affiliations;
                    ctrl.affiliations.unshift({ name: '未選択', agencyCode: null });

                    if (ctrl.model) {
                        ctrl.agencyCode = ctrl.model.agencyCode || ctrl.model.organizerAgencyCode;
                        const agency = ctrl.affiliations.find(affiliation => affiliation.agencyCode === ctrl.agencyCode);
                        if (agency) {
                            ctrl.selectedValue = agency;
                            ctrl.searchValue = agency.name;
                        } else {
                            ctrl.searchValue = '';
                        }
                    }
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

                ctrl.isMatchGenreTagId = function(tag){
                return _.contains(ctrl.genreTagIds, tag.id);
            }

            //ラジオボタン用チェックを入れるべきか判定
            ctrl.isMatch = function(checkValue, key){
                return angular.equals(checkValue, key)
            }

            //生年月日 入力値リセット
            ctrl.birthReset = function() {
                ctrl.birthYear = "";
                ctrl.birthMonth = "";
                ctrl.birthDay = "";
            }

            // 未成年チェック
            ctrl.isMajority = function() {
                    if(!ctrl.cast.birthdate) return true;
                    if (!Number.isNaN(ctrl.cast.birthdate)) {
                        var birthday = new Date(ctrl.cast.birthdate);
                        var birthYear = birthday.getFullYear();
                        var birthMonth = birthday.getMonth() + 1;
                        var birthDay = birthday.getDate();
                        ctrl.cast.birthdate = birthYear + "-" + (birthMonth < 10 ? ("0" + birthMonth) : birthMonth)  + "-" + (birthDay < 10 ? ("0" + birthDay) : birthDay), "yyyy-mm-dd";
                    }
            		var _birth = ctrl.cast.birthdate.split('-');
            		var age = birthUtilService.getAge(parseInt(_birth[0]), parseInt(_birth[1]), parseInt(_birth[2]));

            		return (age >= 20) ? true : false;
            }

            ctrl.isMatchExperience = function(checkValue, key){
                var ary = checkValue.split(',');
                return _.contains(ary,key);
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

            //生成時に
            ctrl.birthCheck = function(date,datetype){
                var birth = new Date(date);
                if(datetype == 'year'){
                    ctrl.birthYear = date == null ? "" : birth.getFullYear();
                }else if(datetype == 'month'){
                    ctrl.birthMonth = date == null ? "" : birth.getMonth()+1;
                }else if(datetype == 'day'){
                    ctrl.birthDay = date == null ? "" : birth.getDate();
                }
            }

            // 郵便番号変更
            if (ctrl.cast.zip) {
            		ctrl.cast.zipFront = ctrl.cast.zip.substr(0, 3);
            		ctrl.cast.zipRear = ctrl.cast.zip.substr(4, 8);
            }

            //生年月日用のプルダウンの値
            var time = new Date();
            var year = time.getFullYear();
            ctrl.year = [];
            ctrl.month = [];
            ctrl.day = [];
            ctrl.NowYear = year;

            ctrl.year.push("");
            ctrl.month.push("");
            ctrl.day.push("");

            for(var y = year; y >= 1900; y--){
                ctrl.year.push(y);
            }
            for(var m = 1; m <= 12; m++){
                ctrl.month.push(m);
            }
            for(var d = 1; d <= 31; d++){
                ctrl.day.push(d);
            }

            //性別の項目にクリックされたときの処理
            ctrl.inputGender = function (value) {
                ctrl.cast.gender = value;
            }

            //子どもの項目にクリックされたときの処理
            ctrl.inputHasChild = function (key) {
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

            //プロフィール公開の項目でクリックされた時の処理
            ctrl.inputOpenProfile = function (value) {
                ctrl.cast.isOpenProfile = value;
            }

            // 保存
            ctrl.save = function() {
                let errors = {};
                let valid = ctrl.validateExtendWebsite(ctrl.cast.extendWebsite, errors);
                if (!valid) {
                    let alertMessage = "";
                    if (errors.urlError) alertMessage += "【追加ウェブサイト】のURLを入力してください。<br/>";
                    if (errors.urlHttpError) alertMessage += "【追加ウェブサイト】のURLはhttpもしくはhttpsから始まるURLを入力してください。<br/>";
                    if (errors.followerCountError) alertMessage += "【追加ウェブサイト】のフォロワー数を入力してください。<br/>";
                    if (errors.followerCountFormat) alertMessage += "【追加ウェブサイト】のフォロワー数は有効な形式ではありません。<br/>";
                    if (errors.nameError) alertMessage += "【追加ウェブサイト】のタイトルを入力してください。<br/>";
                    bootstrapModal.alert(alertMessage, "入力内容をご確認ください");
                    return false;
                }

            	//キャストジャンルの設定値を格納
            	var castGenreList = [];
            	for(var key in ctrl.castGenreIds){
                    if(ctrl.castGenreIds[key])castGenreList.push(parseInt(key));
                }
                //活動実績のチェックボックスの値を格納
                var activeExperiences = [];
                for(var key in ctrl.experiences){
                    if(ctrl.experiences[key])activeExperiences.push(key);
                }
                ctrl.cast.experience = activeExperiences.join(',');

                //活動希望都道府県の値を格納
                var wishWorkPrefectureList = [];
                for (var key in ctrl.wishWorkPrefectureIds) {
                	if (ctrl.wishWorkPrefectureIds[key]) {
                		wishWorkPrefectureList.push('1');
                	} else {
                		wishWorkPrefectureList.push('0');
                	}
                }
                ctrl.cast.wishWorkPrefectureId = wishWorkPrefectureList.join(',');

                // 郵便番号結合
                if (ctrl.cast.zipFront && ctrl.cast.zipRear) {
                	ctrl.cast.zip = ctrl.cast.zipFront + '-' + ctrl.cast.zipRear;
                } else {
                	ctrl.cast.zip = null;
                }

                ctrl.birthMonth = ctrl.birthMonth < 10 ? ('0' + ctrl.birthMonth) : ctrl.birthMonth;
                ctrl.birthDay = ctrl.birthDay < 10 ? ('0' + ctrl.birthDay) : ctrl.birthDay;

                //生年月日の値を格納
                if(ctrl.birthYear != null && ctrl.birthMonth != null && ctrl.birthDay != null && ctrl.birthYear != "" && ctrl.birthMonth != "" && ctrl.birthDay != ""){
                    ctrl.cast.birthdate = ctrl.birthYear + "-" + ctrl.birthMonth + "-" + ctrl.birthDay,"yyyy-mm-dd";
                }else{
                    ctrl.cast.birthdate = null;
                }

                ctrl.organizerId = null;
                if (ctrl.agencyCode != null && ctrl.agencyCode != '') {
                    ctrl.affiliations.forEach(affiliation => {
                        if (affiliation.typeId == 3 && affiliation.agencyCode == ctrl.agencyCode) {
                            ctrl.organizerId = affiliation.organizerId;
                        }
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
                    userGenreResource.edit({
                        userId: ctrl.model.userId,
                        tagId: _.filter(_.map(ctrl.userTags.tags, function (tag, index) {
                            return tag ? parseInt(index) : null
                        }), function (tagId) {
                            return tagId != null
                        }),
                        agencyCode: ctrl.agencyCode,
                        organizerId: ctrl.organizerId,
                        model: ctrl.cast,
                        email: ctrl.cast.email,
                        name: ctrl.cast.name,
                        typeId: ctrl.cast.typeId,
                        castGenreList: castGenreList,
                        twitterName: ctrl.cast.twitterName,
                        youtubeChannelUrl: ctrl.cast.youtubeChannelUrl,
                        youtubeChannelRegisteredCount: ctrl.cast.youtubeChannelRegisteredCount,
                        tiktokUserId: ctrl.cast.tiktokUserId,
                        tiktokFollowerCount: ctrl.cast.tiktokFollowerCount,
                        extendWebsite: ctrl.cast.extendWebsite
                    }, function (data) {
                        bootstrapModal.alert('変更が保存されました').result.then(function () {
                            $modalInstance.close();//自身をクローズ
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                });
            }

			// キャンセル
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}

            // If one in three inputs of extend website is not null, then the others are required
            // Function also check regex for input url and follower count
            ctrl.validateExtendWebsite = function(listExtendWebsite, errors) {
                let isValid = true;
                let followerRegex = new RegExp("^[0-9]+$");
                listExtendWebsite.forEach(function (extendWebsite) {
                    extendWebsite.followerCount = extendWebsite.followerCount == "" ? null : extendWebsite.followerCount;
                    if (extendWebsite.websiteTitle && extendWebsite.websiteTitle.replace(/\s+/g, '') !== "") {
                        if (extendWebsite.url == null || extendWebsite.url.replace(/\s+/g, '') === "") {
                            errors.urlError = true;
                            isValid = false;
                        } else if (extendWebsite.url.indexOf("http://") != 0 && extendWebsite.url.indexOf("https://") != 0) {
                            errors.urlHttpError = true;
                            isValid = false;
                        }
                        if (extendWebsite.followerCount == null) {
                            errors.followerCountError = true;
                            isValid = false;
                        }
                        if (extendWebsite.followerCount != null && !followerRegex.test(extendWebsite.followerCount)) {
                            errors.followerCountFormat = true;
                            isValid = false;
                        }
                    }
                    if (extendWebsite.url != null && extendWebsite.url.replace(/\s+/g, '') !== "") {
                        if (extendWebsite.url.indexOf("http://") != 0 && extendWebsite.url.indexOf("https://") != 0) {
                            errors.urlHttpError = true;
                            isValid = false;
                        }
                        if (extendWebsite.websiteTitle == null || extendWebsite.websiteTitle.replace(/\s+/g, '') === "") {
                            errors.nameError = true;
                            isValid = false;
                        }
                        if (extendWebsite.followerCount == null) {
                            errors.followerCountError = true;
                            isValid = false;
                        }
                        if (extendWebsite.followerCount != null && !followerRegex.test(extendWebsite.followerCount)) {
                            errors.followerCountFormat = true;
                            isValid = false;
                        }
                    }
                    if (extendWebsite.followerCount != null) {
                        if (!followerRegex.test(extendWebsite.followerCount)) {
                            errors.followerCountFormat = true;
                        }
                        if (extendWebsite.url == null || extendWebsite.url.replace(/\s+/g, '') === "") {
                            errors.urlError = true;
                            isValid = false;
                        } else if (extendWebsite.url.indexOf("http://") != 0 && extendWebsite.url.indexOf("https://") != 0) {
                            errors.urlHttpError = true;
                            isValid = false;
                        }
                        if (extendWebsite.websiteTitle == null || extendWebsite.websiteTitle.replace(/\s+/g, '') === "") {
                            errors.nameError = true;
                            isValid = false;
                        }
                    }
                })

                return isValid;
            };

            ctrl.isMatch = function(checkValue, key){
                return angular.equals(checkValue, key);
            };

            ctrl.selectTestFlg = function (value) {
                ctrl.cast.testFlg = value;
            };

		}
	]);
})();