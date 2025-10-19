(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('CastlListController', ['errorHandler', 'modelSearchResource', 'prefectureValue', 'evaluationValue', 'AppointmentNumberValue', '$window', '$rootScope', 'googleConversionConfig','modelLikeResource', 'bootstrapModal', '$timeout', 'breakpointValue', 'castGenreValue', 'searchCastGenreValue', '$location', '$anchorScroll', 'urlSmallService', 'countryValue', 'birthplaceValue', 'genderValue', 'searchCastGenreForSelectLabelValue',
		function(errorHandler, modelSearchResource, prefectureValue, evaluationValue, AppointmentNumberValue, $window, $rootScope, googleConversionConfig, modelLikeResource, bootstrapModal, $timeout, breakpointValue, castGenreValue, searchCastGenreValue, $location, $anchorScroll, urlSmallService, countryValue, birthplaceValue, genderValue, searchCastGenreForSelectLabelValue) {
			var ctrl = this;

			const instagramUseSearchText = 'Instagramフォロワー数';
			const twitterUseSearchText = 'Twitterフォロワー数';
			const tiktokUseSearchText = 'Tiktokフォロワー数';
			const youtubeUseSearchText = 'Youtubeチャンネル登録者数';

			ctrl.jpString = 'JP';
			ctrl.countryValue = countryValue;
			ctrl.tagsId = [];

            /**
             * 検索のジャンル
             */
            ctrl.searchCastGenreValue = searchCastGenreValue;
			ctrl.searchCastGenreLabelValue = searchCastGenreForSelectLabelValue;
			ctrl.birthplaceValue = birthplaceValue;
			ctrl.prefectureValue = prefectureValue;
			ctrl.genderValue = genderValue;

			// 起用実績データ取得・格納
			ctrl.AppointmentNumberValue = AppointmentNumberValue;
			// 評価データ取得・格納
			ctrl.evaluationValue = evaluationValue;
            //タグ用の配列
            ctrl.tagList = [];
            //性別絞り混み用の配列
            ctrl.genderList = [];
			//選択中モデル用の配列
			ctrl.checkBoxModelId = [];
			ctrl.checkBoxModelImage = {};
            ctrl.checkedProfileCode = [];

			//モデル_在住都道府県用の配列
			ctrl.prefectureList = [];
			//モデル_職業用の配列
			ctrl.occupationList = [];
			//モデル_活動経験用の配列
			ctrl.performanceList = [];
			//モデル_出身都道府県用の配列
			ctrl.bornPrefectureList = [];

			//タグ用の配列
			ctrl.tagList = [];

			ctrl.useSearchValue = [];
			ctrl.currentPrefectureSearchValue = [];
			ctrl.bornPrefectureSearchValue = [];
			ctrl.genreSearchValue = [];
			ctrl.inProduction = false;
			ctrl.inFreelance = false;

			var buttonSearchSp = document.getElementById("button_search_sp");
			var modalSearchSp = document.getElementById('modal_search_sp');
			var buttonSearchGenreSp = document.getElementById("button_search_genre_sp");
			var modalSearchGenreSp = document.getElementById('modal_search_genre_sp');

			//都道府県タグ名に不要な（）がある場合の対策用の変数
			var prefName;
			var deleteWordIndex;

			ctrl.hintForId = {
					num : /^[0-9０-９]*$/,
					place : "部分一致"
			};

			ctrl.values = [];

			ctrl.search = {
				column : null,
				value : null
			};

			ctrl.sort = {
				column : 'priority',
				value : null
			};

			ctrl.searchParam = {
				minHeight: null,
				maxHeight: null,
				minAge: null,
				maxAge: null,
				gender: null,
				regionIds: [0],
				minInstagramFollower: null,
				maxInstagramFollower: null,
				minTwitterFollower: null,
				maxTwitterFollower: null,
				minTiktokFollower: null,
				maxTiktokFollower: null,
				minYoutubeFollower: null,
				maxYoutubeFollower: null
			};

			ctrl.order = "desc";

			// 職業
			const CONST_OCCUPATION_ARRAY = {
				"学生" : "gakusei",
				"会社員" : "kaishain",
				"主婦・家事手伝い" : "shufu",
				"パート・アルバイト" : "part",
				"自営業" : "jieigyo",
				"その他" : "other"
			}

			// 活動経験
			const CONST_PERFORMANCE_ARRAY = {
				"地上波番組" : "terrestrial",
				"雑誌・カタログ" : "magazine",
				"CM" : "cm",
				"ファッションショー" : "fashionshow",
				"ドラマ・舞台" : "drama",
				"ラジオ・MC" : "mc",
				"ミス〇〇" : "ms",
				"サロンモデル" : "modelsalon",
				"撮影会" : "satsueikai",
				"ライブ/イベント" : "live",
				"ライター" : "writer",
				"モニター" : "moniter",
				"エキストラ" : "extra"
			}

			// 都道府県
			const CONST_PREFECTURE_ARRAY = {
				"1" : "hokkaido",
				"2" : "aomori",
				"3" : "iwate",
				"4" : "miyagi",
				"5" : "akita",
				"6" : "yamagata",
				"7" : "fukushima",
				"8" : "ibaraki",
				"9" : "tochigi",
				"10" : "gunma",
				"11" : "saitama",
				"12" : "chiba",
				"13" : "tokyo",
				"14" : "kanagawa",
				"15" : "nigata",
				"16" : "toyama",
				"17" : "ishikawa",
				"18" : "fukui",
				"19" : "yamanashi",
				"20" : "nagano",
				"21" : "gifu",
				"22" : "shizuoka",
				"23" : "aichi",
				"24" : "mie",
				"25" : "shiga",
				"26" : "kyoto",
				"27" : "ohsaka",
				"28" : "hyogo",
				"29" : "nara",
				"30" : "wakayama",
				"31" : "tottori",
				"32" : "shimane",
				"33" : "okayama",
				"34" : "hiroshima",
				"35" : "yamaguchi",
				"36" : "tokushima",
				"37" : "kagawa",
				"38" : "ehime",
				"39" : "kohchi",
				"40" : "fukuoka",
				"41" : "saga",
				"42" : "nagasaki",
				"43" : "kumamoto",
				"44" : "ohita",
				"45" : "miyazaki",
				"46" : "kagoshima",
				"47" : "okinawa"
			}

			// 初期処理
			ctrl.init = function(page, selectedGenre, word, searchType, tags, searchMap, isAlliancePage, genreTagsByRecommendTag, genreTagsBySubdomain){
				ctrl.genreTagsByRecommendTag = genreTagsByRecommendTag;
				ctrl.genreTagsBySubdomain = genreTagsBySubdomain;
				ctrl.isAlliancePage = isAlliancePage;
				ctrl.page = page;
				ctrl.selectedGenre = selectedGenre;

				ctrl.searchType = searchType;
				ctrl.tags = tags;

				ctrl.page.number = searchMap.pageNumber;
				ctrl.searchParam.minHeight = searchMap.minHeight;
				ctrl.searchParam.maxHeight = searchMap.maxHeight;
				ctrl.searchParam.minAge = searchMap.minAge;
				ctrl.searchParam.maxAge = searchMap.maxAge;
				ctrl.searchParam.minInstagramFollower = searchMap.minInstagramFollower;
				ctrl.searchParam.maxInstagramFollower = searchMap.maxInstagramFollower;
				ctrl.searchParam.minTwitterFollower = searchMap.minTwitterFollower;
				ctrl.searchParam.maxTwitterFollower = searchMap.maxTwitterFollower;
				ctrl.searchParam.minTiktokFollower = searchMap.minTiktokFollower;
				ctrl.searchParam.maxTiktokFollower = searchMap.maxTiktokFollower;
				ctrl.searchParam.minYoutubeFollower = searchMap.minYoutubeFollower;
				ctrl.searchParam.maxYoutubeFollower = searchMap.maxYoutubeFollower;
				ctrl.searchParam.evaluation = searchMap.averageEvaluation;
				ctrl.searchParam.appointmentNumber = searchMap.appointments;
				ctrl.isYoutubeUrl = searchMap.isYoutubeUrl;
				ctrl.countryList = searchMap.countryList === null ? [] : searchMap.countryList;
				ctrl.prefectureList = searchMap.currentPrefectureId;
				ctrl.occupationList = searchMap.occupation;
				ctrl.performanceList = searchMap.performance;
				ctrl.bornPrefectureList = searchMap.bornPrefectureId;
				ctrl.searchParam.tagList = searchMap.genreTagName;
				ctrl.sort.column = searchMap.sortColumn;
				ctrl.sortColumn = searchMap.sortColumn;
				ctrl.order = searchMap.order;
				ctrl.searchParam.gender = searchMap.gender;
				ctrl.genderList = searchMap.gender;
				ctrl.referencePrice = searchMap.referencePrice;
				ctrl.searchParam.minReferencePrice = searchMap.minReferencePrice;
				ctrl.searchParam.maxReferencePrice = searchMap.maxReferencePrice;

				ctrl.searchReview = false;
				ctrl.searchReviewText = '評価';
                ctrl.searchAge = false;
                ctrl.searchAgeText = '年齢';
                ctrl.searchHeight = false;
                ctrl.searchHeightText = '身長'
                ctrl.searchGender = false;
                ctrl.searchGenderText = '性別';
				ctrl.refineShow = false;
				//ctrl.freeword = decodeURI(location.search.substring(6));
				ctrl.freeword = word;
				ctrl.listForm = 0;
				ctrl.areaTohoku = false;
				ctrl.areaKanto = false;
				ctrl.areaChubu = false;
				ctrl.areaKinki = false;
				ctrl.areaChugoku = false;
				ctrl.areaKyusyu = false;
				ctrl.bornreaTohoku = false;
				ctrl.bornreaKanto = false;
				ctrl.bornreaChubu = false;
				ctrl.bornreaKinki = false;
				ctrl.bornreaChugoku = false;
				ctrl.bornreaKyusyu = false;

                ctrl.searchProductionText = '所属';
                ctrl.searchProduction = false;
                ctrl.inProduction = false;
                ctrl.notInProduction = false;

				if(ctrl.searchParam.evaluation == null) ctrl.searchParam.evaluation = 0;
				if(ctrl.prefectureList == null) ctrl.prefectureList = [];
				if(ctrl.occupationList == null) ctrl.occupationList = [];
				if(ctrl.performanceList == null) ctrl.performanceList = [];
				if(ctrl.bornPrefectureList == null) ctrl.bornPrefectureList = [];
				if(ctrl.genderList == null) ctrl.genderList = [];

				// 職業のチェックボックスをclick
				ctrl.setCheckBox(ctrl.occupationList, CONST_OCCUPATION_ARRAY);
				// 活動経験のチェックボックスをclick
				ctrl.setCheckBox(ctrl.performanceList, CONST_PERFORMANCE_ARRAY);

				// デバイス判断
				var windowWidth = window.innerWidth;
				ctrl.device = (windowWidth > breakpointValue.pc) ? 'pc' : 'sp';
				
				if (ctrl.device == 'sp') {
					ctrl.listForm = 1;
					// 在住都道府県のチェックボックスをclick
					ctrl.setCurrentPrefecture(false, ctrl.prefectureList);
					// 出身都道府県のチェックボックスをclick
					ctrl.setBornPrefecture(false, ctrl.bornPrefectureList);
				} else {
					// 在住都道府県のチェックボックスをclick
					ctrl.setCurrentPrefecture(true, ctrl.prefectureList);
					// 出身都道府県のチェックボックスをclick
					ctrl.setBornPrefecture(true, ctrl.bornPrefectureList);
				}

	            //性別選択
				ctrl.initCheckBoxGender(); 

				// カラムチェック
				ctrl.checkSearchColumn();
				if(ctrl.searchParam.maxHeight == 0) ctrl.searchParam.maxHeight = null;
				if(ctrl.searchParam.minAge == 0) ctrl.searchParam.minAge = null;
				if(ctrl.searchParam.maxAge == 0) ctrl.searchParam.maxAge = null;
				if(ctrl.searchParam.minReferencePrice == 0) ctrl.searchParam.minReferencePrice = null;
				if(ctrl.searchParam.maxReferencePrice == 0) ctrl.searchParam.maxReferencePrice = null;
				if(ctrl.searchParam.minHeight == 0) ctrl.searchParam.minHeight = null;

				ctrl.belong = searchMap.belong;
				if (ctrl.belong == 3) {
					ctrl.inProduction = true;
					ctrl.inFreelance = true;
				} else if (ctrl.belong == 1) {
					ctrl.inProduction = true;
					ctrl.inFreelance = false;
				} else if (ctrl.belong == 2) {
					ctrl.inProduction = false;
					ctrl.inFreelance = true;
				}
				ctrl.searchCondition();
				ctrl.showSearchValue();
				ctrl.page.number++;
			}

			ctrl.clickAllGenreForAlliance = function (genreTags) {
				for (let i = 0; i < genreTags.length; i++) {
					ctrl.tagsId.push(genreTags[i].id);
				}

				ctrl.checkConstainsAll = ctrl.tagsId.every(tagId => {
					return ctrl.tags.includes(tagId);
				})

				if (ctrl.checkConstainsAll) {
					for (let i = 0; i < ctrl.tagsId.length; i++) {
						let index = ctrl.tags.indexOf(ctrl.tagsId[i]);
						if (index !== -1) {
							ctrl.tags.splice(index, 1);
						}
					}
				} else {
					for (let i = 0; i < genreTags.length; i++) {
						if (!ctrl.tags.includes(genreTags[i].id)) {
							ctrl.tags.push(genreTags[i].id);
						}
					}
				}
				ctrl.tagsId = [];
			}

			ctrl.checkAllGenreForAlliance = function (genreTags) {
				ctrl.tagIdList = [];
				for (let i = 0; i < genreTags.length; i++) {
					ctrl.tagIdList.push(genreTags[i].id);
				}

				ctrl.checkConstainsAll = ctrl.tagIdList.every(elem => ctrl.tags.includes(elem));
				if (ctrl.checkConstainsAll) {
					return true
				}
				return false;
			}

			ctrl.sortSearch = function(order) {
				if(order)ctrl.order = order;
				// あいうえお順の場合
				if (ctrl.sort.column == 'name') {
					ctrl.order = 'asc'; // 昇順
				}
				ctrl.checkSearchColumn();
				ctrl.page.number = 1;
				ctrl.modelCheck();
			};

			ctrl.searchCondition = function () {
				// keyword
				if (ctrl.freeword) {
					ctrl.useSearchValue.push(ctrl.freeword);
				}

				// height
				if (ctrl.searchParam.minHeight) {
					ctrl.useSearchValue.push(ctrl.searchParam.minHeight + "cm以上");
				}
				if (ctrl.searchParam.maxHeight) {
					ctrl.useSearchValue.push(ctrl.searchParam.maxHeight + "cm以下");
				}

				// age
				if (ctrl.searchParam.minAge) {
					ctrl.useSearchValue.push(ctrl.searchParam.minAge + "歳以上");
				}
				if (ctrl.searchParam.maxAge) {
					ctrl.useSearchValue.push(ctrl.searchParam.maxAge + "歳以下");
				}

				// instagram follower
				if (ctrl.searchParam.minInstagramFollower && ctrl.searchParam.maxInstagramFollower) {
					ctrl.useSearchValue.push(instagramUseSearchText + ctrl.searchParam.minInstagramFollower + "以上、" + instagramUseSearchText + ctrl.searchParam.maxInstagramFollower + "以下");
				} else {
					if (ctrl.searchParam.minInstagramFollower) {
						ctrl.useSearchValue.push(instagramUseSearchText + ctrl.searchParam.minInstagramFollower + "以上");
					}
					if (ctrl.searchParam.maxInstagramFollower) {
						ctrl.useSearchValue.push(instagramUseSearchText + ctrl.searchParam.maxInstagramFollower + "以下");
					}
				}

				// twitter follower
				if (ctrl.searchParam.minTwitterFollower && ctrl.searchParam.maxTwitterFollower) {
					ctrl.useSearchValue.push(twitterUseSearchText + ctrl.searchParam.minTwitterFollower + "以上、" + twitterUseSearchText + ctrl.searchParam.maxTwitterFollower + "以下");
				} else {
					if (ctrl.searchParam.minTwitterFollower) {
						ctrl.useSearchValue.push(twitterUseSearchText + ctrl.searchParam.minTwitterFollower + "以上");
					}
					if (ctrl.searchParam.maxTwitterFollower) {
						ctrl.useSearchValue.push(twitterUseSearchText + ctrl.searchParam.maxTwitterFollower + "以下");
					}
				}

				// tiktok follower
				if (ctrl.searchParam.minTiktokFollower && ctrl.searchParam.maxTiktokFollower) {
					ctrl.useSearchValue.push(tiktokUseSearchText + ctrl.searchParam.minTiktokFollower + "以上、" + tiktokUseSearchText + ctrl.searchParam.maxTiktokFollower + "以下");
				} else {
					if (ctrl.searchParam.minTiktokFollower) {
						ctrl.useSearchValue.push(tiktokUseSearchText + ctrl.searchParam.minTiktokFollower + "以上");
					}
					if (ctrl.searchParam.maxTiktokFollower) {
						ctrl.useSearchValue.push(tiktokUseSearchText + ctrl.searchParam.maxTiktokFollower + "以下");
					}
				}

				// youtube follower
				if (ctrl.searchParam.minYoutubeFollower && ctrl.searchParam.maxYoutubeFollower) {
					ctrl.useSearchValue.push(youtubeUseSearchText + ctrl.searchParam.minYoutubeFollower + "以上、" + youtubeUseSearchText + ctrl.searchParam.maxYoutubeFollower + "以下");
				} else {
					if (ctrl.searchParam.minYoutubeFollower) {
						ctrl.useSearchValue.push(youtubeUseSearchText + ctrl.searchParam.minYoutubeFollower + "以上");
					}
					if (ctrl.searchParam.maxYoutubeFollower) {
						ctrl.useSearchValue.push(youtubeUseSearchText + ctrl.searchParam.maxYoutubeFollower + "以下");
					}
				}

				// country
				if (ctrl.countryList != null) {
					ctrl.countryListCopy = Array.from(new Set(ctrl.countryList));
					if (ctrl.countryListCopy.includes(ctrl.jpString)) {
						if (ctrl.prefectureList == null || ctrl.prefectureList.length === 0) {
							ctrl.changeSearchCountryLabel(ctrl.countryListCopy);
							ctrl.countryListCopy.forEach(c => ctrl.useSearchValue.push(c));
						} else {
							var arr = ctrl.countryListCopy.filter(c => c !== ctrl.jpString);
							ctrl.changeSearchCountryLabel(arr);
							for (let i = 0; i < arr.length; i++) {
								ctrl.useSearchValue.push(arr[i]);
							}
						}
					} else {
						ctrl.changeSearchCountryLabel(ctrl.countryListCopy);
						ctrl.countryListCopy.forEach(c => ctrl.useSearchValue.push(c));
					}
				}

				// prefecture
				if (ctrl.prefectureList != null && ctrl.countryList.includes(ctrl.jpString)) {
					for (let i = 0; i < ctrl.prefectureList.length; i++) {
						ctrl.useSearchValue.push(ctrl.prefectureValue[ctrl.prefectureList[i]]);
					}
				}

				// born prefecture
				if (ctrl.bornPrefectureList != null) {
					for (let i = 0; i < ctrl.bornPrefectureList.length; i++) {
						ctrl.birthplaceValue.forEach(place => {
							if (place.key === ctrl.bornPrefectureList[i]) {
								ctrl.useSearchValue.push(place.value);
							}
						})
					}
				}

				// gender
				if (ctrl.genderList != null || ctrl.genderList.length > 0) {
					ctrl.genderListCopy = Array.from(new Set(ctrl.genderList));
					ctrl.changeSearchGenderLabel(ctrl.genderListCopy);
					ctrl.genderListCopy.forEach(gender => ctrl.useSearchValue.push(gender));
				}

				// tag
				if (ctrl.tags != null) {
					if (ctrl.isAlliancePage) {
						if (ctrl.genreTagsByRecommendTag) {
							for (let i = 0; i < ctrl.tags.length; i++) {
								ctrl.genreTagsByRecommendTag.forEach(genre => {
									if (genre.id === ctrl.tags[i]) {
										ctrl.useSearchValue.push(genre.name);
									}
								})
							}
						}
						if (ctrl.genreTagsBySubdomain) {
							for (let i = 0; i < ctrl.tags.length; i++) {
								ctrl.genreTagsBySubdomain.forEach(genre => {
									if (genre.id === ctrl.tags[i]) {
										ctrl.useSearchValue.push(genre.name);
									}
								})
							}
						}
					} else {
						for (let i = 0; i < ctrl.tags.length; i++) {
							ctrl.searchCastGenreLabelValue.forEach(genre => {
								if (genre.key === ctrl.tags[i]) {
									ctrl.useSearchValue.push(genre.value);
								}
							})
						}
					}
				}

				// isYoutubeUrl
				if (ctrl.isYoutubeUrl) {
					ctrl.useSearchValue.push('動画あり');
				}

				// occupation
				if (ctrl.occupationList && ctrl.occupationList.length > 0) {
					ctrl.occupationList.forEach(occupation => {
						ctrl.useSearchValue.push(occupation);
					})
				}

				// performance
				if (ctrl.performanceList && ctrl.performanceList.length > 0) {
					ctrl.performanceList.forEach(performance => {
						ctrl.useSearchValue.push(performance);
					})
				}

				//production or freelance
				if (ctrl.belong == 1) {
					ctrl.useSearchValue.push('プロダクション');
				} else if (ctrl.belong == 2) {
					ctrl.useSearchValue.push('フリーランス');
				} else if (ctrl.belong == 3) {
					ctrl.useSearchValue.push('プロダクション');
					ctrl.useSearchValue.push('フリーランス');
				}
			}

			ctrl.clickAllGenre = function (genreId) {
				ctrl.tagsOfGenre = ctrl.searchCastGenreValue[genreId].hasGenre;
				ctrl.tagsOfGenre.forEach(tag => {
					ctrl.tagsId.push(tag.id);
				})
				ctrl.checkConstainsAll = ctrl.tagsId.every(tagId => {
					return ctrl.tags.includes(tagId);
				})
				if (ctrl.checkConstainsAll) {
					for (let i = 0; i < ctrl.tagsOfGenre.length; i++) {
						let index = ctrl.tags.indexOf(ctrl.tagsOfGenre[i].id);
						if (index !== -1) {
							ctrl.tags.splice(index, 1);
						}
					}
				} else {
					for (let i = 0; i < ctrl.tagsOfGenre.length; i++) {
						let index = ctrl.tags.indexOf(ctrl.tagsOfGenre[i].id);
						if (index !== -1) {
							ctrl.tags.splice(index, 1);
						}
						ctrl.tags.push(ctrl.tagsOfGenre[i].id);
					}
				}
				ctrl.tagsId = [];
			}

			ctrl.searchCastByTagId = function (tagId) {
				ctrl.clear();
				ctrl.searchType = 1;
				ctrl.countryList = [];
				ctrl.prefectureList = [];
				ctrl.bornPrefectureList = [];
				ctrl.freeword = null;
				ctrl.tags = []; // reset tag list
				ctrl.tags.push(tagId);
				ctrl.modelCheck();
			}

			ctrl.checkAllGenre = function (genreId) {
				ctrl.tagsOfGenre = ctrl.searchCastGenreValue[genreId].hasGenre;
				for (let i = 0; i < ctrl.tagsOfGenre.length; i++) {
					let index = ctrl.tags.indexOf(ctrl.tagsOfGenre[i].id);
					if (index === -1) {
						return false;
					}
				}
				return true;
			}

			ctrl.checkGenre = function (tag) {
				let index = ctrl.tags.indexOf(tag.id);
				if (index !== -1) {
					ctrl.tags.splice(index, 1);
				} else {
					ctrl.tags.push(tag.id);
				}
			}

			ctrl.showSearchValue = function () {
				ctrl.countrySearchValue = Array.from(new Set(ctrl.countryList));
				ctrl.changeSearchCountryLabel(ctrl.countrySearchValue);

				if (ctrl.countryList.includes(ctrl.jpString)) {
					for (let i = 0; i < ctrl.prefectureList.length; i++) {
						ctrl.currentPrefectureSearchValue.push(ctrl.prefectureValue[ctrl.prefectureList[i]]);
					}
				}

				for (let i = 0; i < ctrl.bornPrefectureList.length; i++) {
					ctrl.birthplaceValue.forEach(place => {
						if (place.key === ctrl.bornPrefectureList[i]) {
							ctrl.bornPrefectureSearchValue.push(place.value);
						}
					})
				}

				if (ctrl.isAlliancePage) {
					if (ctrl.genreTagsByRecommendTag) {
						for (let i = 0; i < ctrl.tags.length; i++) {
							ctrl.genreTagsByRecommendTag.forEach(genre => {
								if (genre.id === ctrl.tags[i]) {
									ctrl.genreSearchValue.push(genre.name);
								}
							})
						}
					}
					if (ctrl.genreTagsBySubdomain) {
						for (let i = 0; i < ctrl.tags.length; i++) {
							ctrl.genreTagsBySubdomain.forEach(genre => {
								if (genre.id === ctrl.tags[i]) {
									ctrl.genreSearchValue.push(genre.name);
								}
							})
						}
					}
				} else {
					for (let i = 0; i < ctrl.tags.length; i++) {
						ctrl.searchCastGenreLabelValue.forEach(genre => {
							if (genre.key === ctrl.tags[i]) {
								ctrl.genreSearchValue.push(genre.value);
							}
						})
					}
				}
			}

			ctrl.changeSearchCountryLabel = function (countryList) {
				for (let index = 0; index < countryList.length; index++) {
					countryList[index] = ctrl.countryValue[countryList[index]];
				}
			}

			ctrl.changeSearchGenderLabel = function (genderList) {
				for (let index = 0; index < genderList.length; index++) {
					genderList[index] = ctrl.genderValue[genderList[index]];
				}
			}

			/**
			 * 出身地取得
			 * @param notice
			 */
			ctrl.getBirthplace = function (code) {
				for (var index in ctrl.birthplaceValue) {
					if (ctrl.birthplaceValue[index].key == code) {
						return ctrl.birthplaceValue[index].value;
					}
				}
			}

			ctrl.genderJa = function (gender) {
				return ctrl.genderValue[gender];
			}

			ctrl.isJapan = false;
			ctrl.checkCountry = function(countryKey) {
				let index = ctrl.countryList.indexOf(countryKey);
				if (index !== -1) {
					ctrl.countryList.splice(index, 1);
				} else {
					ctrl.countryList.push(countryKey);
				}
				ctrl.isJapan = ctrl.countryList.includes(ctrl.jpString);
			};

			ctrl.setCurrentCountryList = function (key) {
				if (ctrl.countryList.includes(key)) {
					if (key === ctrl.jpString) {
						ctrl.isJapan = true;
					}
					return true;
				}
			}

			//絞り込み検索チェックボックスクリック時
			ctrl.clickCheckBoxSearch = function (checkBoxValueList, value) {
				if (checkBoxValueList.indexOf(value) >= 0) {
					checkBoxValueList.splice(checkBoxValueList.indexOf(value), 1)
				} else {
					checkBoxValueList.push(value);
				}
			}

			ctrl.paddingZero = function (num, digit) {
				return ('0000' + num).slice(-1 * digit);
			}

			ctrl.calcAge = function(date){

				if(date){
					var birth = new Date(date); // ここに誕生日を書いてください
					var y2 = ctrl.paddingZero(birth.getFullYear(), 4);
					var m2 = ctrl.paddingZero(birth.getMonth() + 1, 2);
					var d2 = ctrl.paddingZero(birth.getDate(), 2);

					var today = new Date();
					var y1 = ctrl.paddingZero(today.getFullYear(), 4);
					var m1 = ctrl.paddingZero(today.getMonth() + 1, 2);
					var d1 = ctrl.paddingZero(today.getDate(), 2);

					return Math.floor((Number(y1 + m1 + d1) - Number(y2 + m2 + d2)) / 10000) + "歳";
				}else{
					return "";
				}

			}

			/**
			 * 在住都道府県
			 * 条件が設定されていたならチェックボックスにチェックをつける
			 * SPの場合地方欄のトグルボタンをONに設定
			 */
			ctrl.setCurrentPrefecture = function(pcFlg, list) {
				if(list != null) {
					if(pcFlg) {
						for(let key of list) {
							$('#' + CONST_PREFECTURE_ARRAY[key]).prop('checked', true);
						}
					} else {
						for(let key of list) {
							$('#sp' + CONST_PREFECTURE_ARRAY[key]).prop('checked', true);

							switch(true) {
								case key <= 7 : //北海道・東北
									ctrl.areaTohoku = true;
								  	break;
								case key <= 14: // 関東
									ctrl.areaKanto = true;
								  	break;
								case key <= 23: // 中部
									ctrl.areaChubu = true;
								  	break;
								case key <= 30: // 近畿
									ctrl.areaKinki = true;
								  	break;
								case key <= 39: // 中国・四国
									ctrl.areaChugoku = true;
									break;
								case key <= 47: // 九州・沖縄
									ctrl.areaKyusyu = true;
									break;
							}
						}
					}
				}
			}

			ctrl.setCurrentCountryList = function (key) {
				if (ctrl.countryList.includes(key)) {
					if (key === "JP") {
						ctrl.isJapan = true;
					}
					return true;
				}
			}

			/**
			 * 出身都道府県
			 * 条件が設定されていたならチェックボックスにチェックをつける
			 * SPの場合地方欄のトグルボタンをONに設定
			 */
			ctrl.setBornPrefecture = function (pcFlg, list) {
				if(list != null) {
					if(pcFlg) {
						for(let key of list) {
							$('#b_' + CONST_PREFECTURE_ARRAY[key]).prop('checked', true);
						}
					} else {
						for(let key of list) {
							$('#b_sp' + CONST_PREFECTURE_ARRAY[key]).prop('checked', true);

							switch(true) {
								case key <= 7 : //北海道・東北
									ctrl.bornareaTohoku = true;
									break;
								case key <= 14: // 関東
									ctrl.bornareaKanto = true;
									break;
								case key <= 23: // 中部
									ctrl.bornareaChubu = true;
									break;
								case key <= 30: // 近畿
									ctrl.bornareaKinki = true;
									break;
								case key <= 39: // 中国・四国
									ctrl.bornareaChugoku = true;
									break;
								case key <= 47: // 九州・沖縄
									ctrl.bornareaKyusyu = true;
									break;
							}
						}
					}
				}
			}
			
			// 条件が設定されていたならチェックボックスにチェックをつける
			ctrl.setCheckBox = function (list, map) {				
				if(list != null) { 
					for(let key of list) {
						$('#' + map[key]).prop('checked', true);
					}
				}
			}

	        //絞り込み検索チェックボックスクリック時
			ctrl.clickCheckBoxSearch = function (checkBoxValueList, value) {
				if (checkBoxValueList.indexOf(value) >= 0) {
					checkBoxValueList.splice(checkBoxValueList.indexOf(value), 1)
				} else {
					checkBoxValueList.push(value);
				}
			}

            // デバイス判断
            $(window).on('load resize', function() {
                var windowWidth = window.innerWidth;
                if (windowWidth > breakpointValue.pc) {
                    // PCの処理
                    ctrl.device = 'pc';
                } else {
                    // SPの処理
                    ctrl.device = 'sp';
                    ctrl.listForm = 1;
                }
            });

			//都道府県タグリストをhtml用に加工
			ctrl.getPrefectures = function(prefectureTags,prefectureCounts){
				var prefectures = [];
				var str;
				prefectures.push('--');
				for(var i = 0; i < prefectureTags.length; i++){
					str = ctrl.checkPrefTagNumber(prefectureTags[i],prefectureCounts[i]);
					prefectures.push(str);
				}
				ctrl.prefecture = prefectures;
			}

			//タグの該当件数が0件なら()なし
			ctrl.checkTagNumber = function(prefTag){
				if(prefTag.modelNumber == 0){
					return prefTag.name;
				}else{
					return prefTag.name + "（" +  prefTag.modelNumber + "）";
				}
			}

            ctrl.isSearchReference = function(selectedGenre) {
                if (selectedGenre==null || selectedGenre == 0) {
                    return true;
                }else{
                    switch (selectedGenre) {
                        case 1: ctrl.referencePrice = "model"; break;
                        case 2: ctrl.referencePrice = "influencer"; break;
                        default: ctrl.referencePrice = "talent"; break;
                    }
                    return false;
                }
            }

			//都道府県タグの該当件数が0件なら()なし
			ctrl.checkPrefTagNumber = function(prefTag,prefCount){
				var count = parseInt(prefTag.influencerCount) + parseInt(prefCount);
				if(count == 0){
					return prefTag.name;
				}else{
					return prefTag.name + "（" +  count + "）";
				}
			}

			// キャストジャンル表示
			ctrl.displayCastGenre = function(cast) {
				var castGenreText = "";
				for (var i = 0; i < cast.castGenreIdList.length; i++) {
					if (i == cast.castGenreIdList.length - 1) {
						castGenreText += castGenreValue[cast.castGenreIdList[i]];
					} else {
						castGenreText += castGenreValue[cast.castGenreIdList[i]] + " / ";
					}
				}
				return castGenreText;
			}
			
			//【UIリニューアル】
			// クリア時設定
			ctrl.clear = function () {
				ctrl.searchParam.minAge = null;
				ctrl.searchParam.maxAge = null;
				ctrl.searchParam.minHeight = null;
				ctrl.searchParam.maxHeight = null;
				ctrl.genderList = [];
				ctrl.searchParam.minInstagramFollower = null;
				ctrl.searchParam.maxInstagramFollower = null;
				ctrl.searchParam.minTwitterFollower = null;
				ctrl.searchParam.maxTwitterFollower = null;
				ctrl.searchParam.minTiktokFollower = null;
				ctrl.searchParam.maxTiktokFollower = null;
				ctrl.searchParam.minYoutubeFollower = null;
				ctrl.searchParam.maxYoutubeFollower = null;
				ctrl.occupationList = [];
				ctrl.performanceList = [];
				ctrl.isYoutubeUrl = false;
			};
			
			//検索項目に中身が入っているか確認
			ctrl.checkSearchColumn = function () {


                    if(ctrl.inProduction){
                        ctrl.searchProductionText = '事務所所属';
                    }else if(ctrl.notInProduction) {
                        ctrl.searchProductionText = 'フリーランス';
                    }else{
                        ctrl.searchProductionText = '所属';
                    }

			    //評価
                if (ctrl.searchParam.evaluation > 0) {
                    ctrl.searchReviewText = '★' + ctrl.searchParam.evaluation + '〜';
                } else {
                    ctrl.searchParam.evaluation = 0;
                    ctrl.searchReviewText = '評価';
                }
                //年齢
                if (ctrl.searchParam.minAge > 0 || ctrl.searchParam.maxAge > 0) {
                    var text = '〜';
                    if (ctrl.searchParam.minAge > 0) {
                        text = ctrl.searchParam.minAge + '歳' + text;
                    }
                    if (ctrl.searchParam.maxAge > 0) {
                        text = text + ctrl.searchParam.maxAge + '歳';
                    }
                    ctrl.searchAgeText = text;
                } else {
                    ctrl.searchAgeText = '年齢';
                }
                //身長
                if (ctrl.searchParam.minHeight > 0 || ctrl.searchParam.maxHeight > 0) {
                    var text = '〜';
                    if (ctrl.searchParam.minHeight > 0) {
                        text = ctrl.searchParam.minHeight + 'cm' + text;
                    }
                    if (ctrl.searchParam.maxHeight > 0) {
                        text = text + ctrl.searchParam.maxHeight + 'cm';
                    }
                    ctrl.searchHeightText = text;
                } else {
                    ctrl.searchHeightText = '身長';
                }
                //性別
                if(ctrl.genderList == null || ctrl.genderList == ""){
                    ctrl.searchParam.gender = null;
                    ctrl.searchGenderText = '性別';
                }else{
                    ctrl.searchParam.gender = ctrl.genderList;
                    var textList = [];
                    for (var i = 0; i < ctrl.genderList.length; i++) {
                        if (ctrl.genderList[i] == 'male') {
                            textList.push('男性');
                        } else if (ctrl.genderList[i] == 'female') {
                            textList.push('女性');
                        } else if (ctrl.genderList[i] == 'extra') {
                            textList.push('その他');
                        }
                    }
                    ctrl.searchGenderText = textList.join(',');
                }
                
				
				if(ctrl.tagList.length == 0){
					ctrl.searchParam.tagList = "";
				}else{
					ctrl.searchParam.tagList = ctrl.tagList;
				}

				if(ctrl.isYoutubeUrl == null)ctrl.isYoutubeUrl = null;

				if(ctrl.prefectureList.length == 0){
					ctrl.searchParam.prefectureList = "";
				}else{
					ctrl.searchParam.prefectureList = ctrl.prefectureList;
				}

				if(ctrl.occupationList.length == 0){
					ctrl.searchParam.occupationList = "";
				}else{
					ctrl.searchParam.occupationList = ctrl.occupationList;
				}

				if(ctrl.performanceList.length == 0){
					ctrl.searchParam.performanceList = "";
				}else{
					ctrl.searchParam.performanceList = ctrl.performanceList;
				}

				if(ctrl.bornPrefectureList.length == 0){
					ctrl.searchParam.bornPrefectureList = "";
				}else{
					ctrl.searchParam.bornPrefectureList = ctrl.bornPrefectureList;
				}

				if(ctrl.twitterFollowerCount == null) ctrl.twitterFollowerCount = 0;
				if(ctrl.instagramFollowerCount == null) ctrl.instagramFollowerCount = 0;
				if(ctrl.sort.column == null)ctrl.sort.column = "priority";
				if(ctrl.order == null)ctrl.order = "desc";


				if (ctrl.selectedGenre == null) {
				    ctrl.selectedGenre = 0;
				}

                //オファー参考価格
                if (ctrl.referencePrice == null ) ctrl.referencePrice = "";
                if (ctrl.searchParam.minReferencePrice == null || ctrl.searchParam.minReferencePrice == ""){
                    ctrl.searchParam.minReferencePrice = 0;
                }
                if (ctrl.searchParam.maxReferencePrice == null || ctrl.searchParam.maxReferencePrice == ""){
                    ctrl.searchParam.maxReferencePrice = 0;
                }

				if (ctrl.prefectureList.length === 0) {
					ctrl.searchParam.prefectureList = null;
				} else {
					ctrl.searchParam.prefectureList = ctrl.prefectureList;
				}

				if (ctrl.bornPrefectureList.length === 0) {
					ctrl.searchParam.bornPrefectureList = null;
				} else {
					ctrl.searchParam.bornPrefectureList = ctrl.bornPrefectureList;
				}
			}

      		//コンバーションページon
      		$rootScope.$on("onConversionPage", function(){
          		$window.google_trackConversion(googleConversionConfig);
      		});

			//【UIリニューアル】チェックボックスクリック時
			ctrl.clickCheckBox = function(checkBoxValueList, value, bmsImageHash, profileCode){
			    var castIndex = document.getElementById('cast_'+value);
			    var castElem = angular.element(castIndex);
			    var castCheckIndex = document.getElementById('castcheck_'+value);
                var checkElem = angular.element(castCheckIndex);
				if(checkBoxValueList.indexOf(value) >= 0){
					checkBoxValueList.splice(checkBoxValueList.indexOf(value), 1);
					delete ctrl.checkBoxModelImage[value];
					ctrl.checkedProfileCode.splice(ctrl.checkedProfileCode.indexOf(profileCode), 1);
					if (ctrl.listForm == 0) {
					    castElem.removeClass('selected');
					    checkElem.prop("checked", false);
					} else {
					    castElem.removeClass('select');
					    checkElem.prop("checked", false);
					}
				}else{
					checkBoxValueList.push(value);
					ctrl.addList(ctrl.checkBoxModelImage, bmsImageHash, value);
					ctrl.checkedProfileCode.push(profileCode);
					if (ctrl.listForm == 0) {
					    castElem.addClass('selected');
					    checkElem.prop("checked", true);
					} else {
					    castElem.addClass('select');
					    checkElem.prop("checked", true);
					}
				}
			}

			//絞り込み検索チェックボックスクリック時
			ctrl.clickCheckBoxSearch = function (checkBoxValueList, value) {
				if (checkBoxValueList.indexOf(value) >= 0) {
					checkBoxValueList.splice(checkBoxValueList.indexOf(value), 1)
				} else {
					checkBoxValueList.push(value);
				}
			}

          	//性別絞り込みボックス初期表示時
          	ctrl.initCheckBoxGender = function(){
            	// 性別を選択
            	if(ctrl.genderList != null && ctrl.genderList.length > 0){
              		for (var i = 0; i < ctrl.genderList.length; i++) {
                		if (ctrl.genderList[i] == 'male') {
                  			ctrl.selectMale = true;
              		  	} else if (ctrl.genderList[i] == 'female') {
                  			ctrl.selectFemale = true;
                		} else if (ctrl.genderList[i] == 'extra') {
                  			ctrl.selectExtra = true;
                		}
              		}
            	}
          　}
			
            //性別絞り込みボックスクリック時
            ctrl.clickCheckBoxGender = function(value){
                if(ctrl.genderList.indexOf(value) >= 0){
                    ctrl.genderList.splice(ctrl.genderList.indexOf(value), 1)
                }else{
                    ctrl.genderList.push(value);
                }
                if (value == 'male') {
                    ctrl.selectMale = !ctrl.selectMale;
                } else if (value == 'female') {
                    ctrl.selectFemale = !ctrl.selectFemale;
                } else if (value == 'extra') {
                    ctrl.selectExtra = !ctrl.selectExtra;
                }
            }

            ctrl.addList = function(checkBoxValueList, value, key){
                checkBoxValueList[key] = value;
            }

			//【UIリニューアル】チェックされたモデル数
            ctrl.checkBoxCheckedCount = function(modelId, bmsImageHash, profileCode){
                ctrl.clickCheckBox(ctrl.checkBoxModelId, modelId, bmsImageHash, profileCode);
                ctrl.checkBoxChecked = ctrl.checkBoxModelId.length;
                if (ctrl.checkBoxChecked > 10) {
                    bootstrapModal.alert('指名オファーを一度に送れる人数は最大10名までです。');
                    ctrl.checkBoxCheckedCount(modelId, bmsImageHash, profileCode);
                }
                if(ctrl.checkBoxChecked > 0){
                    ctrl.castChecked = true;
                }else{
                    ctrl.castChecked = false;
                }
            }
			
			//【UIリニューアル】さらに絞り込む表示
            ctrl.openRefineList = function() {
                ctrl.refineShow = !ctrl.refineShow;
            }

			//【UIリニューアル】list ⇔ glid 変換
			ctrl.changeCastListForm = function(form) {
			    ctrl.listForm = form;
			}

			//【UIリニューアル】実績表示
			ctrl.editCastStatus = function(cast) {
			    var statusText = [];
			    // 平均応答時間
			    if (cast.averageResponseTime != null) {
			        if (cast.averageResponseTime <= 360) {
			            statusText.push("返信6h");
			        } else if (cast.averageResponseTime <= 720) {
			            statusText.push("返信12h");
			        } else if (cast.averageResponseTime <= 1440) {
			            statusText.push("返信24h");
			        }
			    }
			    // 出演動画
			    if (cast.youtubeUrl) {
			        statusText.push("出演動画");
			    }
			    // 起用実績
			    if (cast.appointments >= 3 && cast.appointments < 5) {
			        statusText.push("実績3以上");
			    } else if (cast.appointments >= 5 && cast.appointments < 10) {
			        statusText.push("実績5以上");
			    } else if (cast.appointments >= 10) {
			        statusText.push("実績10以上");
			    }
				
				return statusText;
			}

			// クリア時にページを再読み込み
			ctrl.customLoad = function(){
				$window.location.reload();
			};

            //【UIリニューアル】絞り込み検索
            ctrl.modelCheck = function(sortColumn, order) {
                if(sortColumn)ctrl.sort.column = sortColumn;
                if(order)ctrl.order = order;
                if (sortColumn == 'name' || sortColumn == 'response') {
                    ctrl.order = 'asc';
                }
                ctrl.page.number = 1;
				ctrl.modelSearch();
				ctrl.closeModalSearch();
			};

            ctrl.countryList = [];
            ctrl.isJapan = false;
            ctrl.checkCountry = function(countryKey) {
				let index = ctrl.countryList.indexOf(countryKey);
				if (index !== -1) {
					ctrl.countryList.splice(index, 1);
				} else {
					ctrl.countryList.push(countryKey);
				}
				ctrl.isJapan = ctrl.countryList.includes('JP');
			};

			//【UIリニューアル】絞り込み検索
			ctrl.modelSearch = function () {
				if (ctrl.countryList.length === 0) {
					ctrl.countryList = [];
				}
				ctrl.checkSearchColumn();

				if (ctrl.inProduction && ctrl.inFreelance) {
					ctrl.belong = 3;
				} else if (ctrl.inProduction && (!ctrl.inFreelance)) {
					ctrl.belong = 1;
				} else if ((!ctrl.inProduction) && ctrl.inFreelance) {
					ctrl.belong = 2;
				} else {
					ctrl.belong = null;
				}

				var encodeQuery = ctrl.getURLParam();

				modelSearchResource.getPage({
					minAge: ctrl.searchParam.minAge,
					maxAge: ctrl.searchParam.maxAge,
					minHeight: ctrl.searchParam.minHeight,
					maxHeight: ctrl.searchParam.maxHeight,
					minInstagramFollower: ctrl.searchParam.minInstagramFollower,
					maxInstagramFollower: ctrl.searchParam.maxInstagramFollower,
					minTwitterFollower: ctrl.searchParam.minTwitterFollower,
					maxTwitterFollower: ctrl.searchParam.maxTwitterFollower,
					minTiktokFollower: ctrl.searchParam.minTiktokFollower,
					maxTiktokFollower: ctrl.searchParam.maxTiktokFollower,
					minYoutubeFollower: ctrl.searchParam.minYoutubeFollower,
					maxYoutubeFollower: ctrl.searchParam.maxYoutubeFollower,
					genderList: ctrl.searchParam.gender === null ? null : ctrl.searchParam.gender,
					countryList: ctrl.countryList.length === 0 ? null : ctrl.countryList,
					currentPrefectureList: ctrl.searchParam.prefectureList === null ? null : ctrl.searchParam.prefectureList,
					bornPrefectureList: ctrl.searchParam.bornPrefectureList === null ? null : ctrl.searchParam.bornPrefectureList,
					keyword: ctrl.freeword,
					searchType: ctrl.searchType,
					tags: ctrl.tags.length > 0 ? ctrl.tags : null,
					sortColumn: ctrl.sort.column,
					order: ctrl.order,
					isYoutubeUrl: ctrl.isYoutubeUrl,
					occupationList: ctrl.occupationList.length > 0 ? ctrl.occupationList : null,
					performanceList: ctrl.performanceList.length > 0 ? ctrl.performanceList : null,
					pageNumber: ctrl.page.number - 1,
					pageSize: ctrl.page.size,
					belong: ctrl.belong,
				}, function (data) {
					ctrl.page = data;
					ctrl.page.number++;
					ctrl.searchReview = false;
					ctrl.searchAge = false;
					ctrl.searchHeight = false;
					ctrl.searchGender = false;
					ctrl.refineShow = false;
                    ctrl.searchProduction = false;
					if(ctrl.searchParam.minHeight == 0){
						ctrl.searchParam.minHeight = null;
					}
					if(ctrl.searchParam.maxHeight == 0){
						ctrl.searchParam.maxHeight = null;
					}
					if(ctrl.searchParam.minAge == 0){
						ctrl.searchParam.minAge = null;
					}
					if(ctrl.searchParam.maxAge == 0){
						ctrl.searchParam.maxAge = null;
					}
                    if(ctrl.searchParam.minReferencePrice == 0){
                        ctrl.searchParam.minReferencePrice = null;
                    }
                    if(ctrl.searchParam.maxReferencePrice == 0){
                        ctrl.searchParam.maxReferencePrice = null;
					}
					ctrl.useSearchValue = [];
					ctrl.searchCondition();
					ctrl.currentPrefectureSearchValue = [];
					ctrl.bornPrefectureSearchValue = [];
					ctrl.genreSearchValue = [];
					ctrl.showSearchValue();
					$location.path('/client/cast/search').search(encodeQuery);
				}, function (err) {
					errorHandler.handle(err);
				});
			};

            // 配列をエンコードする
  		    ctrl.encodeQueryData = function (data){
  			  let encodeQueryList = [];
  			  for (let d in data) {
  			    if(data[d] != null && data[d] != "") {
  				encodeQueryList.push(encodeURIComponent(d) + '=' + encodeURIComponent(data[d]));
  			    }
  			  }
  			  return encodeQueryList.join('&');
  		    }

			ctrl.openModalSearch = function () {
				buttonSearchSp.style.display = "block";
				modalSearchSp.style.display = "block";
			}

			ctrl.openModalGenreSearch = function () {
				buttonSearchGenreSp.style.display = "block";
				modalSearchGenreSp.style.display = "block";
			}

			ctrl.closeModalSearch = function () {
				buttonSearchSp.style.display = "none";
				buttonSearchGenreSp.style.display = "none";
				modalSearchSp.style.display = "none";
				modalSearchGenreSp.style.display = "none";
			}
  		  
			//【UIリニューアル】
			//生年月日から年齢計算
			ctrl.calculateAge = function (birthday) {
				if(birthday){
					var birth = birthday.split('-');
					var today = new Date();
					if ( parseInt(birth[1], 10) * 100 + parseInt(birth[2], 10) > (today.getMonth() + 1) * 100 + today.getDate() ) {
						return today.getFullYear() - parseInt(birth[0], 10) - 1 + '歳';
					}
					return today.getFullYear() - parseInt(birth[0], 10) + '歳';
				}else {
					return '未設定'
				}
			}

			//【UIリニューアル】
			//お気に入り追加ボタンクリック時
			ctrl.modelLikeClick = function (modelId) {
				var modelIds = [];
				modelIds.push(modelId);

				ctrl.addModelLike(modelIds,1);
			}

			//【UIリニューアル】
			//依頼するボタンクリック
			ctrl.offerClick = function (modelProfileCode) {
				$timeout(function() {
					$window.location.href = '/client/cast-offer?casts=' + modelProfileCode;
				},500);
			}

            //【UIリニューアル】
            //指名オファー作成画面に遷移
            ctrl.changeOfferCreatePage = function() {
                if(10 >= ctrl.checkBoxModelId.length){
                    var casts = ctrl.checkedProfileCode.join(',');
                    $timeout(function() {
                    	$window.location.href = '/client/cast-offer?casts=' + casts;
                    },500);
                }else{
                    bootstrapModal.alert('指名オファーを一度に送れる人数は最大10名までです。');
                }
            }

			//【UIリニューアル】
			//お気に入り更新
			ctrl.addModelLike = function (modelIds,statusValue) {
				modelLikeResource.update({
					modelIds: modelIds,
					status: statusValue
				}, function (data) {
					bootstrapModal.alert('お気に入りリストに登録しました').result.then(function () {});
				}, function (err) {
					errorHandler.handle(err);
				});
			}

			//【UIリニューアル】公開プロフィール表示
			ctrl.pageChange = function(path,profileCode){
				var domain = window.location.hostname;
				if(domain == "localhost")domain += ":8080";
				ctrl.castBijinProfile = window.location.protocol + "//" + domain + path + profileCode;
				$window.open(ctrl.castBijinProfile,"_blank");
			};

			//helpモーダルを生成
            ctrl.openHelpModal = function(){
                bootstrapModal.help('<img src="/images/model/client-icon.png" style="width:100%" alt=""/>',null,"アイコンの説明",0,0).result.then(function () {
                });
            }

			// 評価のclassを返す
            ctrl.getEvaluationClass = function(averageEvaluation) {
                var evaluation = parseInt(averageEvaluation) * 10;
                var rateString = ("00" + evaluation).substr(-2);
                return "rate" + rateString;
            }

            // 100円未満切り捨て
            ctrl.priceRoundDown = function(price) {
                return parseInt(price/100, 10) * 100;
            }

            // ジャンル種別を判定する
            ctrl.modelGenre = function(typeId) {
                typeId = parseInt(typeId, 10);
                if (typeId==2 || typeId==5) {
                    return true;
                } else {
                    return false;
                }
            }

			// フリーワード検索
            ctrl.submitWord = function() {
				ctrl.page.number = 1;
				var encodeQuery = ctrl.getURLParam();
				$location.path('/client/cast/search').search(encodeQuery);
				ctrl.modelSearch();
				ctrl.scrollTop();
			}

            // ページ変更
 		  	ctrl.changePagination = function() {
 			  ctrl.modelSearch();
 			  ctrl.scrollTop();
 			}

			// 最上部にスクロール
            ctrl.scrollTop = function() {
              var old = $location.hash();
              $location.hash("top");
              $anchorScroll();
              $location.hash(old);
			}

			// URLパラメーター取得
			ctrl.getURLParam = function() {
				var searchQueryArray = {
					"word" : ctrl.freeword, // 検索ワード
					"averageEvaluation" : ctrl.searchParam.evaluation, // 評価
					"minAge" : ctrl.searchParam.minAge, // 最小の年齢
					"maxAge" : ctrl.searchParam.maxAge, // 最大の年齢
					"minHeight" : ctrl.searchParam.minHeight, // 最小の高さ
					"maxHeight" : ctrl.searchParam.maxHeight, // 最大の高さ
					"minInstagramFollower" : ctrl.searchParam.minInstagramFollower,
					"maxInstagramFollower" : ctrl.searchParam.maxInstagramFollower,
					"minTwitterFollower" : ctrl.searchParam.minTwitterFollower,
					"maxTwitterFollower" : ctrl.searchParam.maxTwitterFollower,
					"minTiktokFollower" : ctrl.searchParam.minTiktokFollower,
					"maxTiktokFollower" : ctrl.searchParam.maxTiktokFollower,
					"minYoutubeFollower" : ctrl.searchParam.minYoutubeFollower,
					"maxYoutubeFollower" : ctrl.searchParam.maxYoutubeFollower,
					"gender" : ctrl.searchParam.gender, // 性別
					"isYoutubeUrl" : ctrl.isYoutubeUrl, // 動画有無
					"countryList" : ctrl.searchParam.countryList, // 最大の参考報酬
					"currentPrefectureId" : ctrl.searchParam.prefectureList, // 在住都道府県
					"occupation" : ctrl.searchParam.occupationList, // 職業
					"performance" : ctrl.searchParam.performanceList, // 活動経験
					"bornPrefectureId" : ctrl.searchParam.bornPrefectureList, // 出身都道府県
					"sortColumn" : ctrl.sort.column, // 並び替え項目
					"order" : ctrl.order, // 並び替え
					"typeId" : ctrl.selectedGenre, // キャストジャンル
					"tags" : ctrl.tags.length > 0 ? ctrl.tags : "", // タグID
					"search" : ctrl.searchType, // OR か AND
					"genreTagName" : ctrl.searchParam.tagList, // タグNAME
					"pageNumber" : ctrl.page.number - 1, // ページ
					"belong": ctrl.belong //所属
				}
				return ctrl.encodeQueryData(searchQueryArray);
			}

			ctrl.clickEvaluation = function(number) {
				ctrl.searchParam.evaluation = number;
			}

			//ネガティブタグが設定されているか
            ctrl.hasNegativeTag = function(cast) {
                for (var i = 0; i < cast.genretags.length; i++) {
                    if (cast.genretags[i].negativeFlag == 1) {
                        return true;
                    }
                }

                return false;
            }

            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            }

            ctrl.changeListUrlImageToIcon = function (cast) {
                return urlSmallService.changeListUrlImageToIcon(cast);
            }
		}
	]);
})();
