(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('MessageDetailsController',
    		['errorHandler', '$modalInstance', '$modal', 'messageResource', 'offerMessageResource', 'message', 'messageReplaceValue', 'bootstrapModal', '$window', '_', 'fileChecker', 'urlSmallService', 'messageUrlService', '$anchorScroll', '$timeout',
    		function(errorHandler, $modalInstance, $modal, messageResource, offerMessageResource, message, messageReplaceValue, bootstrapModal, $window, _, fileChecker, urlSmallService, messageUrlService, $anchorScroll, $timeout) {
    		var ctrl = this;

            // message-list-controller、subscriber-list-controllerから受け渡し
            ctrl.messageListData = message;

            ctrl.readerIdentifier  = ["CAST","CLIENT"];
			ctrl.watched = "既読";
			
			const BLANK = " ";

            ctrl.load = function(){
            	// 詳細を取得
            	if(message.subscriberId!=null) {
            		messageResource.query({id: message.subscriberId}, function(data){
            			ctrl.messageDetail = data;
            			
            			// PDFかチェック
            			for (var i = 0; i < ctrl.messageDetail.length; i++) {
            				ctrl.messageDetail[i].hasPdf = fileChecker.isPdf(ctrl.messageDetail[i].img);
            				ctrl.messageDetail[i].hasPicture = fileChecker.isPicture(ctrl.messageDetail[i].img);
            			}
            		}, function(err){
            			errorHandler.handle(err);
            		});
                	messageResource.getPaymentType({id: message.subscriberId}, function(data){
            			ctrl.payment = data.result;
            		}, function(err){
            			errorHandler.handle(err);
            		});
            	} else {
            		offerMessageResource.query({id: message.offerId}, function(data){
            			ctrl.messageDetail = data;
            			
            			// PDFかチェック
            			for (var i = 0; i < ctrl.messageDetail.length; i++) {
            				ctrl.messageDetail[i].hasPdf = fileChecker.isPdf(ctrl.messageDetail[i].img);
            				ctrl.messageDetail[i].hasPicture = fileChecker.isPicture(ctrl.messageDetail[i].img);
            			}
            		}, function(err){
	            	errorHandler.handle(err);
            		});
                	offerMessageResource.getPaymentType({id: message.offerId}, function(data){
            			ctrl.payment = data.result;
            		}, function(err){
            			errorHandler.handle(err);
            		});
            	}
				$timeout(function() {
					let container = $('#messageArea'),
						scrollTo = $('#scroll_here');
					$('#messageArea').animate({scrollTop: scrollTo.offset().top - container.offset().top + container.scrollTop()}, 'fast');
				}, 500);
            }
            
            ctrl.load();
            ctrl.messageReplaceValue = messageReplaceValue;

            ctrl.templateType = {
                1 : "オーディション用",
                2 : "合格者用"
            }

            ctrl.templateSelect = function(){
                if(ctrl.messageListData.nickname == null){
                    ctrl.messageListData.nickname = ctrl.messageListData.subscriberNickname;
                }
                if(ctrl.job.templateType == "1"){
                    var template = "この度は、" + ctrl.messageListData.jobName + "へご応募いただきまして誠に有難うございます。\nさて、お送りいただいた内容をもとに1次選考をさせていただいた結果、" + ctrl.messageListData.nickname + "さんにはぜひオーディションにお越しいただきたいと思っております。\n\nつきましては、オーディションの調整をさせていただきたいと思いますので、\n以下の候補からご都合のよろしい日時をご返信下さい。\n\n●月●日　●：●●～\n●月●日　●：●●～\n●月●日　●：●●～\n\nもしご都合が合わないようでしたら、ご希望日時を2-3いただければ再度調整させていただきます。\nそれでは、ご連絡お待ちしております。\nよろしくお願いいたします。";
                }else if(ctrl.job.templateType == "2"){
                    var template = "この度は、" + ctrl.messageListData.jobName + "へご応募いただきまして誠に有難うございます。\nさて、お送りいただいた内容をもとに選考をさせていただいた結果、\n" + ctrl.messageListData.nickname + "さんは合格いたしました。おめでとうございます！\n\nご確認いただけましたら、必ずこちらのメールに「了解」の返信をお願いします。\n\n───────────────\n▼詳細\n───────────────\n◆日程：●月●日（●）\n◆時間：●：●●～●：●●\n◆お仕事場所：●●\n◆報酬（ギャラ）：●●円\n※翌月末にお振込にてお支払いします\n※上記報酬（ギャラ）お支払いの際に税法に基づく源泉徴収を行います\n\n◆持ち物、服装指定\n・\n・\n\n◆ヘアスタイルやメイクの注意点\n・\n・\n───────────────\n\n※当日は遅刻・欠席はNGです。\n※体調管理等、よろしくお願いいたします。\n\n※ご確認いただけましたら、こちらのメッセージに返信をお願いいたします。";
                }
                ctrl.message = template;
            }

            // 投稿ボタン
            ctrl.responce = function() {
            	ctrl.responceFlag = true;
            }
            ctrl.responceCansel = function() {
            	ctrl.responceFlag = false;
            }

            ctrl.isSettlement = function() {
            	return message.subscriberId!=null ? (ctrl.messageListData.subscriberStatus == 2 &&  ctrl.messageListData.settlementStatus != 0)
            			: ctrl.messageListData.subscriberStatus==10;
            }

            // 送信
            ctrl.send = function() {
                // replace url with link tag
                ctrl.message = messageUrlService.replaceURLs(ctrl.message);
                var nowDate = new Date();
                var request_id = message.subscriberId!=null ? message.subscriberId : message.offerId;
                ctrl.messageSendData = {
                    clientId : ctrl.messageListData.clientId,
                    senderId : 1,
                    receiverId : (ctrl.receiver == 2 ? request_id : ctrl.messageListData.clientId),
                    subscriberNickname : message.subscriberNickname,
                    clientName : message.clientName,
                    message : ctrl.message,
                    img: ctrl.img,
                    senderDatetime : nowDate,
                    senderType : 0,
                    receiverType: ctrl.receiver // 2 is subscriber type id and 1 is client type id
                }
                if(message.subscriberId!=null) {
                	ctrl.messageSendData.subscriberId=request_id;
	            	messageResource.edit(ctrl.messageSendData, function (data) {
	                    bootstrapModal.alert('メッセージが送信されました').result.then(function () {
	                    	ctrl.load();
	                        ctrl.messageSendData = null;
	                        ctrl.message = null;
	                        ctrl.img = null;
	                        angular.element(document.getElementById('picture')).val(null);
	                        angular.element(document.getElementById('upload_img')).val(null);
	                        $('#upload_img').text()
	                    });
	                }, function (err) {
	                    errorHandler.handle(err);
	                });
                } else {
                	ctrl.messageSendData.offerId=request_id;
                	offerMessageResource.edit(ctrl.messageSendData, function (data) {
    					bootstrapModal.alert('メッセージが送信されました').result.then(function () {
    						ctrl.load();
	                        ctrl.messageSendData = null;
	                        ctrl.message = null;
	                        ctrl.img = null;
	                        angular.element(document.getElementById('picture')).val(null);
	                        angular.element(document.getElementById('upload_img')).val(null);
	                        $('#upload_img').text("");
    					});
    				}, function (err) {
    					errorHandler.handle(err);
    				});
                }
            };

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            // 閉じる
            ctrl.close = function () {
                $modalInstance.close();
            }
            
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
			

			// 報酬増額画面
			ctrl.openAddFeeModal = function () {
				$modal.open({
					templateUrl: 'add_fee_modal',
					controller: 'AddFeeController as ctrl',
					size: 'lg',
					resolve: {
						subscriber : function () {
							return angular.copy(ctrl.messageListData);
						},
						message : function () {
							return angular.copy(message);
						}
					}
				});
			};

			ctrl.dowloadFile = function (message) {
				window.location.href = window.location.origin + "/download/file/" + message.id;
			}
			ctrl.changeUrlImageToIcon = function (url) {
				return urlSmallService.changeUrlImageToIcon(url);
			}
			// Check if the recipient has read it or not
			ctrl.getViewerStatus = function (messageList) {
				if (messageList.receiverType == 1) {
					return messageList.readFlg ? ctrl.readerIdentifier[1] + BLANK + ctrl.watched : ctrl.readerIdentifier[1];
				}

				if (messageList.receiverType == 2) {
					return messageList.readFlg ? ctrl.readerIdentifier[0] + BLANK + ctrl.watched : ctrl.readerIdentifier[0];
				}
				return null;

			}

			// Scroll to final line of message
			ctrl.scrollLoopId;
				let messageAreaDiv = document.getElementById('messageArea');
			ctrl.incrementScroll = function () {
				if (messageAreaDiv) {
					messageAreaDiv.scrollTop = messageAreaDiv.scrollHeight;
				}
			};
			ctrl.scrollLoopId = setInterval(ctrl.incrementScroll, 100);

			window.addEventListener('load', function(e) {
				ctrl.destroyScroll();
			});
			// Clear interval of scroll activity
			ctrl.destroyScroll = function (){
				clearInterval(ctrl.scrollLoopId);
			}
        }
    ]);
})();