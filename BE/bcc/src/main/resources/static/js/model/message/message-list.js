(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('MessageListController',["$scope", "$rootScope", "$filter", "errorHandler", "$modal", "$location", "$window", "offerStatusForCast", "subscriberStatusForCast", "messageListLightResource",
		function($scope, $rootScope, $filter, errorHandler, $modal, $location, $window, offerStatusForCast, subscriberStatusForCast, messageListLightResource){
		var ctrl = this;

		// 検索対象（1:すべて、2:未送信、3:送信済み）
		ctrl.searchType = 1; // 初期値 1:すべて

		ctrl.sort = {
				column : null,
				value : null
		};

		ctrl.dateNow = new Date();

		// ページ変換
		// ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
		ctrl.load = function () {
			messageListLightResource.getPage({
				number: ctrl.page.number - 1,
				size: ctrl.page.size,
				searchType : ctrl.searchType,
				sortColumn : ctrl.sort.column,
				order : ctrl.sort.value
			}, function (data) {
				ctrl.page = data;
				ctrl.page.number++;
			}, function (err) {
				errorHandler.castUiHandle(err);
			});
		};

		// タブ切り替え時の検索
		ctrl.searchByType = function(searchType) {
			ctrl.page.number = 1;
			ctrl.searchType = searchType;
			ctrl.load();
		}

		// ソート時設定
		ctrl.sort = function (value) {
			ctrl.page.number = 1;
			ctrl.sort.column = $scope.messageStatus ? "clientId" : null;
			ctrl.sort.value = ctrl.sort.value == "asc";
			ctrl.load();
		};

		ctrl.displayStatusText = function(dto) {
			var statusArea = document.getElementById('job_' + dto.jobId);
            var statusElem = angular.element(statusArea);
			var status;
			if (dto.jobType == 0) {
				status = dto.subscriberStatus;
				//募集で、合格かつ未決済の場合は、「クライアント検討中」
				if (dto.subscriberStatus == 2 && dto.settlementStatus == 0) {
					status = 3;
				} else if (dto.subscriberStatus == 2) {
					statusElem.addClass('orange');
				} else if (dto.subscriberStatus == 4) {
					statusElem.addClass('gray');
				}
				return subscriberStatusForCast[status];
			} else {
				status = dto.status;
				if (status == 6 || status == 8 || status == 9 ||status == 10) {
					statusElem.addClass('orange');
				} else if (status == 2 || status == 3 || status == 4) {
					statusElem.addClass('gray');
				}
				if (status === 6 && dto.recruitmentEndDatetime < ctrl.dateNow) {
					return "回答期限切れ";
				}
				return offerStatusForCast[status];
			}
		}

		// 案件名編集
		ctrl.adjustJobTitle = function(text) {
			if (text.length > 30) {
				return text.substr(0, 30) + "...";
			} else {
				return text;
			}
		}

		// メッセージ編集
		ctrl.adjustMessageText = function(text) {
			//テキスト整形
			if (text != null) {
				if (text.length > 30) {
					return text.substr(0, 30) + "...";
				} else {
					return text;
				}
			} else {
				return "＊添付ファイル";
			}
		}

		// 日付表示
		ctrl.changeDateFormat = function(value) {
			var date = new Date(value);
			return date.getFullYear() + "/" + (date.getMonth() + 1) + "/" + date.getDate();
		}

		// メッセージ詳細画面
		ctrl.openDetailModal = function (message) {
			if (message.subscriberId != null && message.subscriberId != 0) {
				$window.location.pathname = '/cast/message/job/' + message.subscriberId;
			} else {
				$window.location.pathname = '/cast/message/offer/' + message.id;
			}
		}

		// 案件詳細画面
		ctrl.openJobDetailModal = function (message) {
			if (message.jobType == 0) {
				$window.location.pathname = '/cast/job/' + message.jobToken;
			} else {
				$window.location.pathname = '/cast/offer/' + message.offerToken;
			}
		}

			/**
			 * エンタープライズ用メッセージ
			 *
			 * @param senderId
			 * @param receiverId
			 */
			ctrl.openEnterpriseMessage = function(enterpriseUserId, castUserId) {
				$window.location.pathname = '/cast/enterprise/message/' + enterpriseUserId + '/' + castUserId;
			}

  }]);
})();
