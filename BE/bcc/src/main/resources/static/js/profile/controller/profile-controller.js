(function() {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('ProfileController', [ '$scope','prefectureValue', 'hasMarriageValue', 'hasChildValue', '$window', '$timeout', 'bootstrapModal', 'castUtilService', 'modelLikeResource', 'errorHandler', '$modal', 'castGenreValue', 'birthplaceValue', '$sce', 'countryValue',
			function($scope, prefectureValue, hasMarriageValue, hasChildValue, $window, $timeout, bootstrapModal, castUtilService, modelLikeResource, errorHandler, $modal, castGenreValue, birthplaceValue, $sce, countryValue) {
				var ctrl = this;

				ctrl.prefectureValue = prefectureValue;
				ctrl.birthplaceValue = birthplaceValue;
				ctrl.hasMarriageValue = hasMarriageValue;
				ctrl.hasChildValue = hasChildValue;
				ctrl.blacklistFlag = false;
				ctrl.countryValue = countryValue;

                //シェアリンク用URL生成
                ctrl.href = window.location.href;
                ctrl.shareFacebook = 'https://www.facebook.com/sharer/sharer.php?u=' + ctrl.href;
                ctrl.shareTwitter = 'https://twitter.com/share?url=' + ctrl.href;

				// initialize
                ctrl.init = function(modelId, isLogin, isLikeModel, isAlert) {
                    ctrl.modelId = modelId;
                    ctrl.isLogin = isLogin;
                    ctrl.isLikeModel = isLikeModel;
                    ctrl.modelLikeAlert(isAlert);
                }

                ctrl.setModel = function(model) {
                    ctrl.model = model;
                }

				/* ログインモーダル表示 */
                ctrl.openLoginModal = function() {
                    $modal.open({
                        templateUrl: 'login_modal',
                        controller: 'ProfileController as ctrl',
                        size: 'lg'
                    });
                }

                //依頼するボタンクリック
                ctrl.offerClick = function(profileCode, isLogin) {
                    if (isLogin) {
                        $timeout(function() {
                            $window.location.href = '/client/cast-offer?casts=' + profileCode;
                        },500);
                    } else {
                        $timeout(function() {
                            $window.location.pathname = '/client/login-form';
                        },500);
                    }
                }

                // お気に入りボタンクリック
                ctrl.modelLikeClick = function() {
                    if (ctrl.isLogin && ctrl.isLikeModel != null) {
                        var modelIds = [];
                        modelIds.push(ctrl.modelId);

                        // 登録済みなら「削除ステータス送信」、未登録なら「登録ステータス送信」
                        var status = ctrl.isLikeModel ? 0 : 1;

                        ctrl.addModelLike(modelIds, status);
                    } else {
                        $timeout(function() {
                            $window.location.pathname = '/client/login-form';
                        },500);
                    }
                }

                // お気に入りボタン処理
                ctrl.addModelLike = function (modelIds, statusValue) {
                    modelLikeResource.update({
                        modelIds: modelIds,
                        status: statusValue
                    }, function (data) {
                        if (statusValue == 1) {
                            bootstrapModal.alert('お気に入りリストに登録しました').result.then(function () {});
                        } else {
                            bootstrapModal.alert('お気に入りリストから削除しました').result.then(function () {});
                        }
                        ctrl.isLikeModel = data.content[0].status;
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                }

                // ブラックリストに関する説明モーダル
                ctrl.openBlacklistModal = function(){
                    $modal.open({
                        templateUrl: 'blacklist',
                        controller: 'BlacklistController as ctrl'
                    });
                }

                /**
                 * シェアするボタン
                 */
                ctrl.showShare = function(model) {
                    var model = ctrl.model;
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

                ctrl.setFacebook = function() {
                    var facebookUrl = "https://www.facebook.com/plugins/like.php?href=https%3A%2F%2Fcloudcasting.jp%2Fprofile%2F" + ctrl.model.profileCode;
                    facebookUrl = facebookUrl + "&width=161&layout=button&action=like&size=small&show_faces=false&share=true&height=46&appId";
                    ctrl.facebookLink = $sce.trustAsResourceUrl(facebookUrl);
                }

                ctrl.contact = function (name, code) {
                    localStorage.setItem('contact_appointment_cast', name + " (" + code + ")");
                    $window.location.pathname = '/contact/';
                }

                ctrl.modelLikeAlert = function(isAlert) {
                    if(isAlert){
                        if(ctrl.isLikeModel == 1){
                            bootstrapModal.alert('お気に入りリストに登録しました').result.then(function () {});
                        }else{
                            bootstrapModal.alert('お気に入りリストから削除しました').result.then(function () {});
                        }
                    }
                }

                /**
                 * ログインモーダル
                 */
                ctrl.loginModal = function(from, profileCode, modelId) {
                    $modal.open({
                        templateUrl: 'login_modal',
                        controller: 'LoginModalController as ctrl',
                        size: 'lg',
                        resolve: {
                            cast : function () {
                                return {
                                    from: from,
                                    profileCode: profileCode,
                                    modelId: modelId
                                };
                            }
                        }
                    })
                }

			} ])
			.config(function ($sceDelegateProvider) {
				$sceDelegateProvider.resourceUrlWhitelist([
				// youtubeのドメインからの読み込みを許可します。
				// * と ** の違いをしっかりと確認しておいてください。
				'https://www.youtube.com/**']);

			})
})();