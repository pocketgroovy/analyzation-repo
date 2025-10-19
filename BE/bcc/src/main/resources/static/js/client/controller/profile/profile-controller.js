(function() {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('ProfileController', [ '$scope','prefectureValue', 'hasMarriageValue', 'hasChildValue', '$window', '$timeout', 'bootstrapModal', 'castUtilService', 'modelLikeResource', 'errorHandler', '$modal', 'castGenreValue', 'birthplaceValue',
			function($scope, prefectureValue, hasMarriageValue, hasChildValue, $window, $timeout, bootstrapModal, castUtilService, modelLikeResource, errorHandler, $modal, castGenreValue, birthplaceValue) {
				var ctrl = this;

				ctrl.prefectureValue = prefectureValue;
				ctrl.birthplaceValue = birthplaceValue;
				ctrl.hasMarriageValue = hasMarriageValue;
				ctrl.hasChildValue = hasChildValue;
				ctrl.blacklistFlag = false;

                //タグorタグ画像表示
                ctrl.displayTag = function(genretags,imgStatus){
                    var genretagImgArray = [];  //タグ画像
                    var negativeImgArray = [];  //悪印象のなタグ画像
                    var genretagArray = [];     //タグのみ

                    genretags.sort(function(a,b){
                        if(a.upddate > b.upddate) return -1;
                        if(a.upddate < b.upddate) return 1;
                            return 0;
                    });

                    for(var i=0 ;i <genretags.length;i++){
                        if(genretags[i].displayAreaPublic != 0){
                            if(genretags[i].negativeFlag == 1){
                                negativeImgArray.push(genretags[i]);
                                ctrl.blacklistFlag = true;
                            }else{
                                if(genretags[i].mainImg != null){
                                    if(genretagImgArray.length < 3){
                                        genretagImgArray.push(genretags[i]);
                                    }else{
                                        genretagArray.push(genretags[i]);
                                    }
                                }else{
                                    genretagArray.push(genretags[i]);
                                }
                            }
                        }
                    }
                     switch(imgStatus){
                        case 0: return genretagArray; break;
                        case 1: return genretagImgArray; break;
                        case 2: return negativeImgArray; break;
                     }
                }

				ctrl.contentType = 1;	// default プロフィール

				//シェアリンク用URL生成
				ctrl.href = window.location.href;
				ctrl.shareFacebook = 'https://www.facebook.com/sharer/sharer.php?u=' + ctrl.href;
				ctrl.shareTwitter = 'https://twitter.com/share?url=' + ctrl.href;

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

				/**
				 * モデルが持ってる写真の数
				 */
				ctrl.countImages = function(cast) {

					var num = 0;
					if (cast.bmsImageHash1) { num++; }
					if (cast.image2) { num++; }
					if (cast.image3) { num++; }
					if (cast.image4) { num++; }
					
					return num;
				}
				
				/**
				 * モデルが指定イメージを持って入ればそのパスを、
				 * 持っていなければno imageのパスを返す
				 */
				ctrl.getImagePathOrNoImage = function(image) {
					return (image) ? image : "";
				}
				
				/**
				 * 評価のclassを返す
				 */
				ctrl.getEvaluationClass = function(cast) {
					var evaluation = parseInt(cast.averageEvaluation) * 10;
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
				 * シェアするボタン
				 */
				ctrl.showShare = function(model) {
					$modal.open({
	                    templateUrl: 'profile_profile_share_modal',
	                    controller: 'ProfileShareController as ctrl',
	                    size: 'lg',
	                    resolve: {
	                        model : function (){
	                            return angular.copy(model);
	                        }
	                    }
	                });
				}

				ctrl.setSlider = function () {
						//Profileページのスライダー
						var profSlider = $('.prof__slider');
						profSlider.bxSlider({
							pagerCustom: '#prof__pager',
							mode: 'horizontal',
							startSlide: 4,
							adaptiveHeight: true,
							infiniteLoop: false

						});

						//Private postのモーダルギャラリー
						var privatePostGallery = $('.private__post--list');
						privatePostGallery.magnificPopup({
							delegate: 'a',
							type: 'image',
							gallery: {
								enabled: true,
								navigateByImgClick: true,
								preload: [0,1]
							}
						});
				}

				ctrl.genderJa = function(gender){
					if(gender == "male"){
						return "男性";
					}else if (gender == "female"){
						return "女性";
					}else if (gender == "extra"){
						return "その他";
					}else {
						return "未設定";
					}
				}


				ctrl.hasMarriage = function (boolean) {
				  if(boolean){
					return "既婚"
				  }else{
					return "未婚"
				  }
				}

				ctrl.sharefacebook = function(profileCode){
					open( "https://www.facebook.com/sharer/sharer.php?u=https://cloudcasting.jp/profile/" + profileCode, "_blank" ) ;
				}

				ctrl.booleanToString = function(productionAffiliation){
					if(productionAffiliation){
						return "あり";
					}else{
						return "なし";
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

						return "（" + Math.floor((Number(y1 + m1 + d1) - Number(y2 + m2 + d2)) / 10000) + "歳）";
					}else{
						return "";
					}

				}

				//各種メダル表示画像のパスを生成
				ctrl.generateMedalImageUrl = function(count,type){
					return castUtilService.medalImageUrl(count,type,"black");
				}

				ctrl.productionCheck = function(isProductionAffiliation){
					if(isProductionAffiliation){
						return ctrl.model.productionName;
					}else{
						return "なし";
					}
				}

				ctrl.getPrefecture = function(prefectureId){
					return ctrl.prefectureValue[prefectureId];
				}
				ctrl.setExperienceList = function(experience){
					if(experience != null){
						ctrl.experienceList = experience.split(",");
					}
				}

				/**
	             * 出身地取得
	             * @param notice
	             */
	            ctrl.getBirthplace = function(code){
	                for (var index in ctrl.birthplaceValue) {
	                	if (ctrl.birthplaceValue[index].key == code) {
	                		return ctrl.birthplaceValue[index].value;
	                	}
	                }
	            }

				//【UIリニューアル】YouTubeサムネイル表示
	            ctrl.setYoutubeImg = function (youtubeUrl) {

	                //「https://youtu.be/youtubeID」からyoutubeIDを取得する
	                var regExp = new RegExp( "https://youtu.be/", "g" ) ;
	                var youtubeId = youtubeUrl.replace(regExp,"");
	                //「http://youtu.be/youtubeID」からyoutubeIDを取得する
	                if(youtubeId == youtubeUrl){
	                    regExp = new RegExp( "http://youtu.be/", "g" ) ;
	                    youtubeId = youtubeUrl.replace(regExp,"");
	                }
	                //「https://www.youtube.com/watch?v=youtubeID」からyoutubeIDを取得する
	                if(youtubeId == youtubeUrl){
	                    youtubeId = youtubeUrl.match(/\?v=([^&]+)/);
	                    return ctrl.youtubeImgUrl = "http://i.ytimg.com/vi/" + youtubeId[1] + "/mqdefault.jpg";
	                }
	                return ctrl.youtubeImgUrl = "http://i.ytimg.com/vi/" + youtubeId + "/mqdefault.jpg";
	            }

				ctrl.setYoutubeUrl = function (youtubeUrl) {

					//「https://youtu.be/youtubeID」からyoutubeIDを取得する
					var regExp = new RegExp( "https://youtu.be/", "g" ) ;
					var youtubeId = youtubeUrl.replace(regExp,"");
					//「http://youtu.be/youtubeID」からyoutubeIDを取得する
					if(youtubeId == youtubeUrl){
						regExp = new RegExp( "http://youtu.be/", "g" ) ;
						youtubeId = youtubeUrl.replace(regExp,"");
					}
					//「https://www.youtube.com/watch?v=youtubeID」からyoutubeIDを取得する
					if(youtubeId == youtubeUrl){
						youtubeId = youtubeUrl.match(/\?v=([^&]+)/);
						return ctrl.youtubeModalUrl = "https://www.youtube.com/embed/" + youtubeId[1] + "?autoplay=1";
					}
					return ctrl.youtubeModalUrl = "https://www.youtube.com/embed/" + youtubeId + "?autoplay=1";
				}

				//【UIリニューアル】YouTubeモーダル制御
	            $scope.$watch("ctrl.youtubeModalUrl", function (newValue, oldValue) {
	                $timeout(function() {
	                //Youtubeのモーダル
	                $('.movie-block__youtubeModal').magnificPopup({
	                    type: 'iframe',
	                    iframe: {
	                        markup: '<div class="mfp-iframe-scaler">'+
	                            '<div class="mfp-close"></div>'+
	                            '<iframe class="mfp-iframe" frameborder="0" allowfullscreen=""></iframe>'+
	                            '</div>',
	                        patterns: {
	                            youtube: {
	                                index: 'youtube.com/',
	                                id: 'v=',
	                                src: ctrl.youtubeModalUrl
	                            }
	                        },
	                        srcAction: 'iframe_src',
	                    }
	                });
	                });
	            });

			//依頼するボタンクリック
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

			ctrl.openLimitedInfoAlertModal = function() {
				$modal.open({
                    templateUrl: 'profile_limited_info_alert',
                    controller: 'ProfileLimitedInfoController as ctrl',
                    size: 'lg'
                });
			}

			   //helpモーダルを生成
			   ctrl.openHelpModal = function(){
				   bootstrapModal.help('<img src="/images/model/icon.png" style="width:100%" alt=""/>',null,"アイコンの説明",0,0).result.then(function () {
				   });
			   }


				ctrl.openYoutube = function (url) {
					//$window.open(url, '_blank');
				}

				ctrl.openBlog = function(url) {
					$window.open(url, '_blank');
				}

                //ブラックリストに関する説明モーダル
                ctrl.openBlacklistModal = function(){
                    $modal.open({
                        templateUrl: 'blacklist',
                        controller: 'BlacklistController as ctrl'
                    });
                }

				/*
				$(document).ready(function() {

					$(window).on('load', function(){
						ctrl.setSlider();
					});

					  tabletLayout();

					  //imgLiquid
					  $('.img__liquid').imgLiquid(); //CSSで高さを指定する必要あり

					  //readmore.js
					  $('.performance__block--inner').readmore({
						speed: 10,
						maxHeight: 150,
						moreLink: '<a href="#" class="btn__readmore">・・・もっとよむ</a>',
						lessLink: '<a href="#" class="btn__readmore">閉じる</a>'
					  });

					});
					*/
			} ])
			.config(function ($sceDelegateProvider) {
				$sceDelegateProvider.resourceUrlWhitelist([
				// youtubeのドメインからの読み込みを許可します。
				// * と ** の違いをしっかりと確認しておいてください。
				'https://www.youtube.com/**']);

			})
})();