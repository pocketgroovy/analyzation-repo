(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('OfferNominateController',
		['$scope', 'offerResource', 'errorHandler', '$timeout', 'bootstrapModal', 'informationPlaceValue', '$window', '$rootScope', '$modal','$sce', 'urlSmallService',
		function($scope, offerResource, errorHandler, $timeout, bootstrapModal, informationPlaceValue, $window, $rootScope, $modal, $sce, urlSmallService) {
			var ctrl = this;

			ctrl.init = function(client, job, models, created,listOfferType) {
				ctrl.client = client;
				ctrl.accountCreated = created;
				ctrl.listOfferType = listOfferType;
				ctrl.convertOfferTypeDescriptionToHTML();
                ctrl.models = urlSmallService.changeListUrlImageToIcon(models);
				if (job) {
					ctrl.job = job;
					ctrl.modelIds = job.castIds;
				} else {
					ctrl.job = {
						jobName: '',
						main: '',
						offerType: (ctrl.listOfferType != null && ctrl.listOfferType.length > 0) ? ctrl.listOfferType[0].value : null,
						newFlag: true
					}
					ctrl.models = models;
					ctrl.modelIds = [];

					for (var i = 0; i < ctrl.models.length; i++) {
						if (ctrl.models[i]) ctrl.modelIds.push(ctrl.models[i].userId);
					}

				}
				
			}

            /**
			 * オファータイプのセット
			 */
			ctrl.selectOfferType = function(id) {
				ctrl.job.offerType = id;
			}

		    ctrl.yahoo_snippet_vars = function() {
		        var w = window;
		        w.yahoo_conversion_id = 1000400808;
		        w.yahoo_conversion_label = "yuUXCJfW3HMQkfjHkQM";
		        w.yahoo_conversion_value = 0;
		        w.yahoo_remarketing_only = false;
		    }

		    ctrl.yahoo_report_conversion = function() {
		    	ctrl.yahoo_snippet_vars();
		        window.yahoo_conversion_format = "3";
		        window.yahoo_is_call = true;
		        var opt = new Object();
		        var conv_handler = window['yahoo_trackConversion'];
		        console.log(typeof(conv_handler));
		        if (typeof(conv_handler) == 'function') {
		        	console.log(typeof(conv_handler));
		            conv_handler(opt);
		        }
		    }

			/**
             * 下書き保存したあとactionによる遷移
             */
			ctrl.draftAnd = function(action) {
				// 設定（サーバー処理用）
                ctrl.job.castIds = ctrl.modelIds;
				// client設定
				ctrl.job.clientName = ctrl.client.name;
				ctrl.job.clientUrl = ctrl.client.url;

				// 「編集」の場合はjobIdを指定する
				var jobId = ctrl.job.id;

				if (ctrl.job.castIds.length > 10) {
					bootstrapModal.alert('一度に指名できるのは10名までです。');
					return;
				}
				offerResource.draft({offer: ctrl.job}, function (data) {
					if (!jobId) {
						$rootScope.$emit("onConversionPage");
					}
					var dest = '';
					var message = '案件が下書き保存されました';
					if (action == 'go' && ctrl.job.offerType != null) {
						dest = '/enterprise/offer-nominate/2/' + data.jobToken;
					} else{
						dest = '/enterprise/create-offer';
					}
					bootstrapModal.alert(message).result.then(function () {
						$window.location.href = dest;
					});
				}, function (err) {
					errorHandler.handle(err);
				});


			}

            // 過去オファーコピー
            ctrl.copyPastOffer = function() {

				if (ctrl.modelIds.length > 10) {
					bootstrapModal.alert('一度に指名できるのは10名までです。');
					return;
				}

                $modal.open({
                    templateUrl: 'modal_past_offer',
                    controller: 'PastOfferController as ctrl',
                    size: 'max900',
                    resolve: {
                        client : function () {
                            return {
                                client : angular.copy(ctrl.client),
                                accountCreated : ctrl.accountCreated,
                                kind: 1
                            }
                        },
                        modelIds : function() {
                            return angular.copy(ctrl.modelIds);
                        }
                    }
                }).result.then(function(){
                    ctrl.load();
                });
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
			
			//選択中のキャスト表示位置調整
			var timer = false;
            $(window).on('resize', function() {
                if (timer != false) {
                    clearTimeout(timer);
                }
                timer = setTimeout(function() {
					var padding = 0;
					var container_w = $('.prt-currentcastchoicelist').width();
					var container_outer_w = $('.prt-currentcastchoicelist').outerWidth(true);
					var content_outer_w = $('.prt-currentcastchoicelist__item:eq(0)').outerWidth(true);
					if (container_outer_w < (content_outer_w * 5)) {
						padding = (container_w % content_outer_w) / 2;
					}
					$('.prt-currentcastchoicelist').css('padding-left', padding);
                }, 50);
            }).resize();
		}
	])
})();
