(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('SettlementListController', ['$localStorage', '$window', '$timeout', 'errorHandler', '$resource', '$scope', '$modal', '$q', "settlementResource",
		function($localStorage, $window, $timeout, errorHandler, $resource, $scope, $modal, $q, settlementResource) {
			var ctrl = this;

			ctrl.sortColumn = "";

			//▼決済ステータス用
			$scope.$storage = $localStorage.$default({
					job: null
					// newFlag: false
			});

			ctrl.search = {
					column : null,
					value : null
			}
			ctrl.sort = {
					column : null,
					value : null
			}

			ctrl.settlement = {
				type: null,
				status: null
			}

			ctrl.settlementStatus = 0;

			// ページ変換
			// ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
			ctrl.load = function () {
					settlementResource.getPage({
							number: ctrl.page.number - 1,
							size: ctrl.page.size,
							settlementType: (ctrl.settlement.type - 1) == -1 ? null : (ctrl.settlement.type - 1),
							settlementStatus: ctrl.settlementStatus,
							sortColumn: ctrl.sort.column,
							sortOrder: ctrl.order
					}, function (data) {
							ctrl.page = data;
							ctrl.page.number++;
					}, function (err) {
							errorHandler.handle(err);
					});
			}

			//【UIリニューアル】タブ切り替え
			ctrl.loadBySettlementStatus = function(tabCode) {
			    ctrl.settlementStatus = tabCode;
			    ctrl.sort.column = null;
			    ctrl.order = null;
			    ctrl.page.number = 1;
                ctrl.load();
			}

			//降昇順をクリックした時
			ctrl.ascDescOrder = function(sortColumn, order){
			    if (sortColumn == 'status') {
			        order = 'asc';
			    }
				//sortColumnに何か入っているなら、ctrl.sort.columnに入れる。orderも同様。
				if(sortColumn)ctrl.sort.column = sortColumn;
				if(order)ctrl.order = order;
				ctrl.page.number = 1;
				ctrl.load();
			};

			// 検索時設定
			ctrl.search = function () {
					ctrl.page.number = 1;
					ctrl.load();
			}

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

			//【UIリニューアル】決済詳細画面
            ctrl.openDetailPage = function(settlementId, jobToken) {
                    var key = settlementId + '-' + jobToken;
                    var encodedKey = window.btoa(encodeURIComponent(escape(key)));
                    window.location.href = 'client/settlement/detail/' + encodedKey;
            }

						ctrl.openCancelPage = function() {
                    window.location.href = 'client/settlement/cancel';
            }

            //【UIリニューアル】領収証取得
            ctrl.getReceipt = function(settlementId, jobToken) {
                    var key = settlementId + '-' + jobToken;
                    var encodedKey = window.btoa(encodeURIComponent(escape(key)));
                    window.open('client/receipt/' + encodedKey, '_blank');
            }

			// 決済完了報告モーダル・オファー含む分岐
			ctrl.openSettlementFinalReportDetail = function (job) {
					$modal.open({
							templateUrl: 'settlement_finalreport_detail_modal',
							controller: 'SettlementFinalReportDetailController as ctrl',
							size: 'lg',
							resolve: {
									job : function () {
											return angular.copy(job);
									}
							}
					});
			}
			
			ctrl.judgeWorkEnd = function(workEndTime){
				var now = new Date();
				if(now > workEndTime){
					return true;
				}else{
					return false;
				}
			}
			
			ctrl.judgeWorkStart = function(workStartTime) {
				var now = new Date();
				return (now.getTime() > workStartTime) ? true : false;
			}

            //応募者一覧
            ctrl.openSubscriberModal = function(settlement) {
                $modal.open({
                    templateUrl: 'job_subscriber_modal',
                    controller: 'SettlementSubscriberController as ctrl',
                    size: 'lg',
                    resolve: {
                        settlement : function () {
                            return angular.copy(settlement);
                        }
                    }
                });
            }

            //【UIリニューアル】完了報告画面遷移
            ctrl.openJobReportPage = function(jobToken) {
                $timeout(function(){
                    $window.location.pathname = 'client/job/report/' + jobToken;
                },500)
            }

		}
	]);
})();
