(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('LpController',["$scope", "$http", "$window",'popupResource', '$timeout', 'bootstrapModal', 'castUtilService', 'prefectureValue',
        function($scope, $http, $window,popupResource, $timeout, bootstrapModal, castUtilService, prefectureValue){
            var ctrl = this;
            ctrl.snsTab = true;
            ctrl.rateTab = false;
            ctrl.medalTab = false;
            ctrl.tooltip = false;
            ctrl.prefectureValue = prefectureValue

            // デフォルトはプロフィール表示
            ctrl.contentType = 1;

            //各種メダル表示画像のパスを生成
            ctrl.generateMedalImageUrl = function(count,type){
                return castUtilService.medalImageUrl(count,type,"gold");
            }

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


            /**
             * 画面遷移
             * @param path
             */
            ctrl.changePage = function (path) {
                $window.location.pathname = path;
            };

            /**
             * 別タブで遷移
             * @param path
             */
            ctrl.openPage = function (path) {
                window.open(path,'_blank');
            };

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

            // お知らせ詳細画面
            ctrl.openNoticeDetailModal = function (notice) {
                $window.location.pathname = '/cast/notice/' + notice.id;
            };
            
            ctrl.changeTab = function (tabType){
            	if(tabType == "sns"){
                    ctrl.snsTab = true;
                    ctrl.rateTab = false;
                    ctrl.medalTab = false;
            	}else if(tabType == "rate"){
                    ctrl.snsTab = false;
                    ctrl.rateTab = true;
                    ctrl.medalTab = false;
            	}else{
                    ctrl.snsTab = false;
                    ctrl.rateTab = false;
                    ctrl.medalTab = true;
            	}
            }

            //コンポジフラグを返す
            ctrl.checkComposiFlag = function (model){
                if(model.image2 != null && model.image3 != null && model.image4 != null && model.occupationDetail != null && model.hasMarriage != null && model.hasChild != null && model.weight != null && model.bust != 0 && model.waist != 0 && model.hip != 0 && model.shoeSize != null){
                    return true;
                }else {
                    return false;
                }
            }
            
            ctrl.clickTooltip = function($event){
                if($event.target.className == "tooltip1"){
                    ctrl.tooltip = !ctrl.tooltip;
                }else {
                    ctrl.tooltip = false;
                }
            }
            
            ctrl.changeNoDisplay = function(){
                popupResource.updateStatus({id:ctrl.model.userId,status:ctrl.model.popupDisplayFlag});
            }
            
            ctrl.setPopupFlag = function(model){
                $timeout(function () {
                    if(!model.popupDisplayFlag && (model.sns == null || model.sns.instagramAccessToken == null)){
                        $.magnificPopup.open({
                            items: {src: '#modal-instagram'},
                            type: 'inline',
                            preloader: false
                        }, 0);
                    }else if(!model.popupDisplayFlag && (model.bmsImageHash1 == null || model.image2 == null || model.image3 == null || model.image4 == null)){
                        $.magnificPopup.open({
                            items: {src: '#modal-photo'},
                            type: 'inline',
                            preloader: false
                        }, 0);
                    }else if(!model.popupDisplayFlag && model.youtubeUrl == null){
                        $.magnificPopup.open({
                            items: {src: '#modal-youtube'},
                            type: 'inline',
                            preloader: false
                        }, 0);
                    }
                }, 500);
            }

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


        }]);
})();
