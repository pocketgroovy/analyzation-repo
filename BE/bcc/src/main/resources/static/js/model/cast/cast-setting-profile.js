(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('CastSettingProfileController',["$scope", "$http", "$window", "$modal", '_', "errorHandler", "occupationValue", "activityValue", "profileEditResource", "twitterResource", "bootstrapModal",
		function($scope, $http, $window, $modal, _,  errorHandler, occupationValue, activityValue, profileEditResource, twitterResource, bootstrapModal){
			var ctrl = this;
			ctrl.occupationValue = occupationValue;
			ctrl.activityValue = activityValue;
			var selectOccupationText = "-- 選択してください --";

			//活動実績初期化
			ctrl.experiences = {};
			ctrl.isSelectExperiences = false;
			for (var key in activityValue) {
				ctrl.experiences[parseInt(key)] = false;
			}

			ctrl.init = function () {
				if (ctrl.cast.instagramFollowerCount === 0) ctrl.cast.instagramFollowerCount = null;
			}

			ctrl.initOccupation = function () {
				if (!ctrl.cast.occupation) {
					ctrl.occupationValue.unshift(selectOccupationText);
					ctrl.cast.occupation = selectOccupationText;
				}
			};

			ctrl.selectOccupation = function () {
				if (ctrl.cast.occupation !== selectOccupationText && ctrl.occupationValue.includes(selectOccupationText)) {
					ctrl.occupationValue.splice(0, 1);
				}
			};

			// 活動実績選択
			ctrl.selectExperience = function(index) {
				ctrl.experiences[index] = !ctrl.experiences[index];
				ctrl.isSelectExperiences = false;
				for (var key in ctrl.experiences) {
					if (ctrl.experiences[key] == true) {
						ctrl.isSelectExperiences = true;
					}
				}
			}

			// 選択済みの活動実績にチェック
			ctrl.isMatchExperience = function(checkValue, index, experience){
				var array = checkValue.split(',');
				if (_.contains(array, experience)) {
					ctrl.experiences[index] = true;
					ctrl.isSelectExperiences = true;
				}
			}

			//性別の項目にクリックされたときの処理
			ctrl.inputGender = function (value) {
				ctrl.cast.gender = value;
			}

			// Twitter連携
			ctrl.twitterClick = function () {
				$window.location.pathname = "/cast/api/twitter/signin";
			}

			// Twitter連携解除
			ctrl.twitterSignOut = function() {
				bootstrapModal.castUiConfirm('Twitter連携を解除します。よろしいですか？', 'Twitter連携解除').result.then(function () {
					twitterResource.signout(function (data) {
						bootstrapModal.castUiAlert('Twitter連携を解除しました。', 'Twitter連携解除', '閉じる').result.then(function () {
							$window.location.reload();
						});
					}, function (err) {
						errorHandler.castUiHandle(err);
						console.log(err);
					});
				});
			}

			// 保存
			ctrl.save = function(invalid, form, cast) {
				let extendWebsiteInputValid = true;
				if (cast.extendWebsite != null) {
					extendWebsiteInputValid = ctrl.validateExtendWebsite(cast.extendWebsite, form);
				}
				if (invalid || !ctrl.isSelectExperiences || !extendWebsiteInputValid || (cast.occupation === selectOccupationText)) {
					form.experience = false;
					if (!ctrl.isSelectExperiences) {
						form.experience = true;
					}
					form.occupation = cast.occupation === selectOccupationText;
					ctrl.openAlertModal(form);
				} else {

					//活動実績のチェックボックスの値を格納
					var activeExperiences = [];
					for(var key in ctrl.experiences){
						if(ctrl.experiences[key])activeExperiences.push(activityValue[key]);
					}
					cast.experience = activeExperiences.join(',');

					// 所属プロダクション「なし」の場合は所属プロダクション名をnullに上書き
					if (cast.productionAffiliation == false) {
						cast.productionName = null;
					}

					//身長の値をparseInt
					cast.height = parseInt(cast.height);

					profileEditResource.save(cast,function (data) {
						ctrl.openModal();
						ctrl.cast = data;
						ctrl.init();
						// $window.location.reload();
					}, function (err) {
						errorHandler.castUiHandle(err);
						console.log(err);
					});
				}
			}

			ctrl.validateExtendWebsite = function(listExtendWebsite, form) {
				let isValid = true;
				let followerRegex = new RegExp("^[0-9]+$");
				form.extendWebsiteError = {};
				listExtendWebsite.forEach(function (extendWebsite) {
					extendWebsite.followerCount = extendWebsite.followerCount == "" ? null : extendWebsite.followerCount;
					if (extendWebsite.websiteTitle && extendWebsite.websiteTitle.replace(/\s+/g, '') !== "") {
						if (extendWebsite.url == null || extendWebsite.url.replace(/\s+/g, '') === "") {
							form.extendWebsiteError.urlError = true;
							isValid = false;
						} else if (extendWebsite.url.indexOf("http://") != 0 && extendWebsite.url.indexOf("https://") != 0) {
							form.extendWebsiteError.urlHttpError = true;
							isValid = false;
						}
						if (extendWebsite.followerCount == null) {
							form.extendWebsiteError.followerCountError = true;
							isValid = false;
						}
						if (extendWebsite.followerCount != null && !followerRegex.test(extendWebsite.followerCount)) {
							form.extendWebsiteError.followerCountFormat = true;
							isValid = false;
						}
					}
					if (extendWebsite.url != null && extendWebsite.url.replace(/\s+/g, '') !== "") {
						if (extendWebsite.url.indexOf("http://") != 0 && extendWebsite.url.indexOf("https://") != 0) {
							form.extendWebsiteError.urlHttpError = true;
							isValid = false;
						}
						if (extendWebsite.websiteTitle == null || extendWebsite.websiteTitle.replace(/\s+/g, '') === "") {
							form.extendWebsiteError.nameError = true;
							isValid = false;
						}
						if (extendWebsite.followerCount == null) {
							form.extendWebsiteError.followerCountError = true;
							isValid = false;
						}
						if (extendWebsite.followerCount != null && !followerRegex.test(extendWebsite.followerCount)) {
							form.extendWebsiteError.followerCountFormat = true;
							isValid = false;
						}
					}
					if (extendWebsite.followerCount != null) {
						if (!followerRegex.test(extendWebsite.followerCount)) {
							form.extendWebsiteError.followerCountFormat = true;
						}
						if (extendWebsite.url == null || extendWebsite.url.replace(/\s+/g, '') === "") {
							form.extendWebsiteError.urlError = true;
							isValid = false;
						} else if (extendWebsite.url.indexOf("http://") != 0 && extendWebsite.url.indexOf("https://") != 0) {
							form.extendWebsiteError.urlHttpError = true;
							isValid = false;
						}
						if (extendWebsite.websiteTitle == null || extendWebsite.websiteTitle.replace(/\s+/g, '') === "") {
							form.extendWebsiteError.nameError = true;
							isValid = false;
						}
					}
				})

				return isValid;
			};

			//画面遷移用
			ctrl.changePage = function (path) {
				$window.location = path;
			};

			// 入力エラーモーダルを開く
			ctrl.openAlertModal = function (form) {
				$modal.open({
					templateUrl: 'cast_setting_alert_modal',
					controller: 'CastSettingAlertModalController as ctrl',
					size: 'lg',
					resolve: {
						form : function() {
							return form;
						}
					}
				});
			};

			// モーダル
			ctrl.openModal = function () {
				$modal.open({
					templateUrl: 'cast_modal',
					controller: 'CastModalController as ctrl',
					size: 'lg',
					resolve: {
						title: function() {
							return angular.copy(null);
						},
						text : function() {
							return angular.copy('プロフィールを更新しました。');
						},
						button : function() {
							return angular.copy('閉じる');
						},
						isLogin : function() {
							return angular.copy(false);
						},
						isReload : function() {
							return angular.copy(false);
						},
						sysId : function (){
							return angular.copy(null)
						}
					}
				});
			};

			// Instagramユーザーネームヘルプ表示
			ctrl.instagramDescription = function() {
				var modalHtml = '<div class="modal-header" style="font-size: 14px;font-weight: bold;padding: 15px 30px;text-align: center;background-color: #fff;"></a>' + "Instagramの設定方法" + '<img src="/images/client/btn_close.png" alt="" ng-click="cancel()" style="cursor:pointer;margin: 0 5px 3px 0;position:absolute;right:20px;width:auto;vertical-align: middle;top:17px;" /></div>';
				modalHtml += '<div class="modal-body" style="white-space: pre-wrap;font-size:12px;background-color: #fff;">' + '<img src="/images/model/hint_ig.png" style="width:100%" alt=""/>' + '</div>';
				modalHtml += '<div class="modal-footer" style="background-color: #fff;margin-top: 0"><button class="btn btn-warning" style="border-radius: 3px;box-shadow: inset 0 -1px 2px -1px rgba(0,0,0,0.2);padding: 10px 20px;color:white;border: solid 1px #999;color: white;background: #FC9537;" ng-click="cancel()">はい</button></div>';

				return $modal.open({
					template: modalHtml,
					backdrop: 'static',
					controller: function($scope, $modalInstance) {
						$scope.ok = function() {
							$modalInstance.close();
						};

						$scope.cancel = function() {
							$modalInstance.dismiss();
						};
					}
				});
			}

			ctrl.addExtendWebsite = function () {
				if (ctrl.cast.extendWebsite == null) {
					ctrl.cast.extendWebsite = [];
				}
				if (ctrl.cast.extendWebsite.length < 5) {
                    ctrl.cast.extendWebsite.push({});
				}
			}
	}]);
})();
