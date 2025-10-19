(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('CastMypageModalController',["$scope", "$http", "$window", '$timeout', 'bootstrapModal', '$modalInstance', 'profileCode',
        function($scope, $http, $window, $timeout, bootstrapModal, $modalInstance, profileCode) {

            var ctrl = this;
            ctrl.profileCode = profileCode;

            //サイトURL
            ctrl.rootUrl = window.location.protocol + "//" + document.domain;
            ctrl.generateUrl = function () {
                //ctrl.url = ctrl.rootUrl + "/client/public/register/campaign?pcode=" + ctrl.profileCode;
                ctrl.url = ctrl.rootUrl + "/invitation/" + ctrl.profileCode;
            }

            ctrl.shareFacebook = function(){
                open( "https://www.facebook.com/sharer/sharer.php?u=https://cloudcasting.jp/profile/" + ctrl.profileCode, "_blank" ) ;
            }

            // 閉じる
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            /**
             * オファー受付をしてるページを開く
             */
            ctrl.openClientWithProfileCode = function() {
                //open("/client/public/register/campaign?pcode=" + ctrl.profileCode, "_blank");
                open("/invitation/" + ctrl.profileCode, "_blank");
            }

            /**
             * キャンペーンの詳細ページ
             * @returns {boolean}
             */
            ctrl.openCampaign = function() {
                open("/cast/campaign");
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

                if (result) {
                    //alert("URLをコピーしました。");
                	bootstrapModal.castUiAlert('URLをコピーしました。', 'URLのコピー', '閉じる').result.then(function () {
					});
                }

                // 一時領域の排除
                document.body.removeChild(temp);

                // true なら実行できている falseなら失敗か対応していないか
                return result;
            }


        }
    ]);
})();
