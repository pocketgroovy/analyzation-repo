(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('JobEditSettlementCompleteAutoMessageController',
		['$scope', '$modalInstance', 'errorHandler', 'job', 'offerId', '$modal', 'jobResource', 'offerResource', 'bootstrapModal', '$window', 'messageReplaceValue', 'messageUrlService',
        function($scope, $modalInstance, errorHandler, job, offerId, $modal, jobResource, offerResource, bootstrapModal, $window,messageReplaceValue, messageUrlService) {
			var ctrl = this;
			const CONSIDER = 7;
			const UNSUCCESS = 4;
			const ACCEPT = 8;
			const REFUSE = 3;
			const SETTLEMENT_COMPLETE = 10;
			const RECRUITMENT_OFFER = 0;
			const NOMINATE_OFFER = 1;

            ctrl.init = function(){
                // set job
                ctrl.job = job;
                //URL入力エリア表示ステータス
                ctrl.isUrlTextAreaVisible = false;
                ctrl.messageReplaceValue = messageReplaceValue;
                ctrl.messageUrl = null;
                ctrl.considerMessage = null;
                ctrl.unsuccessMessage = null;
                ctrl.acceptMessage = null;
                ctrl.refuseMessage = null;
                ctrl.getAutoMessage();
                ctrl.getAutoConsiderMessage();
                ctrl.getAutoUnsuccessMessage();
                ctrl.getAutoAcceptMessage();
                ctrl.getAutoRefuseMessage();
            }
			
			//リンクURL入力エリアの表示切り替え
			ctrl.toggleUrlTextAreaVisible = function(){
				ctrl.isUrlTextAreaVisible = !ctrl.isUrlTextAreaVisible;
			}
            
            //自動メッセージ取得
            ctrl.getAutoMessage = function(){
                jobResource.getSettlementCompleteAutoMessage({id: ctrl.job.id}, function (data) {
                    ctrl.job.settlementCompleteAutoMessage = data.settlementCompleteAutoMessage;
                    ctrl.receiverCompleteAutoMessage = data.receiverType;
                    if(!data.receiverType){
                        ctrl.receiverCompleteAutoMessage = 2;
                    }
                }, function (err) {
                    console.log(err);
                });
            }
            ctrl.getAutoConsiderMessage = function () {
                jobResource.getAutoMessageOffer({offerId: ctrl.job.id, offerStatus: CONSIDER}, function (data) {
                    ctrl.considerMessage = data.autoMessage;
                    ctrl.receiverConsiderMessage = data.receiverType;
                    if(!data.receiverType){
                        ctrl.receiverConsiderMessage = 2;
                    }
                }, function (err) {
                    console.log(err);
                });
            }
            ctrl.getAutoUnsuccessMessage = function () {
                jobResource.getAutoMessageOffer({offerId: ctrl.job.id, offerStatus: UNSUCCESS}, function (data) {
                    ctrl.unsuccessMessage = data.autoMessage;
                    ctrl.receiverUnsuccessMessage = data.receiverType;
                    if(!data.receiverType){
                        ctrl.receiverUnsuccessMessage = 2;
                    }
                }, function (err) {
                    console.log(err);
                });
            }
            ctrl.getAutoAcceptMessage = function () {
                jobResource.getAutoMessageOffer({offerId: ctrl.job.id, offerStatus: ACCEPT}, function (data) {
                    ctrl.acceptMessage = data.autoMessage;
                    ctrl.receiverAcceptMessage = data.receiverType;
                    if(!data.receiverType){
                        ctrl.receiverAcceptMessage = 2;
                    }
                }, function (err) {
                    console.log(err);
                });
            }
            ctrl.getAutoRefuseMessage = function () {
                jobResource.getAutoMessageOffer({offerId: ctrl.job.id, offerStatus: REFUSE}, function (data) {
                    ctrl.refuseMessage = data.autoMessage;
                    ctrl.receiverRefuseMessage = data.receiverType;
                    if(!data.receiverType){
                        ctrl.receiverRefuseMessage = 2;
                    }
                }, function (err) {
                    console.log(err);
                });
            }

            //リンクURLを反映
            ctrl.addUrlMessage = function (keyCode) {
                if (keyCode == 13) {
                    if (!ctrl.job.settlementCompleteAutoMessage) {
                        ctrl.job.settlementCompleteAutoMessage = "";
                    }
                    var caret =  ctrl.messageCaret.get;
                    if (!!ctrl.messageUrl) {
                        ctrl.job.settlementCompleteAutoMessage = ctrl.formatLink(caret, ctrl.messageUrl, ctrl.job.settlementCompleteAutoMessage);
                        ctrl.considerMessage = ctrl.formatLink(caret, ctrl.messageUrl, ctrl.considerMessage);
                        ctrl.unsuccessMessage = ctrl.formatLink(caret, ctrl.messageUrl, ctrl.unsuccessMessage);
                        ctrl.acceptMessage = ctrl.formatLink(caret, ctrl.messageUrl, ctrl.acceptMessage);
                        ctrl.refuseMessage = ctrl.formatLink(caret, ctrl.messageUrl, ctrl.refuseMessage);
                    }
                    ctrl.messageUrl = null;
                    ctrl.isUrlTextAreaVisible = false;
                }
            }

            ctrl.formatLink = function (caret, messageUrl, autoMessage) {
                var start = ctrl.messageReplaceValue.link.start;
                var end = ctrl.messageReplaceValue.link.end;
                var former = text.slice(0,caret);
                var latter = text.slice(caret);
                if (caret) {
                    return former + start + messageUrl + end + latter;
                } else {
                    return autoMessage + start + messageUrl + end;
                }
            }

            // 保存
            ctrl.save = function() {
                // replace url with link tag
                ctrl.job.settlementCompleteAutoMessage = messageUrlService.replaceURLs(ctrl.job.settlementCompleteAutoMessage);
                ctrl.considerMessage = messageUrlService.replaceURLs(ctrl.considerMessage);
                ctrl.unsuccessMessage = messageUrlService.replaceURLs(ctrl.unsuccessMessage);
                ctrl.acceptMessage = messageUrlService.replaceURLs(ctrl.acceptMessage);
                ctrl.refuseMessage = messageUrlService.replaceURLs(ctrl.refuseMessage);

                ctrl.settlementAutoMessageDto = {
                    offerStatus: SETTLEMENT_COMPLETE,
                    autoMessage: ctrl.job.settlementCompleteAutoMessage ? ctrl.job.settlementCompleteAutoMessage : null,
                    receiverType: ctrl.receiverCompleteAutoMessage ? ctrl.receiverCompleteAutoMessage : null
                }

                ctrl.considerAutoMessageDto = {
                    offerStatus: CONSIDER,
                    autoMessage: ctrl.considerMessage ? ctrl.considerMessage : null,
                    receiverType: ctrl.receiverConsiderMessage ? ctrl.receiverConsiderMessage : null
                }

                ctrl.unsuccessAutoMessageDto = {
                    offerStatus: UNSUCCESS,
                    autoMessage: ctrl.unsuccessMessage ? ctrl.unsuccessMessage : null,
                    receiverType: ctrl.receiverUnsuccessMessage? ctrl.receiverUnsuccessMessage : null
                }

                ctrl.acceptAutoMessageDto = {
                    offerStatus: ACCEPT,
                    autoMessage: ctrl.acceptMessage ? ctrl.acceptMessage : null,
                    receiverType: ctrl.receiverAcceptMessage ? ctrl.receiverAcceptMessage : null
                }

                ctrl.refuseAutoMessageDto = {
                    offerStatus: REFUSE,
                    autoMessage: ctrl.refuseMessage ? ctrl.refuseMessage : null,
                    receiverType: ctrl.receiverRefuseMessage ? ctrl.receiverRefuseMessage : null
                }

                ctrl.autoMessageOfferDtoList = new Array();

                ctrl.autoMessageOfferDtoList.push(ctrl.settlementAutoMessageDto);
                ctrl.autoMessageOfferDtoList.push(ctrl.considerAutoMessageDto);

                if (ctrl.job.jobType === NOMINATE_OFFER) {
                    ctrl.autoMessageOfferDtoList.push(ctrl.unsuccessAutoMessageDto);
                    ctrl.autoMessageOfferDtoList.push(ctrl.acceptAutoMessageDto);
                    ctrl.autoMessageOfferDtoList.push(ctrl.refuseAutoMessageDto);
                }

                ctrl.editData = {
                    id: ctrl.job.id,
                    autoMessageOfferDtoList: ctrl.autoMessageOfferDtoList
                }
                jobResource.updateSettlementCompleteAutoMessage(ctrl.editData, function (data) {
                    bootstrapModal.alert('ステータスが保存されました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();