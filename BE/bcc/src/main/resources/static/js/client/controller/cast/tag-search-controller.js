(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('TagSearchController', ['$scope', '$window', '$rootScope', '$timeout', 'searchCastGenreValue', 'modelSearchResource', 'urlSmallService', 'countryValue',
        function($scope, $window, $rootScope, $timeout, searchCastGenreValue, modelSearchResource, urlSmallService, countryValue) {
            var ctrl = this;
            var searchParams = [];

            /**
             * 検索のジャンル
             */
            ctrl.searchCastGenre = searchCastGenreValue;

            ctrl.all = {};
            ctrl.tagIds = [];
            ctrl.countryValue = countryValue;

			ctrl.searchParam = {
                minHeight : null,
                maxHeight : null,
                minAge : null,
                maxAge : null,
                evaluation : 0,
                gender : null,
                production: null
            };

            ctrl.evaluation = 0;
            //性別絞り混み用の配列
            ctrl.genderList = [];
			//モデル_在住都道府県用の配列
			ctrl.prefectureList = [];
			//モデル_職業用の配列
			ctrl.occupationList = [];
			//モデル_活動経験用の配列
			ctrl.performanceList = [];
			//モデル_出身都道府県用の配列
            ctrl.bornPrefectureList = [];            
            
            ctrl.hintForId = {
                num : /^[0-9０-９]*$/,
                place : "部分一致"
            };

            /**
             * ページ読み込み時
             */
            ctrl.init = function(recommendModels,genretagNames) {
                Object.keys(ctrl.searchCastGenre).forEach(function(genreId) {
                    ctrl.all[genreId] = false;
                });

                // 検索方法（デフォルトはOR検索）
                ctrl.searchType = 1;

                // 検索結果数
                ctrl.total = 0;

                // 検索条件のラベル：初期値
                ctrl.searchReviewText = '評価';
                ctrl.searchAgeText = '年齢';
                ctrl.searchHeightText = '身長';
                ctrl.searchGenderText = '性別';
                ctrl.searchProductionText = '所属';
                               
                // sp用open
                ctrl.openList = {};
                Object.keys(searchCastGenreValue).forEach(function(key) {
                    ctrl.openList[key] = false;
                });

                ctrl.recommendModel = recommendModels;
                ctrl.genretagNames =genretagNames;

                ctrl.selectInProduction = false;
                ctrl.selectNotInProduction = false;
            }

            ctrl.toggle = function(genreId) {
                ctrl.openList[genreId] = !ctrl.openList[genreId];
            }

            /**
             * ALLクリック時の挙動
             * @param genreId
             */
            ctrl.clickAll = function(genreId) {
                let tags = ctrl.searchCastGenre[genreId].hasGenre;
                if (ctrl.all[genreId]) {
                    // 既にallフラグが立ってる場合は、全てのタグを排除してフラグを折る
                    tags.forEach(tag => {
                        let index = ctrl.tagIds.indexOf(tag.id);
                        ctrl.tagIds.splice(index, 1);
                    });
                } else {
                    // allフラグがたっていない場合は入れ込む
                    tags.forEach(tag => {
                        let index = ctrl.tagIds.indexOf(tag.id);
                        if (index < 0) {
                            ctrl.tagIds.push(tag.id);
                        }
                    });
                }
                ctrl.all[genreId] = !ctrl.all[genreId];

                // 件数出す為にバックエンドへリクエスト
                if (ctrl.tagIds.length > 0) {
                    ctrl.searchModelsByTag();
                } else {
                    ctrl.total = 0;
                }
            }

            /**
             * タグをクリック
             * @param tagId
             */
            ctrl.clickTag = function(genreId, tagId) {
                let index = ctrl.tagIds.indexOf(tagId);
                if (index >= 0) {
                    ctrl.tagIds.splice(index, 1);
                } else {
                    ctrl.tagIds.push(tagId);
                }

                // ジャンルallを満たしているか
                let all = true;
                let tags = ctrl.searchCastGenre[genreId].hasGenre;
                tags.forEach(tag => {
                    let i = ctrl.tagIds.indexOf(tag.id);
                    if (i < 0) {
                        all = false;
                    }
                });
                ctrl.all[genreId] = all;

                // 件数出す為にバックエンドへリクエスト
                if (ctrl.tagIds.length > 0) {
                    ctrl.searchModelsByTag();
                } else {
                    ctrl.total = 0;
                }

            }
             /**
             * タグをクリック
             * @param tagId
             */
            ctrl.clickOnlyTag = function(tagId) {
                let index = ctrl.tagIds.indexOf(tagId);
                if (index >= 0) {
                    ctrl.tagIds.splice(index, 1);
                } else {
                    ctrl.tagIds.push(tagId);
                }

                // 件数出す為にバックエンドへリクエスト
                if (ctrl.tagIds.length > 0) {
                    ctrl.searchModelsByTag();
                } else {
                    ctrl.total = 0;
                }

            }

            /**
             * 検索方法を変更した場合にも検索をリクエスト
             *
             * @param searchType
             */
            ctrl.selectSearchType = function() {
                // 件数出す為にバックエンドへリクエスト
                if (ctrl.tagIds.length > 0) {
                    ctrl.searchModelsByTag();
                } else {
                    ctrl.total = 0;
                }
            }

            /**
             * リクエスト
             */
            ctrl.searchModelsByTag = function () {

                modelSearchResource.getPage({
                    pageNumber: 0,
                    pageSize: 2,
                    typeId: 0,
                    word: "",
                    minHeight: 0,
                    maxHeight: 0,
                    minAge: 0,
                    maxAge: 0,
                    averageEvaluation: 0,
                    appointments: 0,
                    isYoutubeUrl: false,
                    currentPrefectureId: "",
                    occupation: "",
                    performance: "",
                    bornPrefectureId: "",
                    genreTagName: "",
                    sortColumn: 'priority',
                    order: "desc",
                    gender: "",
                    referencePrice: "",
                    minReferencePrice: 0,
                    maxReferencePrice: 0,
                    searchType: ctrl.searchType,
                    tags: ctrl.tagIds.length > 0 ? ctrl.tagIds : "",
                    production: ctrl.getSearchQueryProduction()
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
            ctrl.searchByTags = function() {

                // パラメーター化
                var param = '';
                ctrl.tagIds.forEach(function(tagId) {
                    param += '&tags=' + tagId;
                });
                var requestUri = '/client/cast/search?search=' + encodeURI(ctrl.searchType) + param;
                $window.location.href = requestUri;
            }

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

			// フリーワード検索
            ctrl.submitWord = function() {
                ctrl.setSearchRefine();
				var encodeQuery = ctrl.getURLParam();
                $window.location.href = '/client/cast/search?' + encodeQuery;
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
					"gender" : ctrl.searchParam.gender, // 性別
					"inProduction" : ctrl.getSearchQueryProduction() == null ? null : ctrl.getSearchQueryProduction().toString(), // inProduction true or false
					"isYoutubeUrl" : ctrl.isYoutubeUrl, // 動画有無
					"countryList": ctrl.countryList,
					"referencePrice" : ctrl.referencePrice, // 参考報酬
					"minReferencePrice" : ctrl.searchParam.minReferencePrice, // 最小の参考報酬
					"maxReferencePrice" : ctrl.searchParam.maxReferencePrice, // 最大の参考報酬
					"currentPrefectureId" : ctrl.searchParam.prefectureList, // 在住都道府県
					"occupation" : ctrl.searchParam.occupationList, // 職業
					"performance" : ctrl.searchParam.performanceList, // 活動経験
					"bornPrefectureId" : ctrl.searchParam.bornPrefectureList, // 出身都道府県
					"sortColumn" : null, // 並び替え項目
					"order" : null, // 並び替え
					"typeId" : null, // キャストジャンル
					"tags" : null, // タグID
					"search" : null, // OR か AND
					"genreTagName" : null, // タグNAME
					"appointments" : null, // 起用実績
					"pageNumber" : null // ページ
				}
				return ctrl.encodeQueryData(searchQueryArray);
            }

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

			// 条件が設定されていたならチェックボックスにチェックをつける
			ctrl.setCheckBox = function (list, map) {				
				if(list != null) { 
					for(let key of list) {
						$('#' + map[key]).prop('checked', true);
					}
				}
            }

            //評価：「適用」押下時
            ctrl.setSearchReview = function(){

			    //評価
                if (ctrl.evaluation > 0) {
                    ctrl.searchReviewText = '★' + ctrl.evaluation + '〜';
                    ctrl.searchReviewFlg = true;
                    ctrl.searchParam.evaluation = ctrl.evaluation;
                } else {
                    ctrl.searchParam.evaluation = 0;
                    ctrl.searchReviewText = '評価';
                    ctrl.searchReviewFlg = false;
                }
                ctrl.searchReview = false;
            }

            //年齢：「適用」押下時
            ctrl.setSearchAge = function(){

                if (ctrl.minAge > 0 || ctrl.maxAge > 0) {
                    var text = '〜';
                    if (ctrl.minAge > 0) {
                        text = ctrl.minAge + '歳' + text;
                        ctrl.searchParam.minAge = ctrl.minAge;
                    }
                    if (ctrl.maxAge > 0) {
                        text = text + ctrl.maxAge + '歳';
                        ctrl.searchParam.maxAge = ctrl.maxAge;
                    }
                    ctrl.searchAgeText = text;
                    ctrl.searchAgeFlg = true;
                } else {
                    ctrl.searchAgeText = '年齢';
                    ctrl.searchAgeFlg = false;
                }
                if(ctrl.minAge == null || ctrl.minAge == ""){
                    ctrl.searchParam.minAge = 0;
                }
                if(ctrl.maxAge == null || ctrl.maxAge == ""){
                    ctrl.searchParam.maxAge = 0;
                }
                ctrl.searchAge = false;
            }

            //身長：「適用」押下時
            ctrl.setSearchHeight = function(){

                if (ctrl.minHeight > 0 || ctrl.maxHeight > 0) {
                    var text = '〜';
                    if (ctrl.minHeight > 0) {
                        text = ctrl.minHeight + 'cm' + text;
                        ctrl.searchParam.minHeight = ctrl.minHeight;
                    }
                    if (ctrl.maxHeight > 0) {
                        text = text + ctrl.maxHeight + 'cm';
                        ctrl.searchParam.maxHeight = ctrl.maxHeight;
                    }
                    ctrl.searchHeightText = text;
                    ctrl.searchHeightFlg = true;
                } else {
                    ctrl.searchHeightText = '身長';
                    ctrl.searchHeightFlg = false;
                }
                if(ctrl.minHeight == null || ctrl.minHeight == ""){
                    ctrl.searchParam.minHeight = 0;
                }
                if(ctrl.maxHeight == null || ctrl.maxHeight == ""){
                    ctrl.searchParam.maxHeight = 0;
                }
                ctrl.searchHeight = false;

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

            //性別：「適用」押下時
            ctrl.setSearchGender = function(){
                //性別
                if(ctrl.genderList == null || ctrl.genderList.length <= 0){
                    ctrl.searchParam.gender = "";
                    ctrl.searchGenderText = '性別';
                    ctrl.searchGenderFlg = false;
                }else{
                    ctrl.searchParam.gender = ctrl.genderList.concat();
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
                    ctrl.searchGenderFlg = true;
                }

                ctrl.searchGender = false;
            }

            // Production: When pressing "Apply"
            ctrl.setSearchProduction = function () {
                ctrl.searchProductionText = ctrl.getProductionText();
                ctrl.searchProductionFlg = ctrl.getProductionFlg();
                ctrl.searchProduction = false;
            }

            // return text for searchProductionText
            ctrl.getProductionText = function () {
                if (ctrl.selectInProduction) {
                    return  "事務所所属";
                } else if (ctrl.selectNotInProduction) {
                    return  "フリーランス";
                } else {
                    return  "所属";
                }
            }

            // return data for searchProductionFlg
            ctrl.getProductionFlg = function () {
                return ctrl.selectInProduction || ctrl.selectNotInProduction;
            }

            ctrl.getSearchQueryProduction = function () {
                if (ctrl.selectInProduction || ctrl.selectNotInProduction) {
                    return ctrl.selectInProduction ? true : false;
                }
                return null;
            }
            
			//【UIリニューアル】さらに絞り込む表示
            ctrl.openRefineList = function() {
                ctrl.refineShow = !ctrl.refineShow;
            }    

	        //絞り込み検索チェックボックスクリック時
			ctrl.clickCheckBoxSearch = function (checkBoxValueList, value) {
				if (checkBoxValueList.indexOf(value) >= 0) {
					checkBoxValueList.splice(checkBoxValueList.indexOf(value), 1)
				} else {
					checkBoxValueList.push(value);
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

            // さらに絞り込む：「検索」押下時
			ctrl.setSearchRefine = function () {
                
                // 動画有無
				if(ctrl.isYoutubeUrl == null)ctrl.isYoutubeUrl = false;
                // 在住都道府県
				if(ctrl.prefectureList.length == 0){
					ctrl.searchParam.prefectureList = "";
				}else{
					ctrl.searchParam.prefectureList = ctrl.prefectureList;
				}
                // 職業
				if(ctrl.occupationList.length == 0){
					ctrl.searchParam.occupationList = "";
				}else{
					ctrl.searchParam.occupationList = ctrl.occupationList;
				}
                // 活動経験
				if(ctrl.performanceList.length == 0){
					ctrl.searchParam.performanceList = "";
				}else{
					ctrl.searchParam.performanceList = ctrl.performanceList;
				}
                // 出身都道府県
				if(ctrl.bornPrefectureList.length == 0){
					ctrl.searchParam.bornPrefectureList = "";
				}else{
					ctrl.searchParam.bornPrefectureList = ctrl.bornPrefectureList;
				}
				if (ctrl.selectedGenre == null) ctrl.selectedGenre = 0;
                //オファー参考価格
                if (ctrl.referencePrice == null) ctrl.referencePrice = "";
                if (ctrl.searchParam.minReferencePrice == null || ctrl.searchParam.minReferencePrice == ""){
                    ctrl.searchParam.minReferencePrice = 0;
                }
                if (ctrl.searchParam.maxReferencePrice == null || ctrl.searchParam.maxReferencePrice == ""){
                    ctrl.searchParam.maxReferencePrice = 0;
                }
            }

			ctrl.clickEvaluation = function(number) {
				ctrl.evaluation = number;
			};

            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            };
        }
    ]);
})();
