(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('CastOfferStepSPController',
		['$scope', 'offerResource', 'errorHandler', '$timeout', 'bootstrapModal', '$window', 'clientOfferTypeValueResource', '$modal', 'urlSmallService', 'prefectureValue',
		function($scope, offerResource, errorHandler, $timeout, bootstrapModal, $window, clientOfferTypeValueResource, $modal, urlSmallService, prefectureValue) {
			var ctrl = this;

			// hblab add 01/04/2021
			var offerTypeValue = {};
			clientOfferTypeValueResource.query({}, function (response) {
				for(var i = 0 ; i < response.length ; i++){
					offerTypeValue[response[i].value] = response[i].tagName;
				}
			});
			// end hblab add 01/04/2021

			ctrl.init = function(client, job, models) {
				ctrl.client = client;
				ctrl.job = job;
                ctrl.models = urlSmallService.changeListUrlImageToIcon(models);
				ctrl.offerTypeValues = offerTypeValue;
				ctrl.backUrl = 'client/cast-offer/4/' + ctrl.job.jobToken

				// 表示用
				ctrl.show = angular.copy(ctrl.job);

				// 依頼主で用意するもの
				if (ctrl.job.clientPreparation) {
					var clientPreparationArr = ctrl.show.clientPreparation.split(',');
					var textArray = [];
					var etc = false;
					for (var i = 0; i < clientPreparationArr.length; i++) {
						var tmp = (parseInt(clientPreparationArr[i]) == 1) ? true : false;
						if (tmp) {
							var text = '';
							if (i == 0) { text = 'その他'; etc = true; }
							else if (i == 1) { text = 'なし' }
							else if (i == 2) { text = '衣装'; }
							else if (i == 3) { text = 'ヘアメイク'; }
							else if (i == 4) { text = '昼食'; }
							else if (i == 5) { text = '宿泊施設'; }
							else if (i == 6) { text = '機材'; }
							else if (i == 7) { text = 'PA エンジニア'; }
							else if (i == 8) { text = 'マイク'; }
							textArray.push(text);
						}
					}
					ctrl.show.clientPreparation = textArray.join(',');
					ctrl.show.clientPreparationEtc = etc;
				}

			}
			
			$scope.$watch("ctrl.job", function(){
                //都道府県IDを分割
                if(ctrl.job.workPrefectureId){
                    ctrl.job.workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
                    ctrl.job.workPrefectureCount = 0
                    ctrl.job.workPrefectureIdList = "";
                    for(var j = 1;j <= 47;j++){
                        if(j != 1) ctrl.job.workPrefectureIdList += " ";
                        ctrl.job["workPrefectureId" + j] = ctrl.job.workPrefectureIdArr[j - 1] > 0 ? true : false;
                        ctrl.job.workPrefectureIdArr[j - 1] == 1 ? ctrl.job.workPrefectureCount += 1 : false ;
                        ctrl.job.workPrefectureIdList += ctrl.job["workPrefectureId" + j] ? prefectureValue[j] + " " : "";
                    }
                }
            });
			
			// 表示報酬計算
            ctrl.calcFee = function(fee,ratio){
          	  if (100 == ratio){
          		  return fee;
          	  } else {
          		  return fee * (ratio / 100);
          	  }
            }
            
            // TODO 下記は一旦残す　不要であれば削除
			//下書き保存
			ctrl.draftSave = function(){

				offerResource.draft({offer: ctrl.job}, function (data) {
					bootstrapModal.alert('下書きが保存されました').result.then(function () {

						$window.location.href = '/client/job?tab=0';
					});
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
			}

			/**
			 * 指名オファー保存（申請）
			 * 
			 */
			ctrl.save = function(){

				offerResource.post({offer: ctrl.job}, function (data) {
					$window.google_trackConversion({
						google_conversion_id : 857868329,
						google_conversion_label : "wSEcCP7UmW8QqZCImQM",
						google_remarketing_only : false
					});
					ctrl.yahoo_report_conversion();

					bootstrapModal.alert('案件が登録されました').result.then(function () {
						$window.location.href = '/client/cast-offer/5/' + data.jobToken;
					});
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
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

			//modal
			ctrl.modal = function () {

				var $modalInstance = $modal.open({
					templateUrl: 'offer_application_confirmation_modal',
					controller: 'OfferApplicationConfirmationModal as ctrl',
				});

				$modalInstance.result.then(function () {
					ctrl.save();
				}, function () {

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
					var container_w = $('.recruit-offer-castlist__list').width();
					var container_outer_w = $('.recruit-offer-castlist__list').outerWidth(true);
					var content_outer_w = $('.recruit-offer-castlist__list__item:eq(0)').outerWidth(true);
					if (container_outer_w < (content_outer_w * 5)) {
						padding = (container_w % content_outer_w) / 2;
					}
					$('.recruit-offer-castlist__list').css('padding-left', padding);
                }, 50);
            }).resize();
		}
	])
})();
