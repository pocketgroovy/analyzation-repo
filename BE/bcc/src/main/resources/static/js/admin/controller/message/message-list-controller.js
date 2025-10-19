(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('MessageController', ['errorHandler', 'messageResource', 'jobResource', '$window', '$scope', '$modal', '$q', 'subscriberStatus', 'modalResolver', 'urlSmallService',
		function(errorHandler, messageResource, jobResource, $window, $scope, $modal, $q, subscriberStatus, modalResolver, urlSmallService) {
			var ctrl = this;

			ctrl.hintForId = {
					num : /^[0-9０-９]*$/,
					place : "完全一致",
					checkStr: /.*/
			};
			ctrl.searchParamTitle = {
				0:"--",
				1:"ステータス",
				2:"案件名"
			}



      // モックデータ
      ctrl.paymentStatus = {
        0: "未決済",
        1: "決済済み"
      }
      ctrl.paymentStatus = 0;

			// 「検索」ボタン押下時の処理
			ctrl.sortSearch = function() {
					if(ctrl.subscriberSortValue == 0){ ctrl.search.value = null; }
					if(ctrl.page.number == 0){ ctrl.page.number = 1; }
					ctrl.search.value = ctrl.subscriberSortValue;
					ctrl.search.jobName = ctrl.searchjob;
					ctrl.search.castName = ctrl.searchCast;
					ctrl.search.jobId = ctrl.searchJobId;
					ctrl.search.profileCode = ctrl.searchProfileCode;
					ctrl.sort.column = null;
					ctrl.sort.value = null;
					ctrl.load();
					};

			ctrl.search = {
					column : null,
					value : null
			};

			ctrl.sort = {
					column : null,
					value : null
			};

			// js/client/value/配下のJSから取得
			var subscriberStatusMessageVer=[];
			subscriberStatusMessageVer[0] = '--';
			subscriberStatusMessageVer[1] = '検討中';
			subscriberStatusMessageVer[2] = '成立 決済待ち';
			subscriberStatusMessageVer[3] = '成立 決済完了';

			ctrl.subscriberStatus = subscriberStatusMessageVer;

			// ページ変換
			// ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
			ctrl.load = function () {
				messageResource.getPage({
					number: ctrl.page.number - 1,
					size: ctrl.page.size,
					status : ctrl.search.value,
					jobName : ctrl.search.jobName,
					castName : ctrl.search.castName,
					jobId : ctrl.search.jobId,
					profileCode : ctrl.search.profileCode,
					sortColumn: ctrl.sort.column,
					order: ctrl.sort.value
				}, function (data) {
					ctrl.page = data;
					ctrl.page.number++;
				}, function (err) {
					errorHandler.handle(err);
				});
			};

			// メッセージ詳細画面
			ctrl.openDetailModal = function (message) {
				// 現在のページ番号を取得
				if(ctrl.page.number == 0) {
					ctrl.pageNumber = 1;
				} else if(ctrl.page.number >= 1) {
					ctrl.pageNumber = ctrl.page.number;
				}

				var instance = $modal.open({
					templateUrl: 'message_details_modal',
					controller: 'MessageDetailsController as ctrl',
					size: 'lg',
					resolve: {
						message : function () {
							return angular.copy(message);
						}
					}
				});
				instance.result.then(function(){
					ctrl.page.number = ctrl.pageNumber;
					ctrl.load();
				}, function(){
					ctrl.page.number = ctrl.pageNumber;
					ctrl.load();
				});
			};

			// 案件詳細画面
			ctrl.openJobDetailModal = function (message) {
				$modal.open({
					templateUrl: 'job_detail_modal',
					controller: 'JobDetailController as ctrl',
					size: 'lg',
					resolve: {
						job : function () {
							return angular.copy(message.job);
						}
					}
				});
			};

			// 応募者詳細
			ctrl.openSubscriberDetailModal = function (message) {
				var editData = angular.copy(message);
				editData.nickname = editData.subscriberNickname;
				editData.firstName = editData.subscriberFirstName;
				editData.lastName = editData.subscriberLastName;

				delete editData.subscriberNickname;
				delete editData.subscriberFirstName;
				delete editData.subscriberLastName;

				$modal.open({
					templateUrl: 'subscriber_detail_modal',
					controller: 'SubscriberDetailController as ctrl',
					size: 'lg',
					resolve: {
						subscriber : function () {
							return {
								subscriber : editData,
								noReload : false
							}
						}
					}
				});
			};

			// 並べ替え時設定
			ctrl.sort = function (sortColumn,value) {
				ctrl.page.number = 1;
				ctrl.sort.column = sortColumn;
				ctrl.sort.value = value;

				ctrl.load();
			};


			// クリア時設定
			ctrl.clear = function () {
				ctrl.search.column = null;
				ctrl.search.value = null;
				ctrl.search.jobName = null;
				ctrl.search.castName = null;
				ctrl.sort.column = null;
				ctrl.sort.value = null;
				ctrl.page.number = 1;
				ctrl.load();
			};

			// 判定画面(募集)
			ctrl.openDecisionModal = function (subscriber) {
				var pageValue = [ctrl.page.number, 20];
				//メッセージ一覧から更新する場合のみ
				if(!subscriber.id && subscriber.subscriberId)subscriber.id = subscriber.subscriberId;
				$modal.open({
					templateUrl: 'subscriber_decision_modal',
					controller: 'SubscriberDecisionController as ctrl',
					size: 'lg',
					resolve: {
						subscriber : function () {
							return {
								subscriber : angular.copy(subscriber),
								noReload : true
							}
						}
					}
				}).result.then(function(){
					ctrl.load();
				});
			};

			// 判定画面(指名)
			ctrl.openOfferDecisionModal = function (offer) {
				var pageValue = [ctrl.page.number, 20];
				//メッセージ一覧から更新する場合のみ
				if(!offer.id && offer.offerId)offer.id = offer.offerId;
				$modal.open({
					templateUrl: 'offer_decision_modal',
					controller: 'OfferDecisionController as ctrl',
					size: 'lg',
					resolve: {
						offer : function () {
							return {
								offer : angular.copy(offer),
								noReload : true
							}
						}
					}
				}).result.then(function(){
					ctrl.load();
				});
				
			};

			// 画面遷移
			ctrl.pageChange = function (path) {
					$window.location.pathname = path;
			};

			ctrl.openProfilePage = function(path){
				var domain = window.location.hostname;
				if(domain == "localhost")domain += ":8080";
				ctrl.castBijinProfile = window.location.protocol + "//" + domain + path;
				$window.open(ctrl.castBijinProfile,"_blank");
			};

            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            };
		}
	]);
})();
