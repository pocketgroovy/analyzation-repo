(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('MessageController', ['errorHandler', 'messageResource', '$window', '$scope', '$modal', '$q', 'bootstrapModal', '$localStorage', '$timeout', 'subscriberStatusForClient', 'offerStatusForClient', 'urlSmallService',
		function(errorHandler, messageResource, $window, $scope, $modal, $q, bootstrapModal, $localStorage, $timeout, subscriberStatusForClient, offerStatusForClient, urlSmallService) {
			var ctrl = this;
			var pageNumber = 1; //HBLab 20210114 Default page
			const messageDetailSite = 'client/message/detail/'; //HBLab 20210120 url of message detail site
			ctrl.subscriberStatusForClient = subscriberStatusForClient;
            ctrl.offerStatusForClient = offerStatusForClient;
			ctrl.subscriberSortValue = '0'; //HBLab 20210114 Sort value when init data

            //【UIリニューアル】詳細画面表示時の$localStorage
            $scope.$storage = $localStorage.$default({
				messageListData: null,
				searchType: 1,
				filterData: null
            });

            //HBLab 20210114 Check if searchJob, subscriberSortValue, pageNumber, searchCast in local storage is null or not null, check previous site
            if ($scope.$storage.filterData != null && document.referrer.includes(messageDetailSite)) {
            	ctrl.searchJob = $scope.$storage.filterData.searchJob;
            	ctrl.subscriberSortValue = $scope.$storage.filterData.subscriberSortValue;
				pageNumber = $scope.$storage.filterData.pageNumber == null? 1 : $scope.$storage.filterData.pageNumber;
            	ctrl.searchCast = $scope.$storage.filterData.searchCast;
			}
			$scope.$storage.filterData = null; //Empty storage after use
			//HBLab 2021 end
            
            // 検索対象（1:すべて、2:未送信、3:送信済み）
			ctrl.searchType = $scope.$storage.searchType;
			$scope.$storage.searchType = 1;	//戻す
			
            ctrl.searchByType = function(searchType) {
					ctrl.searchType = searchType;
					ctrl.load();
            }

            //【UIリニューアル】応募者ステータス表示編集
            ctrl.getSubscriberStatusText = function(subscriberStatus, settlementStatus) {
                var status = subscriberStatus;
                if (settlementStatus == 1) {
                    status = 5;
                }
                return ctrl.subscriberStatusForClient[status];
            }

            //【UIリニューアル】メッセージ編集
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

            //【UIリニューアル】日付の差分表示
            ctrl.changeDateFormat = function(value) {
                var date = new Date(value);
                var now = new Date();

                var year = date.getFullYear();
                var month = date.getMonth() + 1;
                var day = date.getDate();
                var nowYear = now.getFullYear();
                var nowMonth = now.getMonth() + 1;
                var nowDay = now.getDate();
                // 今日の場合は、時刻を表示
                if (year == nowYear && month == nowMonth && day == nowDay) {
                    return ("0" + date.getHours()).slice(-2) + ":" + ("0" + date.getMinutes()).slice(-2);
                // 前日以前は「〇日前」を表示
                } else {
                    var diff = now.getTime() - date.getTime();
                    var daysDiff = Math.floor(diff / (1000 * 60 * 60 * 24)) + 1;
                    return daysDiff + "日前";
                }
            }

			// 「検索」ボタン押下時の処理
			ctrl.sortSearch = function() {
					if(ctrl.subscriberSortValue == 0){ ctrl.search.value = null; }
					if(ctrl.page.number == 0){ ctrl.page.number = 1; }
					ctrl.search.value = ctrl.subscriberSortValue;
					ctrl.search.jobName = ctrl.searchJob;
					ctrl.search.castName = ctrl.searchCast;
					ctrl.search.type = ctrl.searchType;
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

			// ページ変換
			// ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
			ctrl.load = function () {
				if(!ctrl.page){
					ctrl.searchPageNumber = pageNumber-1;
					ctrl.searchPageSize = 20;
				} else {
					ctrl.searchPageNumber = ctrl.page.number - 1;
					ctrl.searchPageSize = ctrl.page.size;
				}
				messageResource.getPage({
					number: ctrl.searchPageNumber,
					size: ctrl.searchPageSize,
					//HBLab 20210114 Fill sort data back if sort data not null
					status : ctrl.subscriberSortValue == null? ctrl.search.value : ctrl.subscriberSortValue,
					jobName : ctrl.searchJob == null? ctrl.search.jobName : ctrl.searchJob,
					castName : ctrl.searchCast == null ? ctrl.search.castName : ctrl.searchCast,
					profileCode: ctrl.searchCast == null ? ctrl.search.castName : ctrl.searchCast,
					//HBLab 20210114 end
					sortColumn: ctrl.sort.column,
					searchType: parseInt(ctrl.searchType, 10),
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

            //【UIリニューアル】メッセージ詳細画面
            ctrl.openDetailPage = function(message) {
				$scope.$storage.messageListData = message;
				$scope.$storage.searchType = ctrl.searchType;
				//HBLab 20210114 Save data in storage before open detail page
				$scope.$storage.filterData = {
					'searchJob': ctrl.searchJob,
					'subscriberSortValue': ctrl.subscriberSortValue,
					'searchCast': ctrl.searchCast,
					'pageNumber': ctrl.page.number
				};
				//HBLab 20210114 end
                $timeout(function(){
                    $window.location.pathname = 'client/message/detail/';
                },500)
            };

            //【UIリニューアル】案件詳細画面
            ctrl.openJobDetailPage = function(displayType, job) {
                if (displayType == 1) {
                    $scope.$storage.displayDetailMode = 1;
                } else {
                    $scope.$storage.displayDetailMode = 0;
                }
                $timeout(function(){
                    $window.location.pathname = 'client/job/' + job.jobToken;
                },500)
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

			// 画面遷移
			ctrl.pageChange = function (path) {
					$window.location.pathname = path;
			};

			ctrl.openPage = function (path) {
				$window.open(path,"_blank");
			}
			
			//helpモーダルを生成
            ctrl.openHelpModal = function(){
                bootstrapModal.help('<img src="/images/model/client-icon.png" style="width:100%" alt=""/>',null,"アイコンの説明",0,0).result.then(function () {
                });
            }

            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            }
		}
	]);
})();
