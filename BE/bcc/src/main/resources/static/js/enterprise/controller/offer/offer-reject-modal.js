(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('OfferRejectModalController', ['$modalInstance', '$scope', '$timeout', 'offer', 'status', 'offerRejectResource', 'offerNominationResource', '$window', '$modal', 'errorHandler', 'bootstrapModal',
		function($modalInstance, $scope, $timeout, offer, status, offerRejectResource, offerNominationResource, $window, $modal, errorHandler, bootstrapModal) {
            var ctrl = this;
            ctrl.offer = offer;
            ctrl.status = status;
			ctrl.isReject = false;
            ctrl.isRejectBtnEnabled = false;

			ctrl.nowDate = new Date();


			// 初期化
			ctrl.init = function() {
				ctrl.reject = {
					offerId: ctrl.offer.id,
					rejectType: 0,
					freeText: "",
					reOfferRejectFlg: 0,
					preferredDate1: null,
					preferredTimeType1: 0,
					preferredDate2: null,
					preferredTimeType2: 0,
					scheduleUndecidedFlg: 0,
					lowestAmount: null,
					contractPeriodFlg: 0,
					contractContentFlg: 0,
					workAreaFlg: 0,
					otherFlg: 0,
					contractExpirationDate: null,
					clientNotificationFlg: 1
				};
				ctrl.rejectTypeList = [
					{value: 0 ,text: "選択してください" },
					{value: 1 ,text: "スケジュール" },
					{value: 2 ,text: "掲示報酬" },
					{value: 3 ,text: "契約内容" },
					{value: 4 ,text: "他社との契約" },
					{value: 5 ,text: "企画趣旨" },
					{value: 6 ,text: "その他" }
				];
				ctrl.datetimeTypeList = [
					{value: 0 ,text: "時間を選択"},
					{value: 1 ,text: "時間指定なし"},
					{value: 2 ,text: "6時〜12時"},
					{value: 3 ,text: "12時〜18時"},
					{value: 4 ,text: "18時〜24時"},
				];
            };
            
			// 「断る」ボタン　活性条件判定
			ctrl.checkRejectBtnEnabled = function() {
				switch(ctrl.reject.rejectType){
					case 0:
						ctrl.isRejectBtnEnabled = false;
						break;
					case 1:
						// 拒否種別「スケジュール」かつ「希望日程変更」が選択されている場合
						// 第一希望の情報が入力されていない場合はボタン非活性
						if((ctrl.reject.scheduleUndecidedFlg == 1) || (ctrl.reject.scheduleUndecidedFlg == 0 && ctrl.reject.preferredDate1 != null && ctrl.reject.preferredTimeType1 > 0)){
							ctrl.isRejectBtnEnabled = true;
						}else{
							ctrl.isRejectBtnEnabled = false;
						}
						break;
					case 2:
						// 拒否種別「提示金額」の場合
						// 最低希望金額が入力されていない場合はボタン非活性
						if(ctrl.reject.lowestAmount == null || ctrl.reject.lowestAmount <= 0){
							ctrl.isRejectBtnEnabled = false;
						}else{
							ctrl.isRejectBtnEnabled = true;
						}
						break;
					case 4:
						// 拒否種別「他社との契約」の場合
						// 契約満了日が入力されていな場合はボタン非活性
						if(ctrl.reject.contractExpirationDate == null){
							ctrl.isRejectBtnEnabled = false;
						}else{
							ctrl.isRejectBtnEnabled = true;
						}
						break;
					default:
						ctrl.isRejectBtnEnabled = true;
						break;
				}
			}

			// 「断る」ボタン　監視
			$scope.$watchGroup([
				'ctrl.reject.rejectType',
				'ctrl.reject.preferredDate1',
				'ctrl.reject.preferredTimeType1',
				'ctrl.reject.scheduleUndecidedFlg',
				'ctrl.reject.contractExpirationDate',
				'ctrl.reject.lowestAmount'
			],function(newValue, oldValue){
				ctrl.checkRejectBtnEnabled();
			});

            // キャンセル
            ctrl.dismiss = function () {
				if(ctrl.isReject) $window.location.reload();
                $modalInstance.dismiss();
			}
                
            ctrl.datePicker = function($event, openFlag){
                // カレンダーUIの設定
                $event.preventDefault();
                $event.stopPropagation();
                $timeout(function () {
                    ctrl[openFlag] = !ctrl[openFlag];
                });
            }
			
            // Offerステータス更新
            ctrl.changeStatus = function (offerId, status) {
                const offerStatus = parseInt(status, 10);
				offerNominationResource.updateStatus({ id: offerId, status: offerStatus }, function (data) {
					ctrl.isReject = true;
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
            };
			
			// 断る
			ctrl.save = function () {

				if(ctrl.isRejectBtnEnabled == false) return;
				
				bootstrapModal.confirm('オファーを「断る」で回答します。よろしいですか？').result.then(function () {
					// 指名案件　拒否情報追加
					offerRejectResource.addReject({
						form: ctrl.reject,
						castId: ctrl.offer.receiverId
					},function (data) {
						if(data.result == true){
							// Offerステータス更新
							ctrl.changeStatus(ctrl.reject.offerId, ctrl.status);
						}else{
							bootstrapModal.castUiAlert('リクエストの内容が不正です。', 'エラーが発生しました', '閉じる').result.then(function () {
							});
						}
					}, function (err) {
						errorHandler.castUiHandle(err);
						console.log(err);
					});
				});

			}

    
        }
    ])
    .config(["datepickerConfig", "datepickerPopupConfig", function (datepickerConfig, datepickerPopupConfig) {
        // カレンダーUIの設定
        angular.extend(datepickerConfig, {
            showWeeks: false,
            formatDay: 'd'
        });

        angular.extend(datepickerPopupConfig, {
            currentText: '今日',
            clearText: 'クリア',
            closeText: '閉じる'
        });
    }]);

})();