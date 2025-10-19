(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('castConfirmController',
        ['$scope', '$modal', '$window', '$timeout', 'modelLikeResource', 'modelLikeDeleteResource', 'bootstrapModal', 'prefectureValue', 'breakpointValue', 'castGenreValue', 'searchCastGenreValue', "$location", "$anchorScroll", 'urlSmallService', 'countryValue',
        function($scope, $modal, $window, $timeout, modelLikeResource, modelLikeDeleteResource, bootstrapModal, prefectureValue, breakpointValue, castGenreValue, searchCastGenreValue, $location, $anchorScroll, urlSmallService, countryValue) {
            var ctrl = this;
            ctrl.countryValue = countryValue;

            /**
             * 検索のジャンル
             */
            ctrl.searchCastGenre = searchCastGenreValue;

            //【UIリニューアル】init
            ctrl.init = function(page, searchType) {
                ctrl.page = page;
                ctrl.listForm = 0;
                ctrl.sortColumn = "newest";

                ctrl.searchType = searchType;

                // デバイス判断
                var windowWidth = window.innerWidth;
                ctrl.device = (windowWidth > breakpointValue.pc) ? 'pc' : 'sp';

                if (ctrl.device == 'sp') {
                    ctrl.listForm = 1;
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

            //【UIリニューアル】
            //選択中モデル用の配列
            ctrl.checkBoxModelId = [];
            ctrl.checkBoxModelImage = {};
            ctrl.checkedProfileCode = [];
            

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

            //【UIリニューアル】list ⇔ glid 変換
            ctrl.changeCastListForm = function(form) {
                ctrl.listForm = form;
            }

            //【UIリニューアル】
            //生年月日を使用した年齢計算
            ctrl.calculateAge = function (birthday) {
                if(birthday){
                    var birth = birthday.split('-');
                    var today = new Date();
                    if ( parseInt(birth[1], 10) * 100 + parseInt(birth[2], 10) > (today.getMonth() + 1) * 100 + today.getDate() ) {
                        return today.getFullYear() - parseInt(birth[0], 10) - 1 + '歳';
                    }
                    return today.getFullYear() - parseInt(birth[0], 10) + '歳';
                }else {
                    return '未設定';
                }
            }

            //【UIリニューアル】
            // 都道府県データ取得・格納
            ctrl.prefectureValue = prefectureValue;
            //【UIリニューアル】
            //都道府県表示用
            ctrl.getprefecture = function (PrefecturesId) {
                    var value;
                    if (PrefecturesId == 0){
                            value = '--'
                    }else{
                            value = ctrl.prefectureValue[PrefecturesId];
                    }
                    return value;
            }


            //画面遷移
            ctrl.changePage = function (path) {
                    $window.location.pathname = path;
            };

            //【UIリニューアル】
            //お気に入り消去
            ctrl.modelLikeDeleteClick = function (modelId) {
                    var modelIds = [];
                    modelIds.push(modelId);

                    ctrl.addModelLike(modelIds,0);
            }

            ctrl.addModelLike = function (modelIds,statusValue) {
                    modelLikeDeleteResource.likeDelete({
                            modelIds: modelIds,
                            status: statusValue
                    }, function (data) {
                                bootstrapModal.alert('お気に入りリストから削除しました').result.then(function () {
                                $window.location.reload();
                                });
                    }, function (err) {
                                errorHandler.handle(err);
                    });
            }


            // 並び替え時設定
            ctrl.sort = function (value,order) {
                ctrl.page.number = 1;
                ctrl.sort.column = value;
                ctrl.sort.order = order;
                if (value == 'name' || value == 'response') {
                    ctrl.sort.order = 'asc';
                }
                ctrl.load();
            }

            // 並び替えの処理
            ctrl.load = function(){
                modelLikeResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    searchColumn: ctrl.sort.column,
                    order: ctrl.sort.order
                    }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                    }, function (err) {
                    errorHandler.handle(err);
                    });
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
            
            ctrl.checkBoxSize = function(){
                if(ctrl.checkBoxModelId.length > 5){
                    return false;
                }else{
                    return true;
                }
                
            }

            ctrl.openProfilePage = function(path,profileCode){
                var domain = window.location.hostname;
                if(domain == "localhost")domain += ":8080";
                ctrl.castBijinProfile = window.location.protocol + "//" + domain + path + profileCode;
                $window.open(ctrl.castBijinProfile,"_blank");
            };

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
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

            /**
             * タグ検索
             */
            ctrl.searchByTags = function(id) {

                let category = ctrl.searchCastGenre[id];

                // パラメーター化
                let param = '';
                category.hasGenre.forEach(tag => {
                    param += '&tags=' + tag.id;
                });
                let requestUri = '/client/cast/search?search=' + encodeURI(ctrl.searchType) + param;
                $window.location.href = requestUri;
            }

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

            //ネガティブタグが設定されているか
            ctrl.hasNegativeTag = function(cast) {
                for (var i = 0; i < cast.genretags.length; i++) {
                    if (cast.genretags[i].negativeFlag == 1) {
                        return true;
                    }
                }

                return false;
            };

            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url)
            };
        }
    ]);
})();
