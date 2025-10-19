(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('reportListController', ['errorHandler', 'reportResource', 'jobResource', '$scope', '$modal', 'prefectureValue', '$q', 'jobUtilService', 'clientUtilService',
        function(errorHandler, reportResource, jobResource, $scope, $modal, prefectureValue, $q, jobUtilService, clientUtilService) {
            var ctrl = this;
            
            ctrl.modelDefaultFlag = false;
			ctrl.talentDefaultFlag = false;
			
            ctrl.init = function(page, defaultFlag){
            	ctrl.castReportPage = page;
				ctrl.clientReportPage = page;
            	defaultFlag = 0;
            	if(defaultFlag == 0) {
					//ctrl.defaultCastTabClick();
					ctrl.castDefaultFlag = true;
					ctrl.clientDefaultFlag = false;
					ctrl.castReportPage.number = 1;
				} else if (defaultFlag == 1) {
					ctrl.defaultClientTabClick();
				}
            }

			const searchOptions = ["jobName", "jobId", "clientId"];

            const JOB_TYPE = 0;
            const OFFER_TYPE = 1;

            const CLIENT_TYPE_ID = 1;
            const PRODUCTION_TYPE_ID = 3;
            const AGENCY_TYPE_ID = 8;

			ctrl.hintForId = {
				num   : /^[0-9０-９]*$/,
				place : "部分一致"
			};

			ctrl.castSearchColumn = {
				jobName  : false,
				profileCode  : false,
				jobId  : false,
				clientId : false,
				value : null
			}

			ctrl.clientSearchColumn = {
				jobName  : false,
				jobId  : false,
				clientId : false,
				value : null
			}

			ctrl.castReportSort = {
				column : null,
				value  : null
			}

			ctrl.clientReportSort = {
				column : null,
				value  : null
			}
            
            // 初期タブをキャストタブに変更
			ctrl.defaultCastTabClick = function(){
				ctrl.castDefaultFlag = true;
				ctrl.clientDefaultFlag = false;
				ctrl.castReportPage.number = 1;
				ctrl.castTabClick();
			}
			// 初期タブをクライアントタブに変更
			ctrl.defaultClientTabClick = function(){
				ctrl.castDefaultFlag = false;
				ctrl.clientDefaultFlag = true;
				ctrl.clientReportPage.number = 1;
				ctrl.clientTabClick();
			}
			
			
			// キャストタブクリック時の処理
			ctrl.castTabClick = function(){
				ctrl.castDefaultFlag = true;
				ctrl.clientDefaultFlag = false;
				ctrl.castReportPage.number = 1;
				ctrl.castSearchColumn.jobName = false;
				ctrl.castSearchColumn.profileCode = false;
				ctrl.castSearchColumn.jobId = false;
				ctrl.castSearchColumn.clientId = false;
				ctrl.castSearchColumn.value = null;
				ctrl.castReportLoad();
			}

			// クライアントタブクリック時の処理
			ctrl.clientTabClick = function(){
				ctrl.castDefaultFlag = false;
				ctrl.clientDefaultFlag = true;
				ctrl.clientReportPage.number = 1;
				ctrl.clientSearchColumn.jobName = false;
				ctrl.clientSearchColumn.jobId = false;
				ctrl.clientSearchColumn.clientId = false;
				ctrl.clientSearchColumn.value = null;
				ctrl.clientReportLoad();
			}
			
			// キャスト詳細画面
			ctrl.openDetailCast = function(report, adminRole) {
				$modal.open({
                    templateUrl: 'cast_report_detail_modal',
                    controller: 'CastReportDetailController as ctrl',
                    size: 'lg',
                    resolve: {
						report : function () {
							return {
								report: angular.copy(report),
								adminRole: adminRole
							}
                        }
                    }
                });
			};

			// 詳細画面
			ctrl.openJobDetailModal = function (jobId) {
				jobResource.getJobById({
					id: jobId
				}, function (data) {
					$modal.open({
						templateUrl: 'job_detail_modal',
						controller: 'JobDetailController as ctrl',
						size: 'lg',
						resolve: {
							job : function () {
								return angular.copy(data);
							}
						}
					});
				})
			};

			// 詳細画面
			ctrl.openClientReportListModal = function (job, settlementOrderId, adminRole) {
				$modal.open({
					templateUrl: 'client_report_list_detail_modal',
					controller: 'ClientReportListController as ctrl',
					size: 'lg',
					resolve: {
						job : function () {
							return {
								job: angular.copy(job),
								adminRole: adminRole
							}
						},
						settlementOrderId : function () {
							return angular.copy(settlementOrderId);
						}
					}
				});
			};

			// ページ変換
			// ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
			ctrl.castReportLoad = function () {
				// 案件IDの有効性チェック（OF|JB|PJ|PO|AJ|AOxxxxxxx）
				if (ctrl.castSearchColumn.jobId) {
					if (jobUtilService.isAvailableJobId(ctrl.castSearchColumn.value)) {
						ctrl.castSearchColumn.value = jobUtilService.extractJobId(ctrl.castSearchColumn.value);
					}
				}
				
				// クライアントIDの有効性チェック（CCｘｘｘｘｘｘ）
				if (ctrl.castSearchColumn.clientId) {
					if (clientUtilService.isAvailableClientId(ctrl.castSearchColumn.value)) {
						ctrl.castSearchColumn.value = clientUtilService.extractClientId(ctrl.castSearchColumn.value);
					}
				}
				
				reportResource.getCastReportPage({
					number      : ctrl.castReportPage.number - 1,
					size        : ctrl.castReportPage.size,
					jobName    : ctrl.castSearchColumn.jobName,
					profileCode    : ctrl.castSearchColumn.profileCode,
					jobId : ctrl.castSearchColumn.jobId,
					clientId    : ctrl.castSearchColumn.clientId,
					searchValue : ctrl.castSearchColumn.value,
					sortColumn  : ctrl.castReportSort.column,
					order       : ctrl.castReportSort.value
				}, function (data) {
					ctrl.castReportPage = data;
					ctrl.castReportPage.number++;
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
			}

			// ページ変換
			// ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
			ctrl.clientReportLoad = function () {

				// 案件IDの有効性チェック（OF|JB|PJ|PO|AJ|AOxxxxxxx）
				if (ctrl.clientSearchColumn.jobId) {
					if (jobUtilService.isAvailableJobId(ctrl.clientSearchColumn.value)) {
						ctrl.clientSearchColumn.value = jobUtilService.extractJobId(ctrl.clientSearchColumn.value);
					}
				}
				
				// クライアントIDの有効性チェック（CCｘｘｘｘｘｘ）
				console.log(ctrl.clientSearchColumn.clientId);
				if (ctrl.clientSearchColumn.clientId) {
					if (clientUtilService.isAvailableClientId(ctrl.clientSearchColumn.value)) {
						ctrl.clientSearchColumn.value = clientUtilService.extractClientId(ctrl.clientSearchColumn.value);
					}
				}
				
				reportResource.getClientReportPage({
					number      : ctrl.clientReportPage.number - 1,
					size        : ctrl.clientReportPage.size,
					jobName    : ctrl.clientSearchColumn.jobName,
					jobId : ctrl.clientSearchColumn.jobId,
					clientId    : ctrl.clientSearchColumn.clientId,
					searchValue : ctrl.clientSearchColumn.value,
					sortColumn  : ctrl.clientReportSort.column,
					order       : ctrl.clientReportSort.value
				}, function (data) {
					ctrl.clientReportPage = data;
					ctrl.clientReportPage.number++;
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
			}

			ctrl.castReportSearch = function () {
				ctrl.castSearchColumn.jobName   = ctrl.castReport.jobName;
				ctrl.castSearchColumn.profileCode   = ctrl.castReport.profileCode;
				ctrl.castSearchColumn.jobId   = ctrl.castReport.jobId;
				ctrl.castSearchColumn.clientId  = ctrl.castReport.clientId;
				ctrl.castSearchColumn.column = ctrl.makeCastColumnName();
				ctrl.castSearchColumn.value = ctrl.castReport.keyword;
				ctrl.castReportSort.column = null;
				ctrl.castReportSort.value = null;
				ctrl.castReportPage.number = 1;

				ctrl.castReportLoad();
			}

			ctrl.checkSearchOption = function (selected) {
				if (option.includes(selected)) return true;
				return false;
			}

			ctrl.clientReportSearchOption = function (selected) {
				ctrl.clientSearchColumn.jobName = false;
				ctrl.clientSearchColumn.jobId = false;
				ctrl.clientSearchColumn.clientId = false;
				if (selected === 'jobName') ctrl.clientSearchColumn.jobName = true;
				if (selected === 'jobId') ctrl.clientSearchColumn.jobId = true;
				if (selected === 'clientId') ctrl.clientSearchColumn.clientId = true;
			}

			// 検索時設定
			ctrl.clientReportSearch = function (selected) {
				ctrl.clientReportSearchOption(selected);
				ctrl.clientSearchColumn.column = ctrl.makeClientColumnName();
				ctrl.clientSearchColumn.value  = ctrl.clientReport.keyword;
				ctrl.clientReportSort.column   = null;
				ctrl.clientReportSort.value    = null;
				ctrl.clientReportPage.number   = 1;

				ctrl.clientReportLoad();
			}

			// ソート時設定
			ctrl.castReportSortDo = function (column, value) {
				ctrl.castSearchColumn.jobName   = ctrl.castReport.jobName;
				ctrl.castSearchColumn.profileCode   = ctrl.castReport.profileCode;
				ctrl.castSearchColumn.jobId   = ctrl.castReport.jobId;
				ctrl.castSearchColumn.clientId  = ctrl.castReport.clientId;
				ctrl.castSearchColumn.column = ctrl.makeCastColumnName();
				ctrl.castSearchColumn.value  = ctrl.castReport.keyword;
				ctrl.castReportSort.column   = column;
				ctrl.castReportSort.value    = value;
				ctrl.castReportPage.number   = 1;

				ctrl.castReportLoad();
			}

			// ソート時設定
			ctrl.clientReportSortDo = function (column, value,selected) {				
				ctrl.clientReportSort.column   = column;
				ctrl.clientReportSort.value    = value;
				ctrl.clientReportPage.number   = 1;

				ctrl.clientReportLoad();
			}

			// クリア時設定
			ctrl.clear = function () {
				location.reload();
			}

			ctrl.makeCastColumnName = function() {
				var rtnTxt = '';
				var txtAnd = ' & ';

				var searchOpt    = [ctrl.castSearchColumn.jobName, ctrl.castSearchColumn.profileCode, ctrl.castSearchColumn.jobId, ctrl.castSearchColumn.clientId];
				var searchOptTxt = ['案件名', 'プロフィールコード', '案件ID', 'クライアントID'];

				for (var i = 0; i < searchOpt.length; i++){
					if (i == 0) {
						if (searchOpt[i]) rtnTxt += searchOptTxt[i];
					} else {
						if (rtnTxt.length > 0 && rtnTxt.substring(rtnTxt.length-txtAnd.length) != txtAnd && searchOpt[i])
							rtnTxt += txtAnd + searchOptTxt[i];
						else if (searchOpt[i])
							rtnTxt += searchOptTxt[i];
					}
				}

				return rtnTxt;
			}

			ctrl.makeClientColumnName = function() {
				var rtnTxt = '';
				var txtAnd = ' & ';

				var searchOpt    = [ctrl.clientSearchColumn.jobName, ctrl.clientSearchColumn.jobId, ctrl.clientSearchColumn.clientId];
				var searchOptTxt = ['案件名', '案件ID', 'クライアントID'];

				for (var i = 0; i < searchOpt.length; i++){
					if (i == 0) {
						if (searchOpt[i]) rtnTxt += searchOptTxt[i];
					} else {
						if (rtnTxt.length > 0 && rtnTxt.substring(rtnTxt.length-txtAnd.length) != txtAnd && searchOpt[i])
							rtnTxt += txtAnd + searchOptTxt[i];
						else if (searchOpt[i])
							rtnTxt += searchOptTxt[i];
					}
				}

				return rtnTxt;
			}

			ctrl.zeropad = function(number, amount) {
				if (number >= Math.pow(10, amount)) {
					return number;
				}
				return (Array(amount).join(0) + number).slice(-amount);
			}

			function getClientInitials(jopType, clientTypeId) {
				if (jopType === JOB_TYPE && clientTypeId === CLIENT_TYPE_ID) {
					return "JB";
				}
				if (jopType === OFFER_TYPE && clientTypeId === CLIENT_TYPE_ID) {
					return "OF";
				}
				if (jopType === JOB_TYPE && clientTypeId === PRODUCTION_TYPE_ID) {
					return "PJ";
				}
				if (jopType === OFFER_TYPE && clientTypeId === PRODUCTION_TYPE_ID) {
					return "PO";
				}
				if (jopType === JOB_TYPE && clientTypeId === AGENCY_TYPE_ID) {
					return "AJ";
				}
				if (jopType === OFFER_TYPE && clientTypeId === AGENCY_TYPE_ID) {
					return "AO";
				}
			}

			ctrl.checkNameClient = function (jobId, jopType, clientTypeId) {
				return getClientInitials(jopType, clientTypeId) + ctrl.zeropad(jobId, 13);
			}

			function bytesToBase64(bytes) {
				const binString = Array.from(bytes, (x) => String.fromCodePoint(x)).join("");
				return btoa(binString);
			}

			ctrl.viewCastPaymentDetail = function (report) {
				window.open(`/admin/report/detail?jobId=${report.jobId}&modelId=${report.castId}`, "_blank");
			}
        }
    ]);
})();