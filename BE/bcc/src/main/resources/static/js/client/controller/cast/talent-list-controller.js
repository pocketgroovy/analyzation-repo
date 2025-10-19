(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('TalentListController', ['errorHandler', 'modelSearchResource', 'prefectureValue', 'evaluationValue', 'AppointmentNumberValue', '$window', '$rootScope', 'googleConversionConfig','modelLikeResource', 'bootstrapModal', '$timeout', 'breakpointValue', 'castGenreValue', '$sessionStorage', "talentGenreValue",
		function(errorHandler, modelSearchResource, prefectureValue, evaluationValue, AppointmentNumberValue, $window, $rootScope, googleConversionConfig, modelLikeResource, bootstrapModal, $timeout, breakpointValue, castGenreValue, $sessionStorage, talentGenreValue) {
			var ctrl = this;
			var searchParams = [];

			// storage 初期化
			ctrl.$storage = $sessionStorage.$default({
                word: ''
            });

			// 0件時に出力されるジャンル一覧
			ctrl.genres = talentGenreValue;

			ctrl.hintForId = {
					num : /^[0-9０-９]*$/,
					place : "部分一致"
			};

			ctrl.init = function() {

                ctrl.searchAge = false;
                ctrl.searchAgeText = '年齢';

                // check word
                /*
                if (!ctrl.$storage.word) {
                    ctrl.$storage.word = decodeURI(location.search.substring(6));
				}
				*/
                ctrl.freeword = ctrl.$storage.word;

                // check age
                if (ctrl.$storage.minAge) {
                    ctrl.minAge = ctrl.$storage.minAge;
                }

                if (ctrl.$storage.maxAge) {
                    ctrl.maxAge = ctrl.$storage.maxAge;
                }

				// check sort
				if (!ctrl.$storage.sort) {
                    ctrl.$storage.sort = 'instagram';
				}
                ctrl.sort = ctrl.$storage.sort;

				// check page
				if (!ctrl.$storage.page) {
                    ctrl.$storage.page = 1;
				}
                ctrl.page = ctrl.$storage.page;

				// デバイス判断
                var windowWidth = window.innerWidth;
                ctrl.device = (windowWidth > breakpointValue.pc) ? 'pc' : 'sp';

                if (ctrl.device == 'sp') {
                    ctrl.listForm = 1;
                }
			}

            /**
             * 検索ワードによる検索
             * @param word
             */
			ctrl.searchByWord = function(word) {

                if (word === undefined) {
                    word = '';
                }

				// wordによる再検索の為、全ての条件クリア
                ctrl.clearSessionStorage();

				ctrl.$storage.word = word;
                $window.location.href = '/client/search/talent?word=' + ctrl.$storage.word
            }

            /**
			 * 条件による絞り込み検索
             */
            ctrl.searchByCondition = function() {

            	var url = '/client/search/talent?word=' + ctrl.$storage.word;

                // sessionに保持
                if (ctrl.sort) {
                    ctrl.$storage.sort = ctrl.sort;
                    url += '&o=' + ctrl.$storage.sort;
                }

                if (ctrl.minAge) {
                	ctrl.$storage.minAge = ctrl.minAge;
                	url += '&mia=' + ctrl.minAge;
				}

				if (ctrl.maxAge) {
					ctrl.$storage.maxAge = ctrl.maxAge;
                    url += '&maa=' + ctrl.maxAge;
				}

				if (ctrl.minMediaCount) {
					ctrl.$storage.minMediaCount = ctrl.minMediaCount;
					url += '&mimc=' + ctrl.minMediaCount
				}

                if (ctrl.maxMediaCount) {
                    ctrl.$storage.maxMediaCount = ctrl.maxMediaCount;
                    url += '&mamc=' + ctrl.maxMediaCount
                }

                // 新しい検索条件での検索なのでpageを削除
                delete ctrl.$storage.page;

                window.location.href = url;
            };

            /**
             * 汎用的な検索
             */
            ctrl.search = function() {

                var url = '/client/search/talent?word=' + ctrl.$storage.word;
                ctrl.$storage.page = ctrl.page;
                url += makeParametes();

                window.location.href = url;
            }



            function makeParametes() {

                var option = "";

                if (ctrl.$storage.minAge) {
                    option += '&mia=' + ctrl.$storage.minAge;
                }

                if (ctrl.$storage.maxAge) {
                    option += '&maa=' + ctrl.$storage.maxAge;
                }

                if (ctrl.$storage.minMediaCount) {
                    option += '&mimc=' + ctrl.$storage.minMediaCount;
                }

                if (ctrl.$storage.maxMediaCount) {
                    option += '&mamc=' + ctrl.$storage.minMediaCount;
                }

                if (ctrl.$storage.sort) {
                    option += '&o=' + ctrl.$storage.sort;
                }

                if (ctrl.$storage.page) {
                    option += '&p=' + ctrl.$storage.page;
                }

                return option;
			}

            /**
			 * デバイス判断
             */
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


			
			//検索項目に中身が入っているか確認
			ctrl.checkSearchColumn = function () {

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
                if(ctrl.searchParam.minAge == null || ctrl.searchParam.minAge == ""){
                    ctrl.searchParam.minAge = 0;
                }
                if(ctrl.searchParam.maxAge == null || ctrl.searchParam.maxAge == ""){
                    ctrl.searchParam.maxAge = 0;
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
                if(ctrl.searchParam.minHeight == null || ctrl.searchParam.minHeight == ""){
                    ctrl.searchParam.minHeight = 0;
                }
                if(ctrl.searchParam.maxHeight == null || ctrl.searchParam.maxHeight == ""){
                    ctrl.searchParam.maxHeight = 0;
                }
                //性別
                if(ctrl.genderList == null || ctrl.genderList == ""){
                    ctrl.searchParam.gender = "";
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

				if(ctrl.isYoutubeUrl == null)ctrl.isYoutubeUrl = false;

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
				if(ctrl.order == null)ctrl.order = "desc";

				if (ctrl.selectedGenre == null) {
				    ctrl.selectedGenre = 0;
				}
				if (ctrl.freeword == null) {
				    ctrl.freeword = "";
				}

                //オファー参考価格
                if (ctrl.referencePrice == null ) ctrl.referencePrice = "";
                if (ctrl.searchParam.minReferencePrice == null || ctrl.searchParam.minReferencePrice == ""){
                    ctrl.searchParam.minReferencePrice = 0;
                }
                if (ctrl.searchParam.maxReferencePrice == null || ctrl.searchParam.maxReferencePrice == ""){
                    ctrl.searchParam.maxReferencePrice = 0;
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
	            ctrl.clear();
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
			    var statusTextStr = statusText.join("、");
			    return statusTextStr;
			}

			// クリア時にページを再読み込み
			ctrl.customLoad = function(){
				$window.location.reload();
			};





			//【UIリニューアル】絞り込み検索
			ctrl.modelSearch = function () {

			    ctrl.$storage.page = ctrl.page;

			    // URL構築
                var url = '/client/search/talent?word=' + ctrl.$storage.word;

                if (ctrl.$storage.sort) {
                	url += '&o=' + ctrl.$storage.sort;
				}

				if (ctrl.$storage.page) {
					url += '&p=' + ctrl.$storage.page;
				}
				console.log(url);
                $window.location.href = url;


				/*

				ctrl.checkSearchColumn();

				modelSearchResource.getPage({
					number: ctrl.page.number - 1,
					size: ctrl.page.size,
					typeId: ctrl.selectedGenre,
					word: ctrl.freeword,
					minHeight: ctrl.searchParam.minHeight,
					maxHeight: ctrl.searchParam.maxHeight,
					minAge: ctrl.searchParam.minAge,
					maxAge: ctrl.searchParam.maxAge,
					averageEvaluation: ctrl.searchParam.evaluation,
					appointments: ctrl.searchParam.appointmentNumber,
					isYoutubeUrl: ctrl.isYoutubeUrl,
					currentPrefectureId: ctrl.searchParam.prefectureList,
					occupation: ctrl.searchParam.occupationList,
					performance: ctrl.searchParam.performanceList,
					bornPrefectureId: ctrl.searchParam.bornPrefectureList,
					genreTagName: ctrl.searchParam.tagList,
					sortColumn: ctrl.sort.column,
					order: ctrl.order,
					gender: ctrl.searchParam.gender,
                    referencePrice: ctrl.referencePrice,
                    minReferencePrice: ctrl.searchParam.minReferencePrice,
                    maxReferencePrice: ctrl.searchParam.maxReferencePrice
				}, function (data) {
					ctrl.page = data;
					ctrl.page.number++;
					ctrl.searchReview = false;
					ctrl.searchAge = false;
					ctrl.searchHeight = false;
					ctrl.searchGender = false;
					ctrl.refineShow = false;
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
				}, function (err) {
					errorHandler.handle(err);
				});
				*/
			};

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

            // storageのクリア
            ctrl.clearSessionStorage = function() {
                delete $sessionStorage.word;
                delete $sessionStorage.sort;
                delete $sessionStorage.page;
                delete $sessionStorage.minAge;
                delete $sessionStorage.maxAge;
                delete $sessionStorage.minMediaCount;
                delete $sessionStorage.maxMediaCount;
			}
		}
	]);
})();
