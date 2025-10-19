(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('CastOfferStep3Controller',
		['$scope', 'offerResource', 'errorHandler', '$timeout', 'bootstrapModal', '$window','urlSmallService', 'hourValue', 'minValueShort', 'offerTypeResource', 'inputValidator',
		function($scope, offerResource, errorHandler, $timeout, bootstrapModal, $window, urlSmallService, hourValue, minValueShort, offerTypeResource, inputValidator) {
			var ctrl = this;
			
			ctrl.toggleTooltip = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				parent.children[2].style.display = "block";
			};

			ctrl.closeTooltip = function ($event) {
				var e = $event.currentTarget;
				var grandparent = e.parentElement.parentElement;
				grandparent.children[2].style.display = "none";
			}

			ctrl.copyText = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				e.children[0].style.display = "block";
				var copyText = parent.children[0].textContent;
				navigator.clipboard.writeText(copyText);
			}

			ctrl.mouseLeave = function ($event) {
				var e = $event.currentTarget;
				e.children[0].style.display = "none";
			}

			ctrl.handleLinkHover = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				parent.children[1].classList.add("underline");
			}

			ctrl.handleLinkLeave = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				parent.children[1].classList.remove("underline");
			}

			ctrl.init = function(client, job, models) {
				ctrl.client = client;
				ctrl.job = job;
				if (ctrl.job.snsUrl == null) {
					ctrl.job.snsUrl = "#PR"
				}
				ctrl.snsUrlTemp = ctrl.job.snsUrl;
				ctrl.clientPreparationDetailTemp = ctrl.job.clientPreparationDetail;
				ctrl.castPreparationTemp = ctrl.job.castPreparationDetail;

				offerTypeResource.getOfferFieldRequireValue({id:ctrl.job.offerType}, function (data) {
					ctrl.offerFieldRequire = data;
				});
				
				ctrl.nowDate = new Date();
				ctrl.hour = hourValue;
				ctrl.min = minValueShort;

				ctrl.recruitmentStartTimeHour = '0';
				ctrl.recruitmentStartTimeMin = '0';
				ctrl.recruitmentEndTimeHour = '0';
				ctrl.recruitmentEndTimeMin = '0';

                ctrl.models = urlSmallService.changeListUrlImageToIcon(models);
				if (ctrl.job.hasOwnProperty('mainImg') && ctrl.job.mainImg == 'delete') {
					delete ctrl.job.mainImg;
				}

				/**
    			 * SNS投稿のデフォルト値をセットする
    			 */
    			if (!ctrl.job.hasOwnProperty('snsUsage') || ctrl.job.snsUsage === null || ctrl.job.snsUsage === '') {
    				ctrl.job.snsUsage = 1;
    			}

    			/**
    			 * SNS投稿時の必須事項の有無
    			 */
    			if (!ctrl.job.hasOwnProperty('snsPostCondition') || ctrl.job.snsPostCondition == null || ctrl.job.snsPostCondition == '') {
    				// 1: あり 0: なし（default: 0）
    				ctrl.job.snsPostCondition = '0';
    			}

				/**
    			 * 依頼主が用意するもの（チェックボックス）のデフォルト値をセットする。
    			 */
    			if (!ctrl.job.hasOwnProperty('clientPreparation') || ctrl.job.clientPreparation == null || ctrl.job.clientPreparation == '') {
    				//ctrl.job.clientPreparation = [];
                    ctrl.clientPreparationShowing = [false, true, false, false, false, false, false, false, false];
    			}

				if (!ctrl.job.snsCheckOptionBeforePosting) {
					// 1: あり 0: なし（default: 0）
					ctrl.job.snsCheckOptionBeforePosting = '0';
				}

    			// 【依頼主で用意するもの】をテキストから配列へ変換
				var tmpPreparationList = [];
				if (typeof (ctrl.job.clientPreparation) == "string" || ctrl.job.clientPreparation instanceof String) {
					var tmpPreparation = ctrl.job.clientPreparation.split(',');
					for (var i = 0; i < tmpPreparation.length; i++) {
						tmpPreparationList.push((tmpPreparation[i] == 1 ? true : false));
					}
				}
				ctrl.clientPreparationShowing = tmpPreparationList;

    			/**
    			 * 持参いただきたいもの（キャストが用意するもの）のデフォルト値をセットする
    			 */
    			if (!ctrl.job.hasOwnProperty('castPreparation') || ctrl.job.castPreparation === null || ctrl.job.castPreparation === '') {
    				// 1: あり 0: なし (default : 0)
				ctrl.job.castPreparation = 0;
    			}

				// 【公開日時】を日付に変換
                if (ctrl.job.recruitmentStartDatetime) {
					// Date型の日時を日付・時・分に分解
					var recruitmentStartDatetime = dateGet(ctrl.job.recruitmentStartDatetime);
					ctrl.recruitmentStartDate = new Date(recruitmentStartDatetime.date);
					ctrl.recruitmentStartTimeHour = String(recruitmentStartDatetime.hour);
					ctrl.recruitmentStartTimeMin = String(recruitmentStartDatetime.min/5);
                }

                // 【締切日時】を日付に変換
                if (ctrl.job.recruitmentEndDatetime) {
					var recruitmentEndDatetime = dateGet(ctrl.job.recruitmentEndDatetime);
					ctrl.recruitmentEndDate = new Date(recruitmentEndDatetime.date);
					ctrl.recruitmentEndTimeHour = String(recruitmentEndDatetime.hour);
					ctrl.recruitmentEndTimeMin = String(recruitmentEndDatetime.min/5);
                }
                // 【選考結果発表日】を日付に変換
                if (ctrl.job.selectionAnnouncement) {
					var selectionAnnouncement = dateGet(ctrl.job.selectionAnnouncement);
					ctrl.selectionAnnouncementDate = new Date(selectionAnnouncement.date);
                }
			}

			/**
			 * 依頼主で用意するものvalidation
			 * @returns {boolean}
			 */
			ctrl.clientPreparationRequired = function() {
				return (ctrl.clientPreparationShowing.indexOf(true) > -1) ? false : true;
			}

			$scope.$watch('ctrl.job.snsUsage', function(data) {
				if(data == 2){
					ctrl.job.snsPostCondition = '0';
					ctrl.job.snsCheckOptionBeforePosting = '0';
					ctrl.job.snsReport = 0;
				}
			})

			/**
			 * 下書き保存したあとプレビューへ遷移
			 */
			ctrl.draftAnd = function(action){
				// 日付型の計算
    			["ctrl.recruitmentStartTimeHour", "ctrl.recruitmentStartTimeMin",
    				"ctrl.recruitmentEndTimeHour", "ctrl.recruitmentEndTimeMin",
    				"ctrl.workStartTimeHour", "ctrl.workStartTimeMin",
    				"ctrl.workEndTimeHour", "ctrl.workEndTimeMin",
    				"ctrl.workMeetingTimeHour", "ctrl.workMeetingTimeMin",
				 ].forEach(function (time) {
					if (time && time != "null") {
						time = parseInt(time, 10);
					} else {
						time = null;
					}
				});

				// snsUsageを数値へ変換
				ctrl.job.snsUsage = parseInt(ctrl.job.snsUsage, 10);

				// 日付・時・分を一つのDate型の値にそれぞれ纏める
				ctrl.job.recruitmentStartDatetime = dateSet(ctrl.recruitmentStartDate, ctrl.recruitmentStartTimeHour, ctrl.min[ctrl.recruitmentStartTimeMin]);
				ctrl.job.recruitmentEndDatetime = dateSet(ctrl.recruitmentEndDate, ctrl.recruitmentEndTimeHour, ctrl.min[ctrl.recruitmentEndTimeMin]);
				ctrl.job.snsPostCondition = parseInt(ctrl.job.snsPostCondition, 10);
				ctrl.job.snsPostCount = parseInt(ctrl.job.snsPostCount, 10);
				ctrl.job.snsUsage = parseInt(ctrl.job.snsUsage, 10);

				// 【依頼主で用意するもの】を配列からカンマ区切りテキストに変換
                var clientPreparationList = [];
                for (var i = 0; i < ctrl.clientPreparationShowing.length; i++) {
                    var tmp = 0;
                    tmp = ctrl.clientPreparationShowing[i] ? 1 : 0;
                    clientPreparationList.push(tmp);
                }
                ctrl.job.clientPreparation = clientPreparationList.join(',');

                // 下書き
				offerResource.draftDesignationOffer({offer: ctrl.job}, function (data) {
					bootstrapModal.alert('オファーが下書き保存されました。').result.then(function () {
						var dest = '';
						if (action == 'go') {
							dest = '/client/cast-offer/4/' + data.jobToken;
						} else if (action == 'back') {
							dest = '/client/cast-offer/2/' + data.jobToken;
						} else if (action == 'no') {
							dest = '/client/job?tab=0';
						}
						$window.location.href = dest;
					});
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
			}

			function dateGet(ori){
				// Date型の値を日付・時・分に分解する
				if(ori){
					var dateData = new Date(ori);
					return {
						date: dateData.getFullYear() + "/" + (dateData.getMonth() + 1) + "/" + dateData.getDate(),
						hour:  dateData.getHours(),
						min: dateData.getMinutes()
					};
				}
			}

			function dateSet(date,hour,min){
				// 日付・時・分をひとつのDate型の値に纏める
				if(!date) return null;
				return moment(Date.parse(date) + (parseInt(hour, 10) * 3600000) + (parseInt(min, 10) * 60000))._d;
			}

			ctrl.datePicker = function($event, openFlag){
				// カレンダーUIの設定
				$event.preventDefault();
				$event.stopPropagation();
				$timeout(function () {
					ctrl[openFlag] = !ctrl[openFlag];
				});
			}

			ctrl.goToTop = function () {
				document.body.scrollTop = 0;
				document.documentElement.scrollTop = 0;
			}

			ctrl.checkSnsUrlError = function (snsPostCondition) {
				if (parseInt(snsPostCondition) === 0) {
					if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.snsUrl)) {
						ctrl.job.snsUrl = ctrl.snsUrlTemp;
					}
					ctrl.snsUrlError = false;
				} else {
					ctrl.validateSnsUrl();
				}
			}

			ctrl.validateSnsUrl = function () {
				var inputValue = ctrl.job.snsUrl;
				ctrl.snsUrlError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};

			ctrl.checkClientPreparationDetailError = function () {
				if (ctrl.clientPreparationShowing[0] === false) {
					if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.clientPreparationDetail)) {
						ctrl.job.clientPreparationDetail = ctrl.clientPreparationDetailTemp;
					}
					ctrl.clientPreparationDetailError = false;
				} else {
					ctrl.validateClientPreparationDetail();
				}
			}

			ctrl.validateClientPreparationDetail = function () {
				var inputValue = ctrl.job.clientPreparationDetail;
				ctrl.clientPreparationDetailError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};

			ctrl.checkCastPreparationDetailError = function (castPreparationDetail) {
				if (parseInt(castPreparationDetail) === 0) {
					if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.castPreparationDetail)) {
						ctrl.job.castPreparationDetail = ctrl.castPreparationTemp;
					}
					ctrl.castPreparationDetailError = false;
				} else {
					ctrl.validateCastPreparationDetail();
				}
			}

			ctrl.validateCastPreparationDetail = function () {
				var inputValue = ctrl.job.castPreparationDetail;
				ctrl.castPreparationDetailError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};
			
			ctrl.convertDateToJP = function (date) {
				if (date == "" || date == null || date == undefined) {
					return "";
				}
		
				let dateTime = date.split(' ')
				let yearMonthDay = dateTime[0];
				let time = dateTime[1];
				let year = yearMonthDay.split('/')[0];
				let month = yearMonthDay.split('/')[1];
				let day = yearMonthDay.split('/')[2];
				let hour = time.split(':')[0];
				let minute = time.split(':')[1];
		
				return `${year}年${month}月${day}日　${hour}:${minute}`;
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
			ctrl.onchangeSNSPost = function (snsUsage) {
				if (snsUsage == 2) {
					ctrl.job.snsPostCondition = '0';
					ctrl.job.snsCheckOptionBeforePosting = '0';
					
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
	]).config(["datepickerConfig", "datepickerPopupConfig", function(datepickerConfig, datepickerPopupConfig) {
		// カレンダーUIの設定
		angular.extend(datepickerConfig, {
			showWeeks: false,
			formatDay: 'd'
		})

		angular.extend(datepickerPopupConfig, {
			currentText: '今日',
			clearText: 'クリア',
			closeText: '閉じる'
		});
	}]);
})();
