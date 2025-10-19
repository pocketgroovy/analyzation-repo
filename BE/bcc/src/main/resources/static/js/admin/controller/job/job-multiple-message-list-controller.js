(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('JobMultipleMessageListController',
		['$modalInstance', 'errorHandler', 'job', '$scope', '$modal', 'offerResource', 'bootstrapModal', 'jobSubscriberResource', 'subscriberStatusForClient', 'offerStatusForClient', '$window',
		function($modalInstance, errorHandler, job, $scope, $modal, offerResource, bootstrapModal, jobSubscriberResource, subscriberStatusForClient, offerStatusForClient, $window) {
			var ctrl = this;

			//初期化
			ctrl.init = function() {
				ctrl.job = job;
				ctrl.checkboxa = true;
				ctrl.checkboxb = false;
				ctrl.selectedCount = 0;
				ctrl.isButtonDisabled = true;
				ctrl.getSubscriberList();
				ctrl.receiver = 2; // cast
			}

			// 応募者リストの取得
			ctrl.getSubscriberList = function() {
				jobSubscriberResource.getSubscliberList(
					{
						jobId: ctrl.job.id, 
						jobType: ctrl.job.jobType
					},
					function (data) {
						ctrl.subscribers = data;
					},
					function (err) {
						errorHandler.handle(err);
					}
				);
			}

            // 応募者ステータス取得
            ctrl.getSubscriberStatusText = function(subscriberStatus, settlementOrder) {
                var status = subscriberStatus;
                if (ctrl.job.jobType == 0) {
                    if (settlementOrder) {
                        status = 5;
                    }
                    return subscriberStatusForClient[status];
                } else {
                    return offerStatusForClient[status];
                }
			}
			
            //【UIリニューアル】選択中のキャスト数カウント
            ctrl.selectedCastCount = function() {
                ctrl.selectedCount = 0;
                for (var i = 0; i < ctrl.subscribers.length; i++) {
                    if (ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id]) {
                        ctrl.selectedCount++;
                    }
				}
				if(ctrl.selectedCount){
					ctrl.isButtonDisabled = false;
				}else{
					ctrl.isButtonDisabled = true;
				}
			}

            //【UIリニューアル】一括チェック制御
            $scope.$watchGroup(['ctrl.passed', 'ctrl.underreview'], function(newValue, oldValue) {
                for (var i = 0; i < ctrl.subscribers.length; i++) {
                    if (ctrl.job.jobType == 0) {
                        if (ctrl.subscribers[i].subscriberStatus == 2) {
                            ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = ctrl.passed;
                        }
                        if (ctrl.subscribers[i].subscriberStatus == 3) {
                            ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = ctrl.underreview;
                        }
                    } else {
                        if (ctrl.subscribers[i].subscriberStatus == 8 || ctrl.subscribers[i].subscriberStatus == 10) {
                            ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = ctrl.passed;
                        }
                        if (ctrl.subscribers[i].subscriberStatus == 6 || ctrl.subscribers[i].subscriberStatus == 7) {
                            ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = ctrl.underreview;
                        }
                    }
                }
                ctrl.selectedCastCount();
			});
			
			ctrl.reCheck = function(subscriberList) {
				// チェックリセット
				for (var i = 0; i < ctrl.subscribers.length; i++) {
					ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = false;
				}
				// リターンリストの応募者にチェック
				for (var i = 0; i < subscriberList.length; i++) {
					ctrl.subscriberForm.checkSubscriber[subscriberList[i].id] = true;
				}
				ctrl.selectedCastCount();
			}

			// 一括メッセージ編集モーダル OPEN
			ctrl.openMultipleMessageEditModal = function() {
				
				if(ctrl.isButtonDisabled) return;

                var selectSubscribers = [];
                for (var i = 0; i < ctrl.subscribers.length; i++) {
                    if (ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id]) {
                        selectSubscribers.push(ctrl.subscribers[i]);
                    }
				}
				
                if (selectSubscribers.length == 0) {
					bootstrapModal.alert('キャストが選択されていません');
				}else{
					$modal.open({
						templateUrl: 'job_multiple_message_edit_modal',
						controller: 'JobMultipleMessageEditController as ctrl',
						size: 'lg',
						resolve: {
							job : function () {
								return angular.copy(ctrl.job);
							},
							selectedSubscribers : function () {
								return angular.copy(selectSubscribers);
							},
							subscribers : function () {
								return angular.copy(ctrl.subscribers);
							},
							receiver : function () {
								return angular.copy(ctrl.receiver);
							}
						}
					}).result.then(
						function(data) {
                        	console.log('close');
						},
						function(data){
							console.log('dismiss');
							console.log(data);
							ctrl.reCheck(data);
						}
					);
				}
			}

			// キャンセル
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}

		}
	]);
})();