(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('OrganizerDetailController', ['$scope', '$modalInstance', '$window', 'errorHandler', 'bootstrapModal', '$modal', 'organizer', 'prefectureValue', 'organizerResource', 'publicationStatus', 'userMemo', 'materialInIndustryValue', 'industryGroupValue',
		function($scope, $modalInstance, $window , errorHandler, bootstrapModal, $modal, organizer, prefectureValue, organizerResource, publicationStatus, userMemo, materialInIndustryValue, industryGroupValue) {
			var ctrl = this;

			ctrl.industryGroupValue = industryGroupValue;
			ctrl.materialInIndustryValue = materialInIndustryValue;
			// ユーザーステータスを取得・格納
			ctrl.publicationStatus = publicationStatus;
			// 都道府県の一覧データを取得 //// 都道府県から 全国を削除
			ctrl.prefectureValue = prefectureValue;
			delete ctrl.prefectureValue[0];
			// 引き継いだ値を取得・格納
			ctrl.organizer = organizer.organizer;
			//clear cache in cloudfront when change image
			if (ctrl.organizer != null && ctrl.organizer.castListImg != null) {
				ctrl.organizer.castListImg = ctrl.organizer.castListImg + "?v=" + Math.floor((Math.random() * 100) + 1);
			}
			ctrl.role = organizer.adminRole;
			ctrl.userMemo = userMemo.info;


			if (ctrl.organizer.industryGroup && ctrl.organizer.industryType) {
				ctrl.industryType = ctrl.industryGroupValue[ctrl.organizer.industryGroup - 1].hasIndustryType.find(e => e.id = ctrl.organizer.industryType).name;
				ctrl.industryGroup = ctrl.industryGroupValue[ctrl.organizer.industryGroup - 1].industryGroupName;
			}
			if (ctrl.organizer.materialInIndustry) {
				ctrl.materialInIndustry = ctrl.materialInIndustryValue[ctrl.organizer.materialInIndustry - 1].value;
			}
			
			//振込口座登録モーダル表示
			ctrl.openSettingBankModal = function (organizer, adminRole) {
				ctrl.dismiss();
				$modal.open({
					templateUrl: 'organizer_setting_invoice_modal',
					controller: 'OrganizerInvoiceEditController as ctrl',
					size: 'lg',
					backdrop: 'static',
					resolve: {
						organizer : function () {
							return {
								organizer : ctrl.organizer,
								adminRole: ctrl.role
							}
						}
					}
				});
			};

			// オーガナイザー情報編集
			ctrl.openEditModal = function (organizer, adminRole) {
				ctrl.dismiss();
				$modal.open({
					templateUrl: 'organizer_edit_modal',
					controller: 'OrganizerEditController as ctrl',
					size: 'lg',
					backdrop: 'static',
					resolve: {
					  organizer : function () {
							return {
								organizer : angular.copy(organizer),
								adminRole : adminRole,
								castListImg: angular.copy(ctrl.organizer.castListImg)
							}
						},
					  userMemo : function () {
						  return {
							  info: angular.copy(ctrl.userMemo)
						  }
					  }
					}
				});
			};

            // 削除
            ctrl.delete = function() {
        		delete ctrl.organizer.password;
            	ctrl.organizer.deleteFlag = true;
            	organizerResource.edit(ctrl.organizer, function (data) {
                    bootstrapModal.alert('オーガナイザーを削除しました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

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
								userId : ctrl.organizer.id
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

			document.addEventListener('click', function handleClickOutsideBox(event) {
				const box = document.getElementById('popup');
				const openModal = document.getElementById('open-confirm-modal');
				const closeModal = document.getElementById('close-modal');

				if ((box.contains(event.target) || openModal.contains(event.target)) && !closeModal.contains(event.target)) {
					box.style.display = 'block';
				} else {
					box.style.display = 'none';
				}
			});
		}
	]);
})();