(function(){
    'use strict';
    var app = angular.module('BijinApp');
	app.controller('SubscriberProfileController', ['$scope', '$sce', '$window', '$sessionStorage', '$timeout', 'jobOpenLimit', 'prefectureValue', 'subscriberResource', 'errorHandler', '$modal', 'countryValue',
		function($scope, $sce, $window, $sessionStorage, $timeout, jobOpenLimit, prefectureValue, subscriberResource, errorHandler, $modal, countryValue) {

			var ctrl = this;

			/* set values */
			// リスト表示期限
			var dayAfter = jobOpenLimit;
            ctrl.prefecture = prefectureValue;
            ctrl.countryValue = countryValue;
			
			// 表示期限をセット
			ctrl.setLimitDatetime = function(job) {
				var displayEndDatetime = new Date(job.workEndDatetime);
				displayEndDatetime.setDate(displayEndDatetime.getDate() + dayAfter);
				ctrl.limitDatetime = displayEndDatetime;
			}
			
			// 都道府県表示
            ctrl.prefectureValue = function (id) {
                return ctrl.prefecture[id];
            };
			
			// 性別表示
			ctrl.genderJa = function(gender) {
                if (gender == "male") {
                    return "男性";
                } else if (gender == "female") {
                    return "女性";
                } else if (gender == "extra") {
                    return "その他";
                } else {
                	return "---";
                }
            }

			ctrl.splitByComma = function(withCommaString) {
				if (withCommaString != null) {
					return withCommaString.split(",");
				}
				
				return null;
			}

            //タグorタグ画像表示
            ctrl.displayTag = function(genretags,imgStatus){
                var genretagImgArray = [];  //タグ画像
                var negativeImgArray = [];  //悪印象のなタグ画像
                var genretagArray = [];     //タグのみ
				ctrl.blacklistFlag = false;

                genretags.sort(function(a,b){
                    if(a.upddate > b.upddate) return -1;
                    if(a.upddate < b.upddate) return 1;
                    return 0;
                });

                for(var i=0 ;i <genretags.length;i++){
                    if(genretags[i].displayAreaCandidateList != 0){
                        if(genretags[i].negativeFlag == 1){
               				ctrl.blacklistFlag = true;
                            negativeImgArray.push(genretags[i]);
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

            //ブラックリストに関する説明モーダル
            ctrl.openBlacklistModal = function(){
                $modal.open({
                    templateUrl: 'blacklist',
                    controller: 'BlacklistController as ctrl'
                });
            }
			
			$scope.$watch("ctrl.youtubeModalUrl", function (newValue, oldValue) {
				$timeout(function() {
					//Youtubeのモーダル 
					$('.youtube-modal').magnificPopup({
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

			//動画パス
            ctrl.getMoviePass = function(cast) {
                var moviePass = "/uploaded/subscriber/" + cast.id + "/" + cast.movie;
            	ctrl.moviePass = $sce.trustAsResourceUrl(moviePass);;
            	console.log(ctrl.moviePass);
            }

            ctrl.browserDevice = function () {
                var userAgent = navigator.userAgent || navigator.vendor || window.opera;

                // Windows Phone must come first because its UA also contains "Android"
                if (/windows phone/i.test(userAgent)) {
                    return 0;
                }

                if (/Android/i.test(userAgent)) {
                    return 1;
                }

                // iOS detection from: http://stackoverflow.com/a/9039885/177710
                if (/iPad|iPhone|iPod/.test(userAgent) && !window.MSStream) {
                    return 2;
                }

                return -1;
            }

            ctrl.video = function (id,video) {
                return "/uploaded/subscriber/" + id + "/" + video;
            }

            ctrl.blogUrl = function (url) {
                if(url){
                    $window.open(url, '_blank');
                }
            }
            ctrl.youtubeUrl = function (url) {
                if(url){
                    $window.open(url, '_blank');
                }
            }
            ctrl.instagramUrl = function (url) {
                if(url){
                    $window.open(url, '_blank');
                }
            }

            ctrl.redirect = function (videoUrl) {
                $window.open(videoUrl, '_blank');
            };
		}
	])
//Youtubeは実装していないのでコメントアウト
//	.config(function ($sceDelegateProvider) {
//		$sceDelegateProvider.resourceUrlWhitelist([
//		// youtubeのドメインからの読み込みを許可します。
//		// * と ** の違いをしっかりと確認しておいてください。
//		'https://www.youtube.com/**']);
//	});

})();