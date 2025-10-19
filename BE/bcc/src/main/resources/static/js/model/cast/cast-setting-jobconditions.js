(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('CastSettingJobConditionsController',["$scope", "$http", "$window", "$modal", "errorHandler", "castGenreValue", "prefectureGroupValue", "profileEditResource",
		function($scope, $http, $window, $modal, errorHandler, castGenreValue, prefectureGroupValue, profileEditResource){
			var ctrl = this;
			ctrl.castGenreValue = castGenreValue;
			ctrl.prefectureGroupValue = prefectureGroupValue;

			// キャストジャンル
			ctrl.searchGenre = {};
			for (var key in castGenreValue) {
				ctrl.searchGenre[key] = false;
			}

			//キャストジャンル初期化
			ctrl.initGenreList = function(castGenreIdList) {
				for (var i = 0; i < castGenreIdList.length; i++) {
					for (var key in ctrl.searchGenre) {
						if (castGenreIdList[i] == key) {
							ctrl.searchGenre[key] = true;
						}
					}
				}
			}

			//キャストジャンル選択
			ctrl.selectCastGenre = function(index) {
				ctrl.searchGenre[index] = !ctrl.searchGenre[index];
			}

			// お仕事希望エリア
			ctrl.workPrefectures = {};
			ctrl.isSelectWorkPrefectures = false;
			for (var key in prefectureGroupValue) {
				ctrl.workPrefectures[parseInt(key) + 1] = false;
			}

			// お仕事希望エリア初期化
			ctrl.initWorkPrefectures = function(workPrefectureIds) {
				var array = workPrefectureIds.split(',');
				for (var i = 0; i < array.length; i++) {
					if (array[i] == 1) {
						ctrl.workPrefectures[i + 1] = true;
						ctrl.isSelectWorkPrefectures = true;
					}
				}
			}
			
			// お仕事希望エリア選択
			ctrl.selectWorkPrefectures = function(index) {
				ctrl.workPrefectures[index] = !ctrl.workPrefectures[index];
				ctrl.isSelectWorkPrefectures = false;
				for (var key in ctrl.workPrefectures) {
					if (ctrl.workPrefectures[key] == true) {
						ctrl.isSelectWorkPrefectures = true;
					}
				}
			}

			// 保存
			ctrl.save = function(form, cast) {
				// キャストジャンル設定
				var castGenreIdList = [];
				for (var key in ctrl.searchGenre) {
					if (ctrl.searchGenre[key]) {
						castGenreIdList.push(key);
					}
				}
				console.log(castGenreIdList);
				cast.castGenreIdList = castGenreIdList;

				//お仕事希望エリアの値を格納
				var activeWorkPrefectures = [];
				for (var key in ctrl.workPrefectures) {
					if (ctrl.workPrefectures[key]) {
						activeWorkPrefectures.push('1');
					} else {
						activeWorkPrefectures.push('0');
					}
				}
				cast.wishWorkPrefectureId = activeWorkPrefectures.join(',');

				// 入力エラーがある場合はエラーモーダル表示
				if (castGenreIdList.length == 0 || !ctrl.isSelectWorkPrefectures) {
					//エラー判定を初期化
					form.castGenreList = false;
					form.workPrefectures = false;
					if (castGenreIdList.length == 0) {
						form.castGenreList = true;
					}
					if (!ctrl.isSelectWorkPrefectures) {
						form.workPrefectures = true;
					}
					ctrl.openAlertModal(form);
				} else {

					profileEditResource.save(cast,function (data) {
						ctrl.openModal();
					}, function (err) {
						errorHandler.castUiHandle(err);
						console.log(err);
					});
				}
			}

			//画面遷移用
			ctrl.changePage = function (path) {
				$window.location.pathname = path;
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
							return angular.copy('お仕事希望条件を更新しました。');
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
	}]);
})();
