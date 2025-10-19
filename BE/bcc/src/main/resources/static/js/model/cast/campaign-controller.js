(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('CampaignController',["$scope", "$http", "$window", '$timeout', 'bootstrapModal', 'prefectureValue', 'castGenreValue', '$modal',
        function($scope, $http, $window, $timeout, bootstrapModal, prefectureValue, castGenreValue, $modal){
            var ctrl = this;
            ctrl.snsTab = true;
            ctrl.rateTab = false;
            ctrl.medalTab = false;
            ctrl.tooltip = false;
            ctrl.prefectureValue = prefectureValue;

            // デフォルトはプロフィール表示
            ctrl.contentType = 1;

            //サイトURL
            ctrl.rootUrl = window.location.protocol + "//" + document.domain;
            ctrl.generateUrl = function() {
                ctrl.url = ctrl.rootUrl + "/profile/" + ctrl.model.profileCode;
            }

              //helpモーダルを生成
              ctrl.openHelpModal = function(){
                  bootstrapModal.help('<img src="/images/model/mypage_icon.png" style="width:100%" alt=""/>',null,"アイコンの説明",0,0).result.then(function () {
                  });
              }

            //各画面への遷移
            ctrl.changePage = function (path) {
                $window.location.pathname = path;
            };
            
            //各画面への遷移
            ctrl.openPage = function (path) {
                window.open(path,'_blank');
            };

            /**
             * 評価のclassを返す
             */
            ctrl.getEvaluationClass = function(cast) {
                var evaluation = parseInt(cast.averageEvaluation) * 10;
                var rateString = ("00" + evaluation).substr(-2);
                return "rate" + rateString;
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
             * 活動経験
             * @param experience
             */
            ctrl.setExperienceList = function(experience){
                if (experience != null) {
                    ctrl.experienceList = experience.split(",");
                }
            }

            /**
             * 都道府県取得
             * @param notice
             */
            ctrl.getPrefecture = function(prefectureId){
                return ctrl.prefectureValue[prefectureId];
            }

            /**
             * 性別取得
             * @param notice
             */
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

            /**
             * キャストのジャンル表示
             * @param notice
             */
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

            // 未婚・既婚
            ctrl.hasMarriage = function (boolean) {
				  if(boolean){
					return "既婚"
				  }else{
					return "未婚"
				  }
				}

            ctrl.booleanToString = function(productionAffiliation){
				if(productionAffiliation){
					return "あり";
				}else{
					return "なし";
				}
			}

            // 所属プロダクション
            ctrl.productionCheck = function(isProductionAffiliation){
				if(isProductionAffiliation){
					return ctrl.model.productionName;
				}else{
					return "なし";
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

            // URLをコピー
            ctrl.copyUrl = function() {
                var profileUrl = ctrl.url;

                // DOM上の一時領域に値を確保
                var temp = document.createElement('div');
                temp.appendChild(document.createElement('pre')).textContent = profileUrl;

                // 確保した領域を不可視化するスタイル設定
                var s = temp.style;
                s.position = 'fixed';
                s.left = '-100%';

                // 適用
                document.body.appendChild(temp);
                document.getSelection().selectAllChildren(temp);

                var result = document.execCommand('copy');

                if(result){
                	alert("URLをコピーしました。");
                }

                // 一時領域の排除
                document.body.removeChild(temp);

                // true なら実行できている falseなら失敗か対応していないか
                return result;
            }

            // 詳細画面
            ctrl.openDetailModal = function (job) {
                $window.location.pathname = '/cast/job/' + job.jobId;
            };

            // モーダル
            ctrl.openShareModal = function(profileCode) {
                $modal.open({
                    templateUrl: 'share_modal',
                    controller: 'CastMypageModalController as ctrl',
                    size: 'lg',
                    resolve: {
                        profileCode : function() {
                            return angular.copy(profileCode);
                        }
                    }
                });
            };


        }]);
})();
