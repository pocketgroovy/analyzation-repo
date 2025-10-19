(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.config(function($locationProvider) {
      $locationProvider.html5Mode({
         enabled: true,
         requireBase: false
      });
    });

    app.controller('PromotionController', ['$scope', '$window', '$timeout', '$modal', 'castCategoryGenreValue',
        function($scope, $window, $timeout, $modal, castCategoryGenreValue) {
            var ctrl = this;

            ctrl.castCategoryGenre = castCategoryGenreValue;

            ctrl.fixedHeader = function(id) {
                var speed = 400;
                var headerHeight = 64; //固定ヘッダーの高さ

                var target = document.getElementById(id);
                var de = document.documentElement;
                var box = target.getBoundingClientRect();
                var top = box.top + window.pageYOffset - de.clientTop;
                var position = top - headerHeight;

                $('body,html').animate({scrollTop:position}, speed, 'swing');
                return false;
            }

            ctrl.init = function(agencyCode, profileCode, cast, role) {
                if (agencyCode != null) {
                    ctrl.code = agencyCode;
                    ctrl.agencyCode = agencyCode;
                } else if (profileCode != null) {
                    ctrl.code = profileCode;
                    ctrl.profileCode = profileCode;
                }
                ctrl.cast = cast;
                ctrl.role = role;
            }

            ctrl.sharefacebook = function() {
                $window.open( "https://www.facebook.com/sharer/sharer.php?u=https://cloudcasting.jp/promotion/" + ctrl.code, "_blank" ) ;
            }

            ctrl.changePage = function(path) {
                $window.location.pathname = path;
            }

            ctrl.checkOffer = function(){
                if(ctrl.role) {
                    ctrl.offerClick();
                } else {
                    var instance = $modal.open({
                        templateUrl: 'promotion_modal',
                        controller: 'PromotionModalController as ctrl',
                        size: 'lg'
    				});
                }
            }

            // リンクを押された時のスクロール位置をそのまま戻す
            ctrl.checkOfferToScroll = function(){
                if(ctrl.role) {
                    ctrl.offerClick();
                } else {
                    $scope.y = window.pageYOffset ;

                    var instance = $modal.open({
                        templateUrl: 'promotion_modal',
                        controller: 'PromotionModalController as ctrl',
                        size: 'lg',
                        scope: $scope
    				});
                }
            }

            // オファー依頼
            ctrl.offerClick = function () {
                $timeout(function() {
                    $window.location.href = '/client/cast-offer?casts=' + ctrl.cast.profileCode;
                },500);
            }

            /**
             * 検索
             */
            ctrl.search = function() {
                var path = "/client/home/search";

                //キーワード検索フォームに値が入力されているか判定
                if (ctrl.keyword != "" && ctrl.keyword !== void 0) {
                    path = path + "?keyword=" + ctrl.keyword;
                }

                $window.location.href = path;
            }


    }]);
})();
