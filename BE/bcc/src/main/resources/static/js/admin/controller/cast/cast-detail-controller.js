(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CastDetailController',
        ["$scope",'$timeout','$modalInstance', 'bootstrapModal', 'cast', 'modelRejectResource', 'prefectureValue', '$q', '$window', '$modal', 'castGenreValue', 'birthplaceValue', 'castDisplayPriorityValue', 'urlSmallService', 'modelExtendWebsiteResource', 'countryValue', 'userMemo',
        function($scope,$timeout,$modalInstance, bootstrapModal, cast, modelRejectResource, prefectureValue, $q, $window, $modal, castGenreValue, birthplaceValue, castDisplayPriorityValue, urlSmallService, modelExtendWebsiteResource, countryValue, userMemo) {
            var ctrl = this;

            //cast-list-controllerから受け渡し
            ctrl.cast = cast.cast;
			ctrl.role = cast.adminRole;
            ctrl.nowDate = new Date();
            ctrl.countryValue = countryValue;
            ctrl.userMemo = userMemo.info;
            //clear cache in cloudfront when change image
            if (!ctrl.cast.bmsImageHash1) {
            	ctrl.cast.bmsImageHash1 = null;
            }
            if (!ctrl.cast.image2) {
            	ctrl.cast.image2 = null;
            }
            if (!ctrl.cast.image3) {
            	ctrl.cast.image3 = null;
            }
            if (!ctrl.cast.image4) {
            	ctrl.cast.image4 = null;
            }
            if (ctrl.cast.bmsImageHash1 != null){
            	ctrl.cast.bmsImageHash1= ctrl.cast.bmsImageHash1 + "?v=" + Math.floor((Math.random() * 100) + 1);
            }
            if (ctrl.cast.image2 != null){
            	ctrl.cast.image2 = ctrl.cast.image2 + "?v=" + Math.floor((Math.random() * 100) + 1);
            }
            if (ctrl.cast.image3 != null){
            	ctrl.cast.image3 = ctrl.cast.image3 + "?v=" + Math.floor((Math.random() * 100) + 1);
            }
            if (ctrl.cast.image4 != null){
            	ctrl.cast.image4 = ctrl.cast.image4 + "?v=" + Math.floor((Math.random() * 100) + 1);
            }

            // js/admin/value/配下のJSから取得
            ctrl.prefecture = prefectureValue;
            ctrl.cast.extendWebsite = [];

			modelExtendWebsiteResource.getWebsites({modelId : ctrl.cast.userId}, function (data) {
				data.websites.forEach(function (website) {
					ctrl.cast.extendWebsite.push(website);
				});
				for (let i = data.websites.length; i < 5; i++) {
					let dumpWebsite = {
						id: 0,
						modelId: null,
						websiteTitle: null,
						url: null,
						followerCount: null
					};
					ctrl.cast.extendWebsite.push(dumpWebsite);
				}
			});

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

			// 出身地表示
            ctrl.getBirthplace = function(code){
                for (var index in birthplaceValue) {
                	if (birthplaceValue[index].key == code) {
                		return birthplaceValue[index].value;
                	}
                }
            }

            // 表示優先度表示
            ctrl.getPriority = function(code){
                for (var index in castDisplayPriorityValue) {
                	if (castDisplayPriorityValue[index].key == code) {
                		return castDisplayPriorityValue[index].value;
                	}
                }
            }

            ctrl.editMessageTitle = "キャスト編集";
            ctrl.editMessage = "キャストを編集します。よろしいですか？";
            
            ctrl.deleteMessageTitle = "キャスト削除";
            ctrl.deleteMessage = "キャストを削除します。よろしいですか？";

            // キャスト編集
            ctrl.edit = function(cast) {
            	$modal.open({
					templateUrl: 'model_edit_modal',
					controller: 'ModelEditController as ctrl',
					size: 'lg',
					resolve: {
						model : function () {
							return angular.copy(cast);
						}
					}
				}).result.then(
					function() {
						$modalInstance.close();
					}
				);
            };
            
			// キャストデータ無効化
			ctrl.ModelRejectStatus = function(modelId){
				modelRejectResource.modelReject({
					id: modelId
				},
				function(data){
					bootstrapModal.alert('指定されたキャストを削除しました。').result.then(function(){
						$modalInstance.dismiss();
						$window.location.reload();
					});
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
			};

            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            }
            

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

			ctrl.openMemoModal = function () {
				$modal.open({
					templateUrl: 'user_memo_modal',
					controller: 'UserMemoModalController as ctrl',
					size: 'lg',
					resolve: {
						userId : function () {
							return {
								userId : ctrl.cast.userId
							}
						},
						userMemo: function () {
							return {
								info : angular.copy(ctrl.userMemo)
							}
						}
					}
				});
			}

			ctrl.openSettingCastBankAccountModal = function () {
				ctrl.dismiss();
				$modal.open({
					templateUrl: 'setting_bank_account_modal',
					controller: 'SettingBankAccountModalController as ctrl',
					size: 'lg',
					resolve: {
						model : function () {
							return {
								userId : ctrl.cast.userId,
								agencyCode: ctrl.cast.agencyCode,
								organizerId: ctrl.cast.organizerId,
								cast: ctrl.cast,
								adminRole: ctrl.role
							};
						},
					}
				});
			};

			document.addEventListener('click', function handleClickOutsideBox(event) {
				const box = document.getElementById('popup');
				const openModal = document.getElementById('open-confirm-modal');
				const closeModal = document.getElementById('close-modal');

				if (box) {
					if ((box.contains(event.target) || openModal.contains(event.target)) && !closeModal.contains(event.target)) {
						$scope.$apply(function () {
							if (ctrl.cast.organizerId) {
								box.style.display = 'none';
								ctrl.openSettingCastBankAccountModal();
							} else {
								box.style.display = 'block';
							}
						})
					} else {
						box.style.display = 'none';
					}
				}
			});
	}]);
})();
