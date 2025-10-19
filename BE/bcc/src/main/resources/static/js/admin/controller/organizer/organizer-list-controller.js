(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('OrganizerListController',
		['errorHandler', '$scope', '$modal', '$q',  'organizerResource', 'userMemoResource',
		function(errorHandler, $scope, $modal, $q, organizerResource, userMemoResource) {
			var ctrl = this;

            var domain = window.location.hostname;
            if(domain == "localhost")domain += ":8080";
            ctrl.castIntroductionUrl = window.location.protocol + "//" + domain + "/cast/public/register/agency?code=";

			ctrl.searchval = {
					organizerName : null,
					agentCode : null
			};

			ctrl.sort = {
					column : null,
					value : null
			};

            ctrl.check = {
            		organizerSelected : null,
            		agentcodeSelected : null
            }

            ctrl.hintForId = {
                	place : "部分一致"
            }

			// ページ変換
			// ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
			ctrl.load = function () {
				organizerResource.getPage({
					number: ctrl.page.number - 1,
					size: ctrl.page.size,
					organizerName : ctrl.searchval.organizerName,
					agentCode : ctrl.searchval.agentCode,
					sortColumn: ctrl.sort.column,
					order: ctrl.sort.value
				}, function (data) {
					ctrl.page = data;
					ctrl.page.number++;
				}, function (err) {
					errorHandler.handle(err);
				});
			};

			// 検索時設定
			ctrl.search = function () {
				ctrl.searchval.organizerName =　ctrl.check.organizerSelected ? ctrl.searchText : null;
				ctrl.searchval.agentCode = ctrl.check.agentcodeSelected ? ctrl.searchText : null;
				ctrl.sort.column = null;
				ctrl.sort.value = null;
				ctrl.page.number = 1;
				ctrl.load();
			};

            // ソート時設定
            ctrl.sort = function (sortColumn,value) {
                ctrl.sort.column = sortColumn;
                ctrl.sort.value = value;
                ctrl.page.number = 1;
                ctrl.load();
            };

			// クリア時設定
			/* ctrl.clear = function () {
				ctrl.search.column = null;
				ctrl.search.value = null;
				ctrl.sort.column = null;
				ctrl.sort.value = null;
				ctrl.job.keyword = null;
				ctrl.page.number = 1;
				ctrl.load();
			}; */

			// 新規登録
			ctrl.openCreateModal = function (oraganizer) {
				$modal.open({
					templateUrl: 'organizer_create_modal',
					controller: 'OrganizerCreateController as ctrl',
					size: 'lg',
					backdrop: 'static',
					resolve: {
					  addOraganizer : function () {
							angular.copy(oraganizer);
						}
					}
				});
			};

			ctrl.openDetailModal = function (organizer, adminRole) {
				userMemoResource.get({userId: organizer.id},
					function (data) {
						$modal.open({
							templateUrl: 'organizer_detail_modal',
							controller: 'OrganizerDetailController as ctrl',
							size: 'lg',
							resolve: {
								organizer: function () {
									return {
										organizer: angular.copy(organizer),
										adminRole: adminRole
									}
								},
								userMemo: function () {
									return {
										info: angular.copy(data.userMemo)
									}
								}
							}
						});
					})
			};

			// ctrl.change = function () {
			//     ctrl.hintForId.place = ctrl.job.item == 'id' ? '完全一致' : '部分一致'

			//     if(ctrl.job.item == 'id' && !angular.isNumber(ctrl.job.keyword)) {
			//         ctrl.job.keyword = '';
			//     }
			// }
		}
	]);
})();