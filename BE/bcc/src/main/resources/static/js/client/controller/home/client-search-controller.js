(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.controller('ClientSearchController',["errorHandler", "$scope", "$rootScope", "$routeParams", "$window", "$modal","prefectureGroupeValue", "prefectureValue", "birthplaceValue", "countryValue", "genderValue", "homeSearchResource", "featureValue", "$timeout", "modelLikeResource", "bootstrapModal", "castGenreValue", "$location", "$anchorScroll", 'urlSmallService', "searchCastGenreValue", "searchCastGenreForSelectLabelValue",
      function(errorHandler, $scope, $rootScope, $routeParams, $window, $modal,prefectureGroupeValue, prefectureValue, birthplaceValue, countryValue, genderValue, homeSearchResource, featureValue, $timeout, modelLikeResource, bootstrapModal, castGenreValue, $location, $anchorScroll, urlSmallService, searchCastGenreValue, searchCastGenreForSelectLabelValue){
          var ctrl = this;

          const instagramUseSearchText = 'Instagramフォロワー数';
          const twitterUseSearchText = 'Twitterフォロワー数';
          const tiktokUseSearchText = 'Tiktokフォロワー数';
          const youtubeUseSearchText = 'Youtubeチャンネル登録者数';

          ctrl.genreTagsByRecommendTag = [];
          ctrl.genreTagsBySubdomain = [];
          ctrl.tagsId = [];
          ctrl.prefectureGroupeValue = prefectureGroupeValue;
          ctrl.prefectureValue = prefectureValue;
          ctrl.birthplaceValue = birthplaceValue;
          ctrl.countryValue = countryValue;
          ctrl.genderValue = genderValue;
          ctrl.useSearchValue = [];
          ctrl.currentPrefectureSearchValue = [];
          ctrl.bornPrefectureSearchValue = [];
          ctrl.genreSearchValue = [];
          ctrl.features = featureValue;
          ctrl.jpString = 'JP';
          ctrl.searchCastGenreValue = searchCastGenreValue;
          ctrl.searchCastGenreLabelValue = searchCastGenreForSelectLabelValue;
          ctrl.tags = [];
          ctrl.searchType = null;
          var buttonSearchSp = document.getElementById("button_search_sp");
          var modalSearchSp = document.getElementById('modal_search_sp');
          var buttonSearchGenreSp = document.getElementById("button_search_genre_sp");
          var modalSearchGenreSp = document.getElementById('modal_search_genre_sp');

          ctrl.searchAgeText = '年齢';
          ctrl.searchHeight = false;
          ctrl.searchHeightText = '身長'
          ctrl.searchGender = false;
          ctrl.searchGenderText = '性別';
          ctrl.refineShow = false;

        //性別絞り混み用の配列
          ctrl.genderList = [];

          ctrl.searchParam = {
              minAge: null,
              maxAge: null,
              minHeight: null,
              maxHeight: null,
              gender: [''],
              regionIds: [0],
              keyword: null,
              minInstagramFollower: null,
              maxInstagramFollower: null,
              minTwitterFollower: null,
              maxTwitterFollower: null,
              minTiktokFollower: null,
              maxTiktokFollower: null,
              minYoutubeFollower: null,
              maxYoutubeFollower: null
          }

          ctrl.sort = {column : 'priority'}

          ctrl.order = "desc";

          ctrl.checkPageContentLessThanFive = false;
          ctrl.isAlliancePage = false;
          ctrl.isAllianceUserLogin = false;

          // 初期処理
          ctrl.init = function () {
            if(ctrl.genderList == null) ctrl.genderList = [];
            if(ctrl.searchParam.regionIds == null) ctrl.searchParam.regionIds = [0];
            
            ctrl.initCheckBoxGender(); // 性別を選択
            ctrl.checkSearchColumn(); // カラムチェック

            if(ctrl.searchParam.minAge === 0) ctrl.searchParam.minAge = null;
            if(ctrl.searchParam.maxAge === 0) ctrl.searchParam.maxAge = null;
            if(ctrl.searchParam.minHeight === 0) ctrl.searchParam.minHeight = null;
            if(ctrl.searchParam.maxHeight === 0) ctrl.searchParam.maxHeight = null;
            if(ctrl.searchParam.minInstagramFollower === 0) ctrl.searchParam.minInstagramFollower = null;
            if(ctrl.searchParam.maxInstagramFollower === 0) ctrl.searchParam.maxInstagramFollower = null;
            if(ctrl.searchParam.minTwitterFollower === 0) ctrl.searchParam.minTwitterFollower = null;
            if(ctrl.searchParam.maxTwitterFollower === 0) ctrl.searchParam.maxTwitterFollower = null;
            if(ctrl.searchParam.minTiktokFollower === 0) ctrl.searchParam.minTiktokFollower = null;
            if(ctrl.searchParam.maxTiktokFollower === 0) ctrl.searchParam.maxTiktokFollower = null;
            if(ctrl.searchParam.minYoutubeFollower === 0) ctrl.searchParam.minYoutubeFollower = null;
            if(ctrl.searchParam.maxYoutubeFollower === 0) ctrl.searchParam.maxYoutubeFollower = null;
            ctrl.searchCondition();
            ctrl.showSearchValue();
            if (ctrl.page.content.length < 5 && ctrl.isAlliancePage && !ctrl.isAllianceUserLogin) {
                ctrl.checkPageContentLessThanFive = true;
            }
            ctrl.page.number++;         
          }

          ctrl.searchCondition = function () {
              // keyword
              if (ctrl.searchParam.keyword) {
                  ctrl.useSearchValue.push(ctrl.searchParam.keyword);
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
              ctrl.searchParam.keyword = null;
              ctrl.tags = []; // reset tag list
              ctrl.tags.push(tagId);
              ctrl.search();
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

          //チェックボックスクリック時
          ctrl.clickCheckBox = function(checkBoxValueList, value){
              if(checkBoxValueList.indexOf(value) >= 0){
                  checkBoxValueList.splice(checkBoxValueList.indexOf(value), 1)
              }else{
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
          
          ctrl.checkSearchColumn = function () {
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
              // ソート対象
              if(ctrl.sort.column == null)ctrl.sort.column = "priority";
              // 順序
              if(ctrl.order == null)ctrl.order = "desc";

              if (ctrl.prefectureList.length === 0) {
                  ctrl.searchParam.prefectureList = "";
              } else {
                  ctrl.searchParam.prefectureList = ctrl.prefectureList;
              }

              if (ctrl.bornPrefectureList.length === 0) {
                  ctrl.searchParam.bornPrefectureList = "";
              } else {
                  ctrl.searchParam.bornPrefectureList = ctrl.bornPrefectureList;
              }
          }

          // 並べ替え
          ctrl.sortSearch = function(order) {
              if(order)ctrl.order = order;
              // あいうえお順の場合
              if (ctrl.sort.column == 'name') {
                ctrl.order = 'asc'; // 昇順
              }
              ctrl.checkSearchColumn();
              ctrl.page.number = 1;
              ctrl.load();
          };
        
          // ページ変換
          // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
          ctrl.load = function () {
              if (ctrl.countryList.length === 0) {
                  ctrl.countryList = [];
              }

              //キーワード検索フォームに値が入力されているか判定
              if(ctrl.searchParam.keyword == "")ctrl.searchParam.keyword = null;

              var searchQueryArray = {
                "keyword" : ctrl.searchParam.keyword, // 検索ワード
                "minAge" : ctrl.searchParam.minAge, // 最小の年齢
                "maxAge" : ctrl.searchParam.maxAge, // 私大の年齢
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
                "countryList" : ctrl.countryList, // 最大の参考報酬
                "currentPrefectureId": ctrl.searchParam.prefectureList, // 在住都道府県
                "bornPrefectureId" : ctrl.searchParam.bornPrefectureList, // 出身都道府県
                "tags": ctrl.tags.length > 0 ? ctrl.tags : "", // タグID
                "regectTag": ctrl.regectTag != null ? ctrl.regectTag : null,
                "search": ctrl.searchType, // OR か AND
                "sortColumn" : ctrl.sort.column, // 並び替え項目
                //"regionIds" : ctrl.searchParam.regionIds, // 都道府県
                "order" : ctrl.order, // 並び替え
                "number" : ctrl.page.number -1 // ページ
              }
             
              var encodeQuery = ctrl.encodeQueryData(searchQueryArray);

              ctrl.modelSearchParam = {
                  pageNumber: ctrl.page.number - 1,
                  pageSize: ctrl.page.size,
                  regionIdList : ctrl.searchParam.regionIds,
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
                  currentPrefectureList: ctrl.searchParam.prefectureList === '' ? null : ctrl.searchParam.prefectureList,
                  bornPrefectureList: ctrl.searchParam.bornPrefectureList === '' ? null : ctrl.searchParam.bornPrefectureList,
                  keyword: ctrl.searchParam.keyword,
                  searchType: ctrl.searchType,
                  tags: ctrl.tags.length > 0 ? ctrl.tags : null,
                  sortColumn: ctrl.sort.column,
                  order: ctrl.order,
                  regectTag: ctrl.regectTag != null ? ctrl.regectTag : null,
              };

              homeSearchResource.getPage({
                  modelSearchParam: ctrl.modelSearchParam,
            }, function (data) {
                  ctrl.page = data;
                  ctrl.page.number++;
                  ctrl.searchAge = false;
                  ctrl.searchHeight = false;
                  ctrl.searchGender = false;
                  ctrl.useSearchValue = [];
                  ctrl.searchCondition();
                  ctrl.currentPrefectureSearchValue = [];
                  ctrl.bornPrefectureSearchValue = [];
                  ctrl.genreSearchValue = [];
                  if (ctrl.page.content.length < 5 && ctrl.isAlliancePage && !ctrl.isAllianceUserLogin) {
                      ctrl.checkPageContentLessThanFive = true;
                  }
                  ctrl.showSearchValue();
                  $location.path('/client/home/search').search(encodeQuery);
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
          };

          // 絞り込み検索時設定
          ctrl.search = function () {
              ctrl.checkSearchColumn();
              ctrl.useSearchValue = [];
              ctrl.page.number = 1;
              ctrl.load();
              ctrl.closeModalSearch();
          };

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

          // キーワード検索時設定
          ctrl.keywordSearch = function () {
              ctrl.useSearchValue = [];
              ctrl.searchParam.regionIdList = [0];
              ctrl.page.number = 1;
              ctrl.load();
          }
          
          ctrl.clear = function(){
              ctrl.searchParam.minAge = null;
              ctrl.searchParam.maxAge = null;
              ctrl.searchParam.minHeight = null;
              ctrl.searchParam.maxHeight = null;
              ctrl.genderList = [];
              ctrl.searchParam.minInstagramFollower = null,
              ctrl.searchParam.maxInstagramFollower = null,
              ctrl.searchParam.minTwitterFollower = null,
              ctrl.searchParam.maxTwitterFollower = null,
              ctrl.searchParam.minTiktokFollower = null,
              ctrl.searchParam.maxTiktokFollower = null,
              ctrl.searchParam.minYoutubeFollower = null,
              ctrl.searchParam.maxYoutubeFollower = null
          }
          
          /**
           * 依頼するボタン
           */
          ctrl.offerClick = function (modelProfileCode, role) {
              if (!role) {
            	  $timeout(function() {
                      $window.location.pathname = '/client/login-form';
                  },500);
              } else {
            	  $timeout(function() {
            		  $window.location.href = '/client/cast-offer?casts=' + modelProfileCode;
            	  },500);
              }
          }

          /**
           * リストに追加ボタン
           */
          ctrl.modelLikeClick = function (modelId, role) {
        	  if (!role) {
        		  $timeout(function() {
                      $window.location.pathname = '/client/login-form';
                  },500);
        	  } else {
                  var modelIds = [];
                  modelIds.push(modelId);

                  ctrl.addModelLike(modelIds,1);
          }
          }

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

          ctrl.openPage = function (path) {
              $window.open(path,"_blank");
          }

          // ログインモーダル 
          ctrl.loginModal = function() {
              $modal.open({
                  templateUrl: 'login_modal',
                  controller: 'LoginModalController as ctrl',
                  size: 'lg'
              })
          }

          //【UIリニューアル】公開プロフィール表示
          ctrl.pageChange = function (path, profileCode) {
              ctrl.castBijinProfile = path + profileCode;
              $window.open(ctrl.castBijinProfile, "_blank");
          };
          
          // ページ変更
          ctrl.changePagination = function() {
            ctrl.load();
            ctrl.scrollTop();
          }
          
          // 最上部にスクロール
          ctrl.scrollTop = function() {
            var old = $location.hash();
            $location.hash("top");
            $anchorScroll();
            $location.hash(old);
          }

          ctrl.changeUrlImageToIcon = function (url) {
              return urlSmallService.changeUrlImageToIcon(url);
          }

          // 検索条件モーダル（SP） 
          ctrl.searchConditionsModal = function() {
              $modal.open({
                  templateUrl: 'search_conditions_modal',
                  controller: 'SearchConditionsModalController as ctrl',
                  size: 'lg'
              })
          }
          

      }
  ]);
})();
