(function(){
    'use strict';
    var app = angular.module('BijinApp');
	app.controller('SubscriberListController', ['$scope', '$window', '$sessionStorage', 'jobUtilService', 'jobOpenLimit', 'subscriberResource', 'errorHandler', 'urlSmallService', '$modal', 'memoResource', 'bootstrapModal', 'prefectureValue', 'subscriberStatusForClient','offerStatusForClient', 'countryValue',
		function ($scope, $window, $sessionStorage, jobUtilService, jobOpenLimit, subscriberResource, errorHandler, urlSmallService, $modal, memoResource, bootstrapModal, prefectureValue, subscriberStatusForClient, offerStatusForClient, countryValue) {

			var ctrl = this;
			ctrl.showDetailTable = true;
			ctrl.sortByStatus = 'instagramFollowerCount';
			ctrl.countryValue = countryValue;
			
			// init
			ctrl.criteria = 'candidateFlag';
			ctrl.sort = {column: 'instagramFollowerCount', value: 'desc'};
			ctrl.prefecture = prefectureValue;
			ctrl.subscriberStatus = subscriberStatusForClient;
			ctrl.offerStatus = offerStatusForClient;

			ctrl.domainNameGet = document.domain;

			// loading
			ctrl.load = function () {
				subscriberResource.getContents({
					jobId: ctrl.job.id,
					search : ctrl.criteria,
					sortBy: ctrl.sort.column,
					order: ctrl.sort.value
				}, function (data) {
					ctrl.page = data;
					ctrl.page.number++;
				}, function (err) {
					errorHandler.handle(err);
				});
			};
			
			// リスト表示期限
			var dayAfter = jobOpenLimit;
			
			// 表示期限チェック
			ctrl.canDisplay = function(job) {
				return jobUtilService.canDisplaySubscriber(job, dayAfter);
			}
			
			// 表示期限をセット
			ctrl.setLimitDatetime = function(job) {
				var displayEndDatetime = new Date(job.workEndDatetime);
				displayEndDatetime.setDate(displayEndDatetime.getDate() + dayAfter);
				ctrl.limitDatetime = displayEndDatetime;
			}
			
			// profile遷移
			ctrl.openProfile = function(jobToken, profileCode) {
				var url = "/subscriber/" + jobToken + "/profile/" + profileCode;
				$window.open(url, '_blank');
			}
			
			// 条件絞り込み
			ctrl.changeCriteria = function(jobId) {
				ctrl.job.id = jobId;
				ctrl.sortStatusCast(ctrl.sortByStatus);
			}
			var arrStatus = ['instagramFollowerCount','twitterFollowerCount','youtubeChannelRegisteredCount','tiktokFollowerCount'];

			// ソート順変更
			ctrl.sortStatusCast = function (sort) {
				ctrl.sort.column = sort;
				ctrl.sort.value = 'asc';
				if (arrStatus.includes(sort)) {
					ctrl.sort.value = 'desc';
				}
				ctrl.load();
			}

			// 候補者指定
			ctrl.changeCandidate = function(subscriber) {
				if (subscriber.externalCheckFlg) {
					subscriber.externalCheckFlg = 0;
				} else {
					subscriber.externalCheckFlg = 1;
				}
				if(!subscriber.subscriberId){
					subscriber.subscriberId = -1;
				}
				if(!subscriber.offerId){
					subscriber.offerId = -1;
				}
				if(!subscriber.candidateId){
					subscriber.candidateId = -1;
				}
				subscriberResource.saveCandidateDetail({
					subscriberId: subscriber.subscriberId,
					offerId: subscriber.offerId,
					externalCheckFlg: subscriber.externalCheckFlg,
					candidateId: subscriber.candidateId,
                    csrf: ctrl.csrf
				}, function () {
				}, function (err) {
					errorHandler.handle(err);
				});
			}

			ctrl.addMemo = function (object) {
				var memo = {};
				memo.update = false;
				memo.delete = false;
				memo.create = true;
				let instance = $modal.open({
					templateUrl: 'modal_memo',
					controller: 'MemoController as ctrl',
					size: 'lg',
					backdrop: 'static',
					resolve: {
						subscriber : function () {
							return angular.copy(object);
						},
						memo : function () {
							return angular.copy(memo);
						},
						csrf : function () {
							return angular.copy(ctrl.csrf);
						}
					}
				});

				instance.result.then(function () {

				}, function () {
					ctrl.sortStatusCast(ctrl.sortByStatus);
				})
			}
			ctrl.editMemo = function (memo) {
				var object = {};
				memo.create = false;
				memo.delete = false;
				memo.update = true;
				memo.delete = false;
				let instance = $modal.open({
					templateUrl: 'modal_memo',
					controller: 'MemoController as ctrl',
					size: 'lg',
					backdrop: 'static',
					resolve: {
						subscriber : function () {
							return angular.copy(object);
						},
						memo : function () {
							return angular.copy(memo);
						},
						csrf : function () {
							return angular.copy(ctrl.csrf);
						}
					}
				});
				instance.result.then(function () {
				}, function () {
					ctrl.load();
				})
			}
			ctrl.deleteMemo = function(memo){
				var object = {};
				memo.create = false;
				memo.update = false;
				memo.delete = true;
				let instance = $modal.open({
					templateUrl: 'modal_memo',
					controller: 'MemoController as ctrl',
					size: 'lg',
					backdrop: 'static',
					resolve: {
						subscriber : function () {
							return angular.copy(object);
						},
						memo : function () {
							return angular.copy(memo);
						},
						csrf : function () {
							return angular.copy(ctrl.csrf);
						}
					}
				});
				instance.result.then(function () {
				}, function () {
					ctrl.load();
				})
			}
			ctrl.changeUrlImageToIcon = function (url) {
				return urlSmallService.changeUrlImageToIcon(url);
            }

            ctrl.prefectureValue = function (id) {
				return ctrl.prefecture[id];
			}
			ctrl.blogUrl = function (url) {
				if(url){
					$window.open(url, '_blank');
				}
			}
			ctrl.youtubeUrl = function (url) {
				if(url){
					$window.open(url, '_blank');
				}
			}
			ctrl.instagramUrl = function (url) {
				if(url){
					$window.open(url, '_blank');
				}
			}

			ctrl.hasNegativeTag = function(cast) {
				for (var i = 0; i < cast.genretags.length; i++) {
					if (cast.genretags[i].negativeFlag == 1) {
						return true;
					}
				}

				return false;
			}
			ctrl.getSubscriberStatusText = function(subscriberStatus, settlementOrder) {
				var status = subscriberStatus;
				if (status == 2 && settlementOrder) {
					status = 5;
				}
				return ctrl.subscriberStatus[status];
			}
			ctrl.video = function (id,video) {
				return "/uploaded/subscriber/" + id + "/" + video;
			}
			ctrl.checkAddMemo = function (listMemo) {
				if(listMemo.length < 5){
					return false;
				}
				return true;
			}
			
			ctrl.getSubscriberCsv = function () {
				$window.location.href = "/subscriber/subscriberCsv/" + ctrl.job.id + "?domainName=" + ctrl.domainNameGet;
			}

			ctrl.showAllSubscribers = function (jobId) {
				ctrl.criteria = 'all';
				ctrl.changeCriteria(jobId);
			}

			ctrl.redirect = function (videoUrl) {
				$window.open(videoUrl, '_blank');
			};
		}
	]);
})();