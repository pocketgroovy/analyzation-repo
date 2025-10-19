(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('OfferRecruitStep3Controller',
        ['$scope', 'draftJobResource', 'errorHandler', '$timeout', 'bootstrapModal', '$window', '$rootScope',
        function($scope, draftJobResource, errorHandler, $timeout, bootstrapModal, $window, $rootScope) {

        var ctrl = this;

        ctrl.init = function (client, job) {
			ctrl.client = client;
			ctrl.job = job;

            /**
             * 公開範囲選択 部分初期値設定
             */
			ctrl.job.openFlag = 0;

            // 値戻し
    		if (ctrl.job.hasOwnProperty('picture1Caption')) {
    			if (ctrl.job.picture1Caption == 'バストアップ写真を送ってください') {
    				ctrl.job.picture1CaptionType = 1;
    			} else if (ctrl.job.picture1Caption == '全身写真を送ってください') {
    				ctrl.job.picture1CaptionType = 2;
    			} else if (ctrl.job.picture1Caption == '髪型・髪色がわかる写真を送ってください') {
    				ctrl.job.picture1CaptionType = 3;
    			} else {
    				ctrl.job.picture1CaptionType = 4;
    			}
    		}

    		if (ctrl.job.hasOwnProperty('picture2Caption')) {
    			if (ctrl.job.picture2Caption == 'バストアップ写真を送ってください') {
    				ctrl.job.picture2CaptionType = 1;
    			} else if (ctrl.job.picture2Caption == '全身写真を送ってください') {
    				ctrl.job.picture2CaptionType = 2;
    			} else if (ctrl.job.picture2Caption == '髪型・髪色がわかる写真を送ってください') {
    				ctrl.job.picture2CaptionType = 3;
    			} else {
    				ctrl.job.picture2CaptionType = 4;
    			}
    		}

    		// HBLAB 20210208 add checked video
			if (ctrl.job.hasOwnProperty('movieCaption')) {
				if (ctrl.job.movieCaption == '自己紹介動画を送ってください') {
					ctrl.job.movieCaptionType = 1;
				} else if (ctrl.job.movieCaption == '声が分かる動画を送ってください') {
					ctrl.job.movieCaptionType = 2;
				} else {
					ctrl.job.movieCaptionType = 3;
				}
			}

    		if (ctrl.job.hasOwnProperty('mainImg') && ctrl.job.mainImg == 'delete') {
    			delete ctrl.job.mainImg;
    		}
        }

    	/**
		 * 下書き保存したあとプレビューへ遷移
		 */
    	ctrl.draftAnd = function(action) {
    		// 画像チェック
			// メインイメージ取得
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

            // 応募時に確認したい画像キャプション1の変換
            var picture1Caption = '';
            if (ctrl.job.picture1CaptionType == 1) {
            	picture1Caption = 'バストアップ写真を送ってください';
            } else if (ctrl.job.picture1CaptionType == 2) {
            	picture1Caption = '全身写真を送ってください';
            } else if (ctrl.job.picture1CaptionType == 3) {
            	picture1Caption = '髪型・髪色がわかる写真を送ってください';
            } else if (ctrl.job.picture1CaptionType == 4) {
            	picture1Caption = ctrl.job.picture1Caption;
            }
            ctrl.job.picture1Caption = picture1Caption;

            // 応募時に確認したい画像キャプション2の変換
            var picture2Caption = '';
            if (ctrl.job.picture2CaptionType == 1) {
            	picture2Caption = 'バストアップ写真を送ってください';
            } else if (ctrl.job.picture2CaptionType == 2) {
            	picture2Caption = '全身写真を送ってください';
            } else if (ctrl.job.picture2CaptionType == 3) {
            	picture2Caption = '髪型・髪色がわかる写真を送ってください';
            } else if (ctrl.job.picture2CaptionType == 4) {
            	picture2Caption = ctrl.job.picture2Caption;
            }
            ctrl.job.picture2Caption = picture2Caption;

			var movieCaption = '';
			if (ctrl.job.movieCaptionType == 1) {
				movieCaption = '自己紹介動画を送ってください';
			} else if (ctrl.job.movieCaptionType == 2) {
				movieCaption = '声が分かる動画を送ってください';
			} else if (ctrl.job.movieCaptionType == 3) {
				movieCaption = ctrl.job.movieCaption;
			}
			ctrl.job.movieCaption = movieCaption;

			// 下書きしてstep4へ遷移
			var jobId = ctrl.job.id;
    		draftJobResource.draft({job: ctrl.job}, function (data) {
    			if (!jobId) {
    				$rootScope.$emit("onConversionPage");
    			}
    			// jobから必要情報取得
    			if (data.mainImg) { ctrl.job.mainImg = data.mainImg; }
    			if (data.img1) { ctrl.job.img1 = data.img1; }
    			if (data.img2) { ctrl.job.img2 = data.img2; }
    			if (data.img3) { ctrl.job.img3 = data.img3; }

    			// token
    			if (data.jobToken) { ctrl.job.jobToken = data.jobToken; }
    				// set job-ID and version after saving a job edited.
    				ctrl.job.id = data.id;
    				ctrl.job.version = data.version;
    				bootstrapModal.alert('案件が下書き保存されました').result.then(function () {
    					var dest = '';
    					if (action == 'go') {
    						dest = '/enterprise/offer-recruit/4/' + data.jobToken;
    					} else if (action == 'back') {
    						dest = '/enterprise/offer-recruit/2/' + data.jobToken;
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

        }
    ])
})();
