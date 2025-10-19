(function () {
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('OfferRecruitStep1Controller',
		['$scope', 'jobResource', 'draftJobResource', 'errorHandler', '$timeout', 'bootstrapModal', 'prefectureValue', 'hourValue', 'minValueShort', 'appearanceFeeValue', 'informationPlaceValue', '$q', '$window', '$modal', '$rootScope', '$location', '$anchorScroll', 'helpMessage','$sce',
			function ($scope, jobResource, draftJobResource, errorHandler, $timeout, bootstrapModal, prefectureValue, hourValue, minValueShort, appearanceFeeValue, informationPlaceValue, $q, $window, $modal, $rootScope, $location, $anchorScroll, helpMessage,$sce) {
				var ctrl = this;

				ctrl.helpMessage = helpMessage;
				ctrl.tag = {};

				ctrl.init = function (client, job, mode, created, tagsList, jobsTagsList,listOfferType) {
					ctrl.client = client;
					ctrl.listOfferType = listOfferType;

					ctrl.convertOfferTypeDescriptionToHTML();
					if (tagsList) ctrl.tag = tagsList;
					ctrl.tagAll = true;

					if (job != null) {
						ctrl.job = job;

						if (jobsTagsList != null && jobsTagsList.length > 0) {
							ctrl.tagAll = false;
						}
						if (ctrl.tag != null && ctrl.tag.length > 0) {
							ctrl.tag.forEach(function (tag) {

								ctrl.setStatus(jobsTagsList, tag);
							});
						}

					} else {
						if (ctrl.tag != null && ctrl.tag.length > 0) {
							ctrl.tag.forEach(function (tag) {
								tag.status = 0;
							});
						}
						ctrl.job = {
							jobName: null,
							main: null,
							offerType: (ctrl.listOfferType != null && ctrl.listOfferType.length > 0) ? ctrl.listOfferType[0].value : null
						}
					}


					ctrl.accountCreated = created;
					
					if (mode == 'copy') {
						ctrl.job.copyId = ctrl.job.id;
						delete ctrl.job.id;
						delete ctrl.job.registerDatetime;
					}
				}

				// HBLAB 20210406 convert offerType to html
				ctrl.convertOfferTypeDescriptionToHTML = function (){
					ctrl.listOfferType.forEach(function(i){
						i.description = $sce.trustAsHtml( i.description.replaceAll('[ui]','<ul class="recruit-offer-genre__list" style="padding-bottom: 15px">')
							.replaceAll('[/ui]','</ul>')
							.replaceAll('[li]','<li class="recruit-offer-genre__list__item">')
							.replaceAll('[/li]','</li>')
							.replaceAll('[p]','<p  class="recruit-offer-genre__text">')
							.replaceAll('[/p]','</p>'))
						;

					});
				}

				ctrl.setStatus = function (jobsTagsList, tag) {
					tag.status = 0;
					jobsTagsList.forEach(function (jobsTags) {

						if (jobsTags.tagId == tag.id) {
							tag.status = 1;
						}

					});
				}

				ctrl.clickTag = function (index) {
					ctrl.tag[index].status = ctrl.tag[index].status == 0 ? 1 : 0;
					ctrl.tagAll = true;
					ctrl.tag.forEach(function (tag) {
						if (tag.status == 1) {
							ctrl.tagAll = false;
						}
					});
				}

				ctrl.clickAllTag = function () {
					ctrl.tagAll = true;
					if (ctrl.tag != null && ctrl.tag.length > 0) {
						ctrl.tag.forEach(function (tag) {
							tag.status = 0;
						})
					}
				}

				/**
				 * オファータイプのセット
				 */
				ctrl.selectOfferType = function (id) {
					ctrl.job.offerType = id;
				}

				/**
				 * 必須項目のチェックを行い、次のステップへいけるかを判断
				 * ctrl.canSubmitにbooleanの値が入る true: ok, false: ng
				 */
				ctrl.initCanSubmit = function () {
					// 状態を引き継ぐ場合には、ここに引き継ぐ
					ctrl.canSubmit = checkSubmitting();
				}

				/**
				 * 次のステップへいけるかの実際の判断を行うメソッド
				 * step1では案件名・対象名・案件のタイプが必須となる
				 */
				var checkSubmitting = function () {
					var canSubmit = true;
					if (ctrl.job.jobName == null || ctrl.job.jobName.trim() == '') {
						canSubmit = false;
					}
					if (ctrl.job.main == null || ctrl.job.main.trim() == '' || ctrl.job.offerType == null) {
						canSubmit = false;
					}
					return canSubmit;
				}

				/**
				 * 値監視
				 */
				$scope.$watchGroup(['ctrl.job.title', 'ctrl.job.main', 'ctrl.job.offerType'], function () {
					ctrl.canSubmit = checkSubmitting();
				})

				/**
				 * 下書き保存したあとactionによる遷移
				 */
				ctrl.draftAnd = function (action) {

					// client設定
					ctrl.job.clientName = ctrl.client.name;
					ctrl.job.clientUrl = ctrl.client.url;

					// 「編集」の場合はjobIdを指定する
					var jobId = ctrl.job.id;
					draftJobResource.draft({ job: ctrl.job, tag: ctrl.tag}, function (data) {

						if (!jobId) {
							$rootScope.$emit("onConversionPage");
						}
						var dest = '';
						var message = '案件が下書き保存されました';
						if (action == 'go' && ctrl.job.offerType != null) {
							dest = '/enterprise/offer-recruit/2/' + data.jobToken;
						} else {
							dest = '/enterprise/create-offer';
						}

						bootstrapModal.alert(message).result.then(function () {

							$window.location.href = dest;
						});

					}, function (err) {
						errorHandler.handle(err);
					});

				}

				ctrl.yahoo_snippet_vars = function () {
					var w = window;
					w.yahoo_conversion_id = 1000400808;
					w.yahoo_conversion_label = "yuUXCJfW3HMQkfjHkQM";
					w.yahoo_conversion_value = 0;
					w.yahoo_remarketing_only = false;
				}
				ctrl.yahoo_report_conversion = function () {
					ctrl.yahoo_snippet_vars();
					window.yahoo_conversion_format = "3";
					window.yahoo_is_call = true;
					var opt = new Object();
					var conv_handler = window['yahoo_trackConversion'];
					console.log(typeof (conv_handler));
					if (typeof (conv_handler) == 'function') {
						console.log(typeof (conv_handler));
						conv_handler(opt);
					}
				}

				// 過去オファーコピー
				ctrl.copyPastOffer = function () {
					$modal.open({
						templateUrl: 'modal_past_offer',
						controller: 'PastOfferController as ctrl',
						size: 'max900',
						resolve: {
							client: function () {
								return {
									client: angular.copy(ctrl.client),
									accountCreated: ctrl.accountCreated,
									kind: 0
								}
							},
							modelIds: function () { return null; }
						}
					}).result.then(function () {
					});
				}
			}
		])
})();