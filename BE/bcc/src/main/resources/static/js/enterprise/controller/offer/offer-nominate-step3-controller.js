(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('OfferNominateStep3Controller',
		['$scope', 'offerResource', 'errorHandler', 'bootstrapModal', '$window', 'urlSmallService',
		function($scope, offerResource, errorHandler, bootstrapModal, $window, urlSmallService) {
			var ctrl = this;

			ctrl.init = function(client, job, models) {
				ctrl.client = client;
				ctrl.job = job;
                ctrl.models = urlSmallService.changeListUrlImageToIcon(models);

				if (ctrl.job.hasOwnProperty('mainImg') && ctrl.job.mainImg == 'delete') {
					delete ctrl.job.mainImg;
				}
			}

			/**
			 * 下書き保存したあとプレビューへ遷移
			 */
			ctrl.draftAnd = function(action){

				var upMainImg = "";
				if(document.getElementById("jobMainImgErea").getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
					var cloneUpMainImg = angular.copy(document.getElementById("jobMainImgErea").getElementsByClassName("dropzoneImageThumb")[0]);
					upMainImg = cloneUpMainImg.style.backgroundImage;
					if(upMainImg.substr(0,5) != 'url(\"') upMainImg = '\"' + upMainImg;
					if(upMainImg.substr(-2) != '\")') upMainImg = upMainImg + '\"';
					upMainImg = upMainImg.slice(5);
					upMainImg = upMainImg.slice(0, -2);
					ctrl.job.previewMainImg = upMainImg;
				}
				var upImg1 = "";
				if(document.getElementById("jobImgErea1").getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
					var cloneUpImg1 = angular.copy(document.getElementById("jobImgErea1").getElementsByClassName("dropzoneImageThumb")[0]);
					upImg1 = cloneUpImg1.style.backgroundImage;
					if(upImg1.substr(0,5) != 'url(\"') upImg1 = '\"' + upImg1;
					if(upImg1.substr(-2) != '\")') upImg1 = upImg1 + '\"';
					upImg1 = upImg1.slice(5);
					upImg1 = upImg1.slice(0, -2);
					ctrl.job.previewImg1 = upImg1;
				}
				var upImg2 = "";
				if(document.getElementById("jobImgErea2").getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
					var cloneUpImg2 = angular.copy($window.document.getElementById("jobImgErea2").getElementsByClassName("dropzoneImageThumb")[0]);
					upImg2 = cloneUpImg2.style.backgroundImage;
					if(upImg2.substr(0,5) != 'url(\"') upImg2 = '\"' + upImg2;
					if(upImg2.substr(-2) != '\")') upImg2 = upImg2 + '\"';
					upImg2 = upImg2.slice(5);
					upImg2 = upImg2.slice(0, -2);
					ctrl.job.previewImg2 = upImg2;
				}
				var upImg3 = "";
				if(document.getElementById("jobImgErea3").getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
					var cloneUpImg3 = angular.copy($window.document.getElementById("jobImgErea3").getElementsByClassName("dropzoneImageThumb")[0]);
					upImg3 = cloneUpImg3.style.backgroundImage;
					if(upImg3.substr(0,5) != 'url(\"') upImg3 = '\"' + upImg3;
					if(upImg3.substr(-2) != '\")') upImg3 = upImg3 + '\"';
					upImg3 = upImg3.slice(5);
					upImg3 = upImg3.slice(0, -2);
					ctrl.job.previewImg3 = upImg3;
				}

                // 下書き
				offerResource.draft({offer: ctrl.job}, function (data) {
					bootstrapModal.alert('下書きが保存されました').result.then(function () {
						var dest = '';
						if (action == 'go') {
							dest = '/enterprise/offer-nominate/4/' + data.jobToken;
						} else if (action == 'back') {
							dest = '/enterprise/offer-nominate/2/' + data.jobToken;
						} else if (action == 'no') {
							dest = '/enterprise/create-offer';
						}
						$window.location.href = dest;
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
