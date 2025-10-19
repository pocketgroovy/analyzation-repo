(function() {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('CastSignUp03Controller', [ '$scope', "$http", "$window", '$modal', '$q', 'resizeImage', 'profileRegist03Resource', 'errorHandler', 'prefectureGroupValue', 'activityValue', 'occupationValue',
			function($scope, $http, $window, $modal, $q, resizeImage, profileRegist03Resource, errorHandler, prefectureGroupValue, activityValue, occupationValue) {
				var ctrl = this;
				ctrl.prefectureGroupValue = prefectureGroupValue;
				ctrl.activityValue = activityValue;
				ctrl.occupationValue = occupationValue;
				ctrl.cast;
				ctrl.invalid = false;
				ctrl.isProfileFileCheck = false;

				ctrl.workPrefectures = {};
				ctrl.isSelectWorkPrefectures = false;
				for (var key in prefectureGroupValue) {
					ctrl.workPrefectures[parseInt(key) + 1] = false;
				}

				ctrl.selectWorkPrefectures = function(index) {
					ctrl.workPrefectures[index] = !ctrl.workPrefectures[index];
					ctrl.isSelectWorkPrefectures = false;
					for (var key in ctrl.workPrefectures) {
						if (ctrl.workPrefectures[key] == true) {
							ctrl.isSelectWorkPrefectures = true;
						}
					}
				}

				ctrl.experiences = {};
				ctrl.isSelectExperiences = false;
				for (var key in activityValue) {
					ctrl.experiences[parseInt(key)] = false;
				}

				ctrl.selectExperience = function(index) {
					ctrl.experiences[index] = !ctrl.experiences[index];
					ctrl.isSelectExperiences = false;
					for (var key in ctrl.experiences) {
						if (ctrl.experiences[key] == true) {
							ctrl.isSelectExperiences = true;
						}
					}
				}

                ctrl.remove = function(inputIdName) {
                    $(inputIdName).remove();

                    if (inputIdName.match(/img1/)) {
                        $scope.bmsImageHash1 = null;
                    }
                    if (inputIdName.match(/img2/)) {
                        $scope.image2 = null;
                    }
                    if (inputIdName.match(/img3/)) {
                        $scope.image3 = null;
                    }
                    if (inputIdName.match(/img4/)) {
                        $scope.image4 = null;
                    }
                };

				// モーダル
				ctrl.openModal = function () {
					$modal.open({
						templateUrl: 'cast_modal',
						controller: 'CastModalController as ctrl',
						size: 'lg',
						resolve: {
							title : function () {
								return angular.copy('本登録が完了しました！');
							},
							text : function() {
								return angular.copy('CLOUDCASTINGへようこそ！\nログイン画面へ戻ります\nはじめての方は募集オファーから参加しましょう！');
							},
							button : function() {
								return angular.copy('閉じる');
							},
							isLogin : function() {
								return angular.copy(true);
							},
							isReload : function() {
								return angular.copy(false);
							},
							sysId : function (){
								if(ctrl.cast.sysId){
									return angular.copy(ctrl.cast.sysId);
								}else {
									return angular.copy(null)
								}
							}
						}
					});
				};

				// 保存
				ctrl.save = function(invalid, cast) {
                    ctrl.isProfileFileCheck = false;

				    var sizeImage1 = 0;
				    var sizeImage2 = 0;
				    var sizeImage3 = 0;
				    var sizeImage4 = 0;

                    // アップロードファイルのファイルサイズチェック(MB換算)
                    if ($scope.bmsImageHash1 != null && $scope.image2 != null) {
                        sizeImage1 = document.getElementById("img1").files[0].size / 1048576;
                        sizeImage2 = document.getElementById("img2").files[0].size / 1048576;
                    }

				    if ($scope.image3 != null && document.getElementById("img3").files.length > 0) {
    				    sizeImage3 = document.getElementById("img3").files[0].size / 1048576;
				    }
				    if ($scope.image4 != null && document.getElementById("img4").files.length > 0) {
    				    sizeImage4 = document.getElementById("img4").files[0].size / 1048576;
				    }

				    if (sizeImage1 > 10.0 || sizeImage2 > 10.0 || sizeImage3 > 10.0 || sizeImage4 > 10.0) {
				        ctrl.invalid = true;
				        ctrl.isProfileFileCheck = true;
				    }

					if (invalid || ctrl.isSelectWorkPrefectures == false || ctrl.isSelectExperiences == false) {
						ctrl.invalid = true;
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

						var originImage1 = document.getElementById("img1").files[0];
						var originImage2 = document.getElementById("img2").files[0];
						var originImage3 = document.getElementById("img3").files[0];
						var originImage4 = document.getElementById("img4").files[0];
						var resizeTask = [];
						var allImage = [];
						if (originImage1 != null && $scope.bmsImageHash1 != null) {
							resizeTask.push(resizeImage.resize(originImage1,originImage1.name,240));
							allImage.push(originImage1);
						}
						if (originImage2 != null && $scope.image2 != null) {
							resizeTask.push(resizeImage.resize(originImage2,originImage2.name,240));
							allImage.push(originImage2);
						}
						if (originImage3 != null && $scope.image3 != null) {
							resizeTask.push(resizeImage.resize(originImage3,originImage3.name,240));
							allImage.push(originImage3);
						}
						if (originImage4 != null && $scope.image4 != null) {
							resizeTask.push(resizeImage.resize(originImage4,originImage4.name,240));
							allImage.push(originImage4);
						}
						//$qを使用して非同期処理を同期処理にする
						$q.all(resizeTask).then(function(resizedImage){
							profileRegist03Resource.regist({cast: cast, images: resizedImage, fullImages: allImage},function (data) {
								ctrl.registed = true;
								window.google_trackConversion({
									google_conversion_id : 857868329,
									google_conversion_language : "en",
									google_conversion_format : "3",
									google_conversion_color : "ffffff",
									google_conversion_label : "oWfSCJ_JrG8QqZCImQM",
									google_remarketing_only : false
								});
								yahoo_report_conversion();
								ctrl.openModal();
							}, function (err) {
								errorHandler.castUiHandle(err);
								console.log(err);
							});
						});
					}
				}
	}]);
})();
