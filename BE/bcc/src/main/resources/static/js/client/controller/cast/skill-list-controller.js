(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('SkillListController', ['errorHandler', '$window', '$rootScope', 'googleConversionConfig','modelLikeResource', 'bootstrapModal', '$timeout', 'breakpointValue', 'castGenreValue', 'urlSmallService',
		function(errorHandler, $window, $rootScope, googleConversionConfig, modelLikeResource, bootstrapModal, $timeout, breakpointValue, castGenreValue, urlSmallService) {

			var ctrl = this;

            /**
			 * 初期化
             * @param page
             * @param selectedGenre
             * @param word
             */
			ctrl.init = function(page, selectedGenre, freeword, sort, order, models) {
				ctrl.page = page;
                ctrl.changeListUrlImageToIcon( ctrl.page.content );
				ctrl.page.number++;
				ctrl.selectedGenre = selectedGenre;

                //選択中モデル用の配列
                ctrl.checkBoxModelId = [];
                ctrl.checkBoxModelImage = {};
                ctrl.checkedProfileCode = [];

				ctrl.freeword = (freeword !== null) ? freeword : '';

				ctrl.sort = sort;
				ctrl.order = order;

				ctrl.sortColumn = 'priority';
				ctrl.listForm = 0;

				// デバイス判断
                var windowWidth = window.innerWidth;
                ctrl.device = (windowWidth > breakpointValue.pc) ? 'pc' : 'sp';

                if (ctrl.device == 'sp') {
                    ctrl.listForm = 1;
				}
				
				if (models != null && Object.keys(models).length > 0) {
					ctrl.checkBoxChecked = Object.keys(models).length;
					ctrl.castChecked = true;

					Object.keys(models).forEach(function(key){
						ctrl.checkBoxModelId.push(models[key].userId);
						ctrl.checkBoxModelImage[models[key].userId] = models[key].bmsImageHash1;
						ctrl.checkedProfileCode.push(models[key].profileCode);
					});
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

            ctrl.isSearchReference = function(selectedGenre) {
                if (selectedGenre==null) {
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

            /**
             * フリーワードによるスキル検索
             * @param word
             */
            ctrl.searchByWord = function(word) {
				var baseUrl = '/client/cast/skill_list';

                if (word === undefined) { word = ''; }
				ctrl.freeword = word;

				var url = baseUrl + '?word=' + ctrl.freeword;

				if (ctrl.checkedProfileCode.length > 0) {
					var casts = ctrl.checkedProfileCode.join(',');
					url += '&casts=' + casts;
				}
				
                $window.location.href = url;
            }

            /**
			 * ページング
			 *
             * @param page
             * @param size
             */
            ctrl.search = function() {

                // word検索がデフォルト
                var path = '/client/cast/skill_list';
                path += '?word=' + (ctrl.freeword ? ctrl.freeword : '');

                // ジャンルが設定されていた場合は上書き
                if (ctrl.selectedGenre) {
                    path = '/client/cast/skill_list_by_genre_id';
                    path += '?genreId=' + ctrl.selectedGenre;
				}

				// sortに沿ったorderを取得
                ctrl.order = ctrl.getOrder(ctrl.sort);

                path += '&p=' + ctrl.page.number;
                path += '&s=' + ctrl.page.size;
                path += '&sort=' + ctrl.sort;
				path += '&order=' + ctrl.order;
				
				if (ctrl.checkedProfileCode.length > 0) {
					var casts = ctrl.checkedProfileCode.join(',');
					path += '&casts=' + casts;
				}

                $window.location.href = path;
			}

            /**
			 * sortによってorderを変更
			 *
             * @param sort
             * @returns {string}
             */
            ctrl.getOrder = function(sort) {

            	var order = 'desc';

                if (sort === 'name') {
                    order = 'asc';
                } else if (sort === 'created') {
                	order = 'desc';
				} else {
                	order = 'desc';
				}

				return order;
            }

            ctrl.changeListUrlImageToIcon = function (cast) {
                return urlSmallService.changeListUrlImageToIcon(cast);
            }

		}



	]);
})();
