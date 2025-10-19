(function(){
    'use strict';

    var app = angular.module('BijinApp');
	app.controller('JobRegisterStep2Controller',
		['$scope', 'draftJobResource', 'errorHandler', '$timeout', 'bootstrapModal', 'prefectureValue', 'hourValue', 'minValueShort', 'appearanceFeeValue', 'informationPlaceValue', '$window', '$rootScope', 'offerTypeToDoDateLabel', 'offerTypeToCandidateDateLabel', 'jobUtilService', 'settlementOrderService', 'inputValidator', 'offerTypeResource',
			function ($scope, draftJobResource, errorHandler, $timeout, bootstrapModal, prefectureValue, hourValue, minValueShort, appearanceFeeValue, informationPlaceValue, $window, $rootScope, offerTypeToDoDateLabel, offerTypeToCandidateDateLabel, jobUtilService, settlementOrderService, inputValidator, offerTypeResource) {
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
					
				ctrl.validateWorkDetails = function () {
					var inputValue = ctrl.job.workDetails;
					ctrl.workDetailError = inputValidator.checkConstainMachineDependentCharater(inputValue);
				};

				ctrl.checkInBadConditionError = function (weatherCondition) {
					if (parseInt(weatherCondition) === 1) {
						if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.inBadCondition)) {
							ctrl.job.inBadCondition = ctrl.inBadConditionTemp;
						}
						ctrl.inBadConditionError = false;
					} else {
						ctrl.validateInBadCondition();
					}
				}

				ctrl.validateInBadCondition = function () {
					var inputValue = ctrl.job.inBadCondition;
					ctrl.inBadConditionError = inputValidator.checkConstainMachineDependentCharater(inputValue);
				};

				ctrl.validateWorkPlace = function () {
					var inputValue = ctrl.job.workPlace;
					ctrl.workPlaceError = inputValidator.checkConstainMachineDependentCharater(inputValue);
				};

				ctrl.validateWorkAddress = function () {
					var inputValue = ctrl.job.workAddress;
					ctrl.workAddressError = inputValidator.checkConstainMachineDependentCharater(inputValue);
				};

				ctrl.formatDisplayDate = function (date) {
					return 11;
				}

				ctrl.yearArr = new Array();
				ctrl.yearArr[1] = 3;
				ctrl.yearArr[2] = 4;
				ctrl.yearArr[3] = 5;

				ctrl.monthArr = new Array();
				ctrl.monthArr[3] = 0;
				ctrl.monthArr[6] = 2;

				ctrl.isAgeRequired = false;

				ctrl.init = function (client, job, subDomain) {
    				ctrl.client = client;
					ctrl.job = job;
					ctrl.subDomain = subDomain;

					ctrl.inBadConditionTemp = ctrl.job.inBadCondition;
					ctrl.copyrightedMatterialPlaceDetailTemp = ctrl.job.copyrightedMatterialPlaceDetail;
					ctrl.contentionScopeTemp = ctrl.job.contentionScope;

					offerTypeResource.getOfferFieldRequireValue({id:ctrl.job.offerType}, function (data) {
						ctrl.offerFieldRequire = data;
					});

    				/**
    				 * 初期化
    				 */
    				// js/client/value/配下のJSから取得
    				ctrl.appearanceFee = appearanceFeeValue;
    				ctrl.prefecture = prefectureValue;
    				ctrl.hour = hourValue;
    				ctrl.min = minValueShort;
    				ctrl.informationPlaceValue = informationPlaceValue;

    				ctrl.showToDoDateLabel = offerTypeToDoDateLabel;
    				ctrl.showToCandidateDateLabel = offerTypeToCandidateDateLabel;

    				//時間入力項目の初期値を設定(default)の設定
    				ctrl.workStartTimeHour = '0';
    				ctrl.workStartTimeMin = '0';
    				ctrl.workEndTimeHour = '0';
    				ctrl.workEndTimeMin = '0';
    				ctrl.workMeetingTimeHour = '0';
    				ctrl.workMeetingTimeMin = '0';
    				ctrl.recruitmentStartTimeHour = '0';
    				ctrl.recruitmentStartTimeMin = '0';
    				ctrl.recruitmentEndTimeHour = '0';
    				ctrl.recruitmentEndTimeMin = '0';
    				ctrl.previewFlag = false;
    				ctrl.nowDate = new Date();
    				ctrl.workEndMaxDate = null;
    				ctrl.workEndMinDate = new Date();
    				ctrl.workStartMaxDate = null;
    				ctrl.workStartMinDate = new Date();
    				ctrl.yesterdayDate = moment(ctrl.nowDate - 86400000);
    				ctrl.dateDiffError = false;

    				// 候補日の最大・最小値
    				ctrl.candidateMinDate = new Date();
    				ctrl.candidateMaxDate = null;
					ctrl.workDetailError = inputValidator.checkConstainMachineDependentCharater(ctrl.job.workDetails);
					ctrl.inBadConditionError = inputValidator.checkConstainMachineDependentCharater(ctrl.job.inBadCondition);
					ctrl.workPlaceError = inputValidator.checkConstainMachineDependentCharater(ctrl.job.workPlace);
					ctrl.workAddressError = inputValidator.checkConstainMachineDependentCharater(ctrl.job.workAddress);
					ctrl.contentionScopeError = inputValidator.checkConstainMachineDependentCharater(ctrl.job.contentionScope);
					ctrl.recruitmentNotesError = inputValidator.checkConstainMachineDependentCharater(ctrl.job.recruitmentNotes);
					ctrl.copyrightedMatterialPlaceDetailError = inputValidator.checkConstainMachineDependentCharater(ctrl.job.copyrightedMatterialPlaceDetail);

    				/**
    				 * Date型へ変更
    				 * フォームに入力された値をDBに登録できる形に変換
    				 */
    				function convertFormDateToDate() {

    					// カレンダーの時・分を数値に変換
    					["ctrl.workStartTimeHour", "ctrl.workStartTimeMin",
    						"ctrl.workEndTimeHour", "ctrl.workEndTimeMin",
    						"ctrl.workMeetingTimeHour", "ctrl.workMeetingTimeMin",
    						"ctrl.recruitmentStartTimeHour", "ctrl.recruitmentStartTimeMin",
    						"ctrl.recruitmentEndTimeHour", "ctrl.recruitmentEndTimeMin"].forEach(function(time) {
    							if (time && time != "null") {
    								time = parseInt(time, 10);
    							} else {
    								time = null;
    							}
    						});

    					// 日付・時・分を一つのDate型の値にそれぞれ纏める
    					ctrl.job.workStartDatetime = jobUtilService.convertFormToDate(ctrl.workStartDate, ctrl.workStartTimeHour, ctrl.min[ctrl.workStartTimeMin]);
    					ctrl.job.workEndDatetime = jobUtilService.convertFormToDate(ctrl.workEndDate, ctrl.workEndTimeHour, ctrl.min[ctrl.workEndTimeMin]);
    					ctrl.job.workMeetingDatetime = jobUtilService.convertFormToDate(ctrl.workMeetingDate, ctrl.workMeetingTimeHour, ctrl.min[ctrl.workMeetingTimeMin]);
    					ctrl.job.recruitmentStartDatetime = jobUtilService.convertFormToDate(ctrl.recruitmentStartDate, ctrl.recruitmentStartTimeHour, ctrl.min[ctrl.recruitmentStartTimeMin]);
    					ctrl.job.recruitmentEndDatetime = jobUtilService.convertFormToDate(ctrl.recruitmentEndDate, ctrl.recruitmentEndTimeHour, ctrl.min[ctrl.recruitmentEndTimeMin]);
    					ctrl.job.selectionAnnouncement = jobUtilService.convertFormToDate(ctrl.selectionAnnouncementDate, 0, 0);

    				}

    				/********** set defualt ***************/

    				// 【稼働開始日】を日付に変換
    				var workStartDatetime = dateGet(ctrl.job.workStartDatetime);
                    if (workStartDatetime) {
                        ctrl.workStartDate = new Date(workStartDatetime.date);
                        ctrl.workStartTimeHour = String(workStartDatetime.hour);
                        ctrl.workStartTimeMin = String(workStartDatetime.min/5);
                    }

                    // 【稼働終了日】を日付に変換
                    var workEndDatetime = dateGet(ctrl.job.workEndDatetime);
                    if (workEndDatetime) {
                        ctrl.workEndDate = new Date(workEndDatetime.date);
                        ctrl.workEndTimeHour = String(workEndDatetime.hour);
                        ctrl.workEndTimeMin = String(workEndDatetime.min/5);
                    }

                    // 【集合時間】を日付に変換
                    var workMeetingDatetime = dateGet(ctrl.job.workMeetingDatetime);
                    if (workMeetingDatetime) {
                        ctrl.workMeetingDate = new Date(workMeetingDatetime.date);
                        ctrl.workMeetingTimeHour = String(workMeetingDatetime.hour);
                        ctrl.workMeetingTimeMin = String(workMeetingDatetime.min/5);
                    }

    				/**
    				 * 雨天時のステータスをセットする
    				 */
    				if (!ctrl.job.hasOwnProperty('weatherCondition') || ctrl.job.weatherCondition == null || ctrl.job.weatherCondition == '') {
    					ctrl.job.weatherCondition = 1;		// 1: 雨天結構	2: 雨天調整
    				}

					ctrl.workPrefecture = {};

    				// 【都道府県】IDを分割
                    if (ctrl.job.workPrefectureId) {
                        var prefTempInit = true;
                        var workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
                        for(var i = 1;i <= 47;i++){
							ctrl.workPrefecture["statusId" + i] = parseInt(workPrefectureIdArr[i - 1]) ? true : false;
							if(prefTempInit) prefTempInit = ctrl.workPrefecture["statusId" + i]; // trueなら上書き、falseならそのまま。47個全てcheckしてtrueなら全国もtrue
                        }
						ctrl.workPrefecture["statusId0"] = prefTempInit;
                    }

    				/**
    				 * 著作物の利用期間のデフォルト値をセットする
    				 */
    				if (ctrl.job.copyrightedMatterialLimit !== 0 && ctrl.job.copyrightedMatterialLimit !== '0') {
    					// 1: あり 0: なし（default: 1）a
    					ctrl.job.copyrightedMatterialLimit = 1;
    				}

    				if(ctrl.job.imageUsageStart){
                        // Date型の日時を日付・時・分に分解
                        var imageUsageStart = dateGet(ctrl.job.imageUsageStart);
                        ctrl.job.imageUsageStart = new Date(imageUsageStart.date);
                    }
                    if(ctrl.job.imageUsageEnd){
                        // Date型の日時を日付・時・分に分解
                        var imageUsageEnd = dateGet(ctrl.job.imageUsageEnd);
                        ctrl.imageUsageEnd = new Date(imageUsageEnd.date);
                    }

    				/**
    				 * 著作権の利用期間無期限のチェックデフォルト値
    				 */
    				if (!ctrl.job.hasOwnProperty('imageUsageNoLimit') || ctrl.job.imageUsageNoLimit == null || ctrl.job.imageUsageNoLimit == '') {
    					// 1:あり, 0:なし
    					ctrl.job.imageUsageNoLimit = 0;
    				}

    				/**
    				 * 競合排他有無
    				 */
    				if (!ctrl.job.hasOwnProperty('acceptsSuggestions') || ctrl.job.acceptsSuggestions == null || ctrl.job.acceptsSuggestions == '') {
    					// 1:あり, 0:なし
    					ctrl.job.acceptsSuggestions = 0;
    				} else {
						ctrl.job.acceptsSuggestions = ctrl.job.acceptsSuggestions ? 1 : 0;
					}

    				/**
    				 * 競合排他期間有無
    				 */
    				if (!ctrl.job.hasOwnProperty('competitiveExclusionLimit') || ctrl.job.competitiveExclusionLimit == null || ctrl.job.competitiveExclusionLimit == '') {
    					// 1:あり, 0:なし
    					ctrl.job.competitiveExclusionLimit = 0;
    				}

    				//肖像利用権無期限
                    if(ctrl.job.imageUsageNoLimit){
                        ctrl.imageUsageNoLimitOn = true;
                    }

                    //競合排他
                    if(ctrl.job.acceptSuggestions){
                        ctrl.acceptSuggestionOn = true;
                    }else{
                        ctrl.acceptSuggestionOff = true;
                    }

                    //SNSについて
                    if(ctrl.job.snsUsage){
                        ctrl.snsUsageOn = true;
                    }else{
                        ctrl.snsUsageOff = true;
                    }

    				/**
    				 * 募集人数
    				 */
    				if (!ctrl.job.hasOwnProperty('applicantCount') || ctrl.job.applicantCount == null || ctrl.job.applicantCount == '') {
    					ctrl.job.applicantCount = 1;
    				}

    				/**
    				 * 報酬額
    				 */
    				if (!ctrl.job.hasOwnProperty('appearanceFee') || ctrl.job.appearanceFee == null || ctrl.job.appearanceFee == '') {
    					ctrl.job.appearanceFee = 0;
    				}

    				/**
    				 * 性別
    				 */
    				if (!ctrl.job.hasOwnProperty('gender') || ctrl.job.gender == null || ctrl.job.gender == '') {
    					ctrl.job.gender = 3;
    				}

    				// 年齢に「0」が渡ってきている場合はnullとみなす
                    if(!ctrl.job.recruitmentAgeMax){
                        ctrl.job.recruitmentAgeMax = '';
                    }
                    if(!ctrl.job.recruitmentAgeMin){
                        ctrl.job.recruitmentAgeMin = '';
                    }

					if (ctrl.job.imageUsageStart && ctrl.job.imageUsageEnd) {
						var dateStart = new Date(ctrl.job.imageUsageStart);
						var dateEnd = new Date(ctrl.job.imageUsageEnd);
						var newDate1 = new Date(dateStart.getFullYear(), dateStart.getMonth() + 3, dateStart.getDate() - 1);
						var newDate2 = new Date(dateStart.getFullYear(), dateStart.getMonth() + 6, dateStart.getDate() - 1);
						if (!ctrl.job.imageUsageNoLimit && dateStart && dateEnd) {
							if (dateEnd.getDate() - dateStart.getDate() === 0) {
								ctrl.job.imageUsageNoLimit = 6;
							} else if (dateStart.getDate() - dateEnd.getDate() === 1) {
								if ((dateEnd.getMonth() - dateStart.getMonth() === 3)) {
									ctrl.job.imageUsageNoLimit = 0;
								} else if (dateEnd.getMonth() - dateStart.getMonth() === 6) {
									ctrl.job.imageUsageNoLimit = 2;
								} else if (dateEnd.getFullYear() - dateStart.getFullYear() === 1) {
									ctrl.job.imageUsageNoLimit = 3;
								} else if (dateEnd.getFullYear() - dateStart.getFullYear() === 2) {
									ctrl.job.imageUsageNoLimit = 4;
								} else if (dateEnd.getFullYear() - dateStart.getFullYear() === 3) {
									ctrl.job.imageUsageNoLimit = 5;
								} else {
									ctrl.job.imageUsageNoLimit = 6;
								}
							} else if ((dateStart.getDate() === 1)) {
								if (monthDiff(dateStart, dateEnd) === 2 && dayDiff(dateEnd, newDate1) === 0) {
									ctrl.job.imageUsageNoLimit = 0;
								} else if (monthDiff(dateStart, dateEnd) === 2 && dayDiff(dateEnd, newDate1) !== 0) {
									ctrl.job.imageUsageNoLimit = 6;
								} else if (monthDiff(dateStart, dateEnd) === 5 && dayDiff(dateEnd, newDate2) === 0) {
									ctrl.job.imageUsageNoLimit = 2;
								} else if (monthDiff(dateStart, dateEnd) === 5 && dayDiff(dateEnd, newDate2) !== 0) {
									ctrl.job.imageUsageNoLimit = 6;
								} else if (dateEnd.getFullYear() - dateStart.getFullYear() === 1) {
									ctrl.job.imageUsageNoLimit = 3;
								} else if (dateEnd.getFullYear() - dateStart.getFullYear() === 2) {
									ctrl.job.imageUsageNoLimit = 4;
								} else if (dateEnd.getFullYear() - dateStart.getFullYear() === 3) {
									ctrl.job.imageUsageNoLimit = 5;
								} else {
									ctrl.job.imageUsageNoLimit = 6;
								}
							} else {
								ctrl.job.imageUsageNoLimit = 6;
							}
						}
					} else {
						if (ctrl.workStartDate) {
							ctrl.job.imageUsageNoLimit = 1;
						} else {
							ctrl.job.imageUsageNoLimit = 0;
						}
					}
    			}
				function monthDiff(d1, d2) {
					var months;
					months = (d2.getFullYear() - d1.getFullYear()) * 12;
					months -= d1.getMonth();
					months += d2.getMonth();
					return months <= 0 ? 0 : months;
				}
				function dayDiff(date1, date2) {
					var diff = Math.abs(date2.getTime() - date1.getTime());
					var days = Math.ceil(diff / (1000 * 60 * 60 * 24));
					return days;
				}
				ctrl.checkAgeRequired = function () {
					if (ctrl.offerFieldRequire.age) {
						if (ctrl.job.recruitmentAgeMin || ctrl.job.recruitmentAgeMax) {
							ctrl.isAgeRequired = false;
						} else {
							ctrl.isAgeRequired = true;
						}
					}
					return ctrl.isAgeRequired;
				}

				ctrl.resetImageUsageValue = function () {
					ctrl.job.imageUsageStart = null;
					ctrl.job.imageUsageEnd = null;
					ctrl.job.imageUsageNoLimit = 6;
					document.getElementById('imageUsageStart').value = '';
					document.getElementById('imageUsageEnd').value = '';
				}


				ctrl.getImageUsageStartValue = function () {
					if (ctrl.job.imageUsageNoLimit === 6) {
						// display imageUsageStart when copy offer
						if (ctrl.job.imageUsageStart) {
							return ctrl.job.imageUsageStart;
						}
						return null;
					} else {
						if (ctrl.job.imageUsageStart) {
							return ctrl.job.imageUsageStart;
						}
						if(!ctrl.workStartDate){
							return ctrl.job.imageUsageStart;
						}
					}
				}

				ctrl.showImageUsageWarning = function (imageUsageNoLimit) {
					if (imageUsageNoLimit === 6 && (!ctrl.job.imageUsageEnd || !ctrl.job.imageUsageStart || ctrl.job.imageUsageStart < ctrl.workStartDate)) {
						return 'block';
					}
					return 'none';
				}

				ctrl.checkImageUsageStart = function (imageUsageNoLimit) {
					if (imageUsageNoLimit !== 1) {
						return 'block';
					}
					return 'none';
				}

				ctrl.checkRequireImageUsageInput = function (imageUsageNoLimit) {
					if (imageUsageNoLimit !== 1) {
						if (imageUsageNoLimit === 6) {
							if (!ctrl.job.imageUsageStart || !ctrl.job.imageUsageEnd || ctrl.job.imageUsageStart < ctrl.workStartDate) {
								return 'true';
							}
						} else {
							if ((!ctrl.workStartDate && !ctrl.job.imageUsageStart) || !document.getElementById('imageUsageStart').value) {
								return 'true';
							}
						}
					}
				}

				ctrl.checkDisplayImageUsageEndOption = function (imageUsageNoLimit) {
					if (imageUsageNoLimit === 6) {
						return 'block';
					}
					return 'none';
				}

				ctrl.checkDisplayImageUsageEnd = function (imageUsageNoLimit) {
					if (imageUsageNoLimit !== 1 && imageUsageNoLimit !== 6 && (ctrl.workStartDate || ctrl.job.imageUsageStart)) {
						return 'block';
					}
					return 'none';
				}

				ctrl.displayImageUsageEnd = function (imageUsageNoLimit) {
					var workStartDate;
					var newDate;

					if (imageUsageNoLimit !== 6 && imageUsageNoLimit !== 1) {
						if (ctrl.job.imageUsageStart) {
							workStartDate = new Date(ctrl.job.imageUsageStart);
							newDate = ctrl.calculateImageUsageEnd(imageUsageNoLimit, workStartDate);
						} else {
							if (!Number.isNaN(ctrl.workStartDate) && ctrl.workStartDate) {
								workStartDate = new Date(ctrl.workStartDate);
								newDate = ctrl.calculateImageUsageEnd(imageUsageNoLimit, workStartDate);
							}
						}

						ctrl.job.imageUsageEnd = newDate;
					}
					return newDate;
				}

				ctrl.calculateImageUsageEnd = function (imageUsageNoLimit, workStartDate) {
					var newDate;
					if (imageUsageNoLimit === 0) {
						newDate = workStartDate.setMonth(workStartDate.getMonth() + 3);
					} else if (imageUsageNoLimit === 2) {
						newDate = workStartDate.setMonth(workStartDate.getMonth() + 6);
					} else if (imageUsageNoLimit === 3) {
						newDate = workStartDate.setFullYear(workStartDate.getFullYear() + 1);
					} else if (imageUsageNoLimit === 4) {
						newDate = workStartDate.setFullYear(workStartDate.getFullYear() + 2);
					} else if (imageUsageNoLimit === 5) {
						newDate = workStartDate.setFullYear(workStartDate.getFullYear() + 3);
					}
					newDate = workStartDate.setDate(workStartDate.getDate() - 1);
					return newDate;
				}

				/**
    			 * 支払い金額シミュレーション監視
    			 */
    			$scope.$watchGroup(['ctrl.job.applicantCount', 'ctrl.job.appearanceFee'], function() {
					// 報酬額
					var castFee = parseInt(ctrl.job.appearanceFee, 10);
					// 人数
					var castNum = parseInt(ctrl.job.applicantCount, 10);
					// 合計金額
    				var total = 0;
					if (castNum > 0) {

						if (ctrl.subDomain != null && ctrl.subDomain == 'miha') {
							// システム利用料
							var systemFee = 0;
						} else {
							// システム利用料
							var systemFee = 10000;
							if (castFee > 100000) {
								systemFee = Math.floor(castFee / 10);
							}
						}
    					total = (castFee + systemFee) * castNum;
    					var tax = settlementOrderService.getConsumptionTax(Date.now());
    					total += Math.floor(total * tax[0]);
    				} else {
    					total = 0;
    				}
    				ctrl.showFee = castFee * castNum;
    				ctrl.systemFee = systemFee * castNum;
    				ctrl.totalPay = total;
    			})

    			/**
    			 * 値監視 : 年齢
    			 */
    			$scope.$watchGroup(['ctrl.job.recruitmentAgeMin', 'ctrl.job.recruitmentAgeMax'], function() {
					if(ctrl.job.recruitmentAgeMin > 127 || ctrl.job.recruitmentAgeMax > 127) {
						ctrl.recruitmentAgeInValid = true;
					} else {
						ctrl.recruitmentAgeInValid = false;
					}
    			})

    			/**
    			 * 依頼主で用意するもの のrequired設定
    			 * 要素毎にng-requiredを設定してしまうと全て満たさないと満足させられなくなる
    			 */
    			ctrl.clientPreparationRequired = function() {
    				return (ctrl.clientPreparationShowing && ctrl.clientPreparationShowing.indexOf(true) > -1) ? false : true;
    			}

    			/**
    			 * 著作物の利用場所 のrequired設定
    			 */
    			ctrl.informationPlaceRequired = function() {
    				var required = true;
    				for (var key in ctrl.informationPlace) {
    					if (ctrl.informationPlace[key]) {
    						required = false;
    						break;
    					}
    				}
    				return required;
    			}

    			/**
    			 * 一つでも都道府県が指定されたらrequiredを除外
    			 */
    			ctrl.hasSelectedPrefecture = function() {
    				var required = true;
    				for (var i = 1; i <= 47; i++) {
    					if (ctrl.workPrefecture["statusId" + i]) {
    						required = false;
    						break;
    					}
    				}
    				return required;
    			}

    			/**
    			 * 次のステップへいけるか
    			 */
    			ctrl.initCanSubmit = function() {
            		// 状態を引き継ぐ場合には、ここに引き継ぐ
            		ctrl.canSubmit = checkSubmitting();
    			}

    			/**
    			 * ステップのvalidation
    			 * private
    			 */
    			var checkSubmitting = function() {
            		var canSubmit = true;

            		if (ctrl.job.title == null || ctrl.job.title.trim() == '') {
            			canSubmit = false;
            		}
            		if (ctrl.job.main == null || ctrl.job.main.trim() == '') {
            			canSubmit = false;
            		}
            		if (ctrl.job.offerType == null || ctrl.job.offerType == '') {
            			canSubmit = false;
            		}
            		return canSubmit;
    			}

    			/**
    			 * 下書き保存したあとactionで指定した場所へ遷移
    			 */
    			ctrl.draftAnd = function(action) {
    				if (ctrl.job.imageUsageNoLimit === 1) {
						ctrl.job.imageUsageStart = null;
						ctrl.job.imageUsageEnd = null;
					} else {
						if (ctrl.workStartDate && !ctrl.job.imageUsageStart) {
							ctrl.job.imageUsageStart = ctrl.workStartDate;
						} else {
							if (document.getElementById('imageUsageStart')) {
								ctrl.job.imageUsageStart = new Date(document.getElementById('imageUsageStart').value);
							}
						}
					}

    				// ディープコピー
    				ctrl.job2 = angular.copy(ctrl.job);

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
    				ctrl.job2.snsUsage = parseInt(ctrl.job2.snsUsage, 10);

    				// 日付・時・分を一つのDate型の値にそれぞれ纏める
    				ctrl.job2.recruitmentStartDatetime = dateSet(ctrl.recruitmentStartDate, ctrl.recruitmentStartTimeHour, ctrl.min[ctrl.recruitmentStartTimeMin]);
    				ctrl.job2.recruitmentEndDatetime = dateSet(ctrl.recruitmentEndDate, ctrl.recruitmentEndTimeHour, ctrl.min[ctrl.recruitmentEndTimeMin]);
    				ctrl.job2.workStartDatetime = dateSet(ctrl.workStartDate, ctrl.workStartTimeHour, ctrl.min[ctrl.workStartTimeMin]);
    				ctrl.job2.workEndDatetime = dateSet(ctrl.workEndDate, ctrl.workEndTimeHour, ctrl.min[ctrl.workEndTimeMin]);
    				ctrl.job2.workMeetingDatetime = dateSet(ctrl.workMeetingDate, ctrl.workMeetingTimeHour, ctrl.min[ctrl.workMeetingTimeMin]);
    				ctrl.job2.selectionAnnouncement = dateSet(ctrl.selectionAnnouncementDate, 0, 0);

    				// 都道府県を文字列に変換
    				ctrl.job2.workPrefectureId = "";
    				for (var i = 1; i <= 47; i++) {
    					if (i != 1) {
    						ctrl.job2.workPrefectureId += ",";
    					}
    					ctrl.job2.workPrefectureId += ctrl.workPrefecture["statusId" + i] ? 1 : 0;
    					// delete ctrl.job2["workPrefectureId" + i];
    				}

    				// 数値変換 (String > int)
    				ctrl.job2.weatherCondition = parseInt(ctrl.job2.weatherCondition, 10);
    				ctrl.job2.copyrightedMatterialLimit = parseInt(ctrl.job2.copyrightedMatterialLimit, 10);
    				ctrl.job2.acceptsSuggestions = parseInt(ctrl.job2.acceptsSuggestions, 10);
    				ctrl.job2.competitiveExclusionLimit = parseInt(ctrl.job2.competitiveExclusionLimit, 10);
    				ctrl.job2.imageUsageNoLimit = ctrl.job2.imageUsageNoLimit === 0 || ctrl.job2.imageUsageNoLimit === 2 || ctrl.job2.imageUsageNoLimit === 3 || ctrl.job2.imageUsageNoLimit === 4 || ctrl.job2.imageUsageNoLimit === 5 || ctrl.job2.imageUsageNoLimit === 6 ? 0 : 1;
    				ctrl.job2.competitiveExclusionLimit = parseInt(ctrl.job2.competitiveExclusionLimit, 10);

                    // 掲載場所をカンマ区切りの文字列に変換
                    var infomationPlaceList = [];
                    for (var key in ctrl.informationPlace) {
                    	if (ctrl.informationPlace[key]) {
                    		infomationPlaceList.push(ctrl.informationPlaceValue[key]);
                    	}
                    }
                    ctrl.job2.informationPlace = infomationPlaceList.join(',');

                    // 文字列を数値に変換
                    ["ctrl.job2.transportationFeeType", "ctrl.job2.applicantCount",
                    	"ctrl.job2.recruitmentAgeMin", "ctrl.job2.recruitmentAgeMax",
                    	"ctrl.job2.appearanceFee", "ctrl.job2.transportationFee"].forEach(function (propData) {
                    	if (propData && propData != "null") {
                    		propData = parseInt(propData, 10);
                    	} else {
                    		propData = null;
                    	}
                    });

                    // 年齢の下限と上限が逆に入力されていた場合は修正する
					ctrl.job2.recruitmentAgeMin = parseInt(ctrl.job2.recruitmentAgeMin);
					ctrl.job2.recruitmentAgeMax = parseInt(ctrl.job2.recruitmentAgeMax);
                    if ((ctrl.job2.recruitmentAgeMax <= ctrl.job2.recruitmentAgeMin) && ctrl.job2.recruitmentAgeMax && ctrl.job2.recruitmentAgeMin) {
                    	var tmp = ctrl.job2.recruitmentAgeMin;
                    	ctrl.job2.recruitmentAgeMin = ctrl.job2.recruitmentAgeMax;
                    	ctrl.job2.recruitmentAgeMax = tmp;
                    } else if(!ctrl.job2.recruitmentAgeMax) {
                    	ctrl.job2.recruitmentAgeMax = 0;
                    } else if(!ctrl.job2.recruitmentAgeMin) {
                    	ctrl.job2.recruitmentAgeMin = 0;
                    }

                    /* 下書きして移動 */
                    var jobId = ctrl.job2.id;

    				draftJobResource.draftRecruitmentOffer({job: ctrl.job2, isSavedDraft: ctrl.isSavedDraft}, function (data) {

    					if (!jobId) {
    						$rootScope.$emit("onConversionPage");
    					}

    					// set job-ID and version after saving a job edited.
    					ctrl.job2.id = data.id;
    					ctrl.job2.version = data.version;

    					bootstrapModal.alert('オファーが下書き保存されました。').result.then(function () {
    						var dest = '';
    						if (action == 'go') {
    							dest = '/client/recruitment/3/' + data.jobToken;
								ctrl.isSavedDraft = false;
    						} else if (action == 'back') {
    							dest = '/client/recruitment/1/' + data.jobToken;
								ctrl.isSavedDraft = true;
    						} else if (action == 'no') {
    							dest = '/client/job?tab=0';
								ctrl.isSavedDraft = true;
    						}
    						$window.location.href = dest;
    					});
    				}, function (err) {
    					errorHandler.handle(err);
    					console.log(err);
    				});
    			}

    			ctrl.previewFlag = false;
    			ctrl.nowDate = new Date();
    			ctrl.workEndMaxDate = null;
    			ctrl.workEndMinDate = new Date();
    			ctrl.workStartMaxDate = null;
    			ctrl.workStartMinDate = new Date();
    			ctrl.yesterdayDate = moment(ctrl.nowDate - 86400000);
    			ctrl.dateDiffError = false;

    			/**
    			 * 日付エラー検知
    			 */
    			$scope.$watchGroup(['ctrl.workStartDate', 'ctrl.workEndDate'], function (newValue, oldValue) {

					if(newValue[0] != null){
						ctrl.workEndMinDate = new Date(newValue[0]);
						ctrl.workEndMaxDate = new Date(newValue[0]);
						ctrl.workEndMaxDate.setDate(ctrl.workEndMaxDate.getDate() + 30);
					}else{
						ctrl.workEndMaxDate = null;
						ctrl.workEndMinDate = new Date();
					}
					if(newValue[1] != null){
						ctrl.workStartMinDate = new Date(newValue[1]);
						ctrl.workStartMaxDate = new Date(newValue[1]);
						ctrl.workStartMinDate.setDate(ctrl.workStartMinDate.getDate() - 30);
						if(ctrl.workStartMinDate < new Date()){
							ctrl.workStartMinDate = new Date()
						}
					}else{
						ctrl.workStartMaxDate = null;
						ctrl.workStartMinDate = new Date();
					}
					if(ctrl.workStartDate != null && ctrl.workEndDate != null){
						var dateDiff = ctrl.workEndDate.getTime() - ctrl.workStartDate.getTime();
						var dayDiff = Math.floor(dateDiff / (1000 * 60 * 60 *24));
						if(dayDiff >= 31){
							ctrl.dateDiffError = true;
						}else{
							ctrl.dateDiffError = false;
						}
					}else{
						ctrl.dateDiffError = false;
					}
    			});

    			/**
    			 * checkValue(ctrl.job.informationPlace)にkey（Webサイト、等）が含まれていればtrue、そうでなければfalseを返す
    			 */
    			ctrl.isMatchInformationPlace = function(checkValue, key){
    				if (checkValue) {
    					var ary = checkValue.split(',');
    					return _.contains(ary, key);
    				}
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

    			function dateSet(date, hour, min){
    				// 日付・時・分をひとつのDate型の値に纏める
    				if(!date) return null;
    				return moment(Date.parse(date) + (parseInt(hour, 10) * 3600000) + (parseInt(min, 10) * 60000))._d;
    			}

    			// 稼働開始日を設定すると、稼働終了日と集合時間が自動で入力される（まだ入力されていない場合のみ）
    			ctrl.workDateAutoInput = function(){
    				if (!ctrl.workEndDate) {
    					ctrl.workEndDate = ctrl.workStartDate;
    				}
    				if (!ctrl.workMeetingDate) {
    					ctrl.workMeetingDate = ctrl.workStartDate;
    				}
    			}


    			// 下書き保存
    			ctrl.draftSave = function() {
    				["ctrl.recruitmentStartTimeHour", "ctrl.recruitmentStartTimeMin",
    					"ctrl.recruitmentEndTimeHour", "ctrl.recruitmentEndTimeMin",
    					"ctrl.workStartTimeHour", "ctrl.workStartTimeMin",
    					"ctrl.workEndTimeHour", "ctrl.workEndTimeMin",
    					"ctrl.workMeetingTimeHour", "ctrl.workMeetingTimeMin",
    				].forEach(function (time) {
    					if(time && time != "null"){
    						time = parseInt(time, 10);
    					}else{
    						time = null;
    					}
    				});

    				// 日付・時・分を一つのDate型の値にそれぞれ纏める
    				ctrl.job.recruitmentStartDatetime = dateSet(ctrl.recruitmentStartDate, ctrl.recruitmentStartTimeHour, ctrl.min[ctrl.recruitmentStartTimeMin]);
    				ctrl.job.recruitmentEndDatetime = dateSet(ctrl.recruitmentEndDate, ctrl.recruitmentEndTimeHour, ctrl.min[ctrl.recruitmentEndTimeMin]);
    				ctrl.job.workStartDatetime = dateSet(ctrl.workStartDate, ctrl.workStartTimeHour, ctrl.min[ctrl.workStartTimeMin]);
    				ctrl.job.workEndDatetime = dateSet(ctrl.workEndDate, ctrl.workEndTimeHour, ctrl.min[ctrl.workEndTimeMin]);
    				ctrl.job.workMeetingDatetime = dateSet(ctrl.workMeetingDate, ctrl.workMeetingTimeHour, ctrl.min[ctrl.workMeetingTimeMin]);
    				ctrl.job.selectionAnnouncement = dateSet(ctrl.selectionAnnouncementDate, 0, 0);

    				// 文字列を数値に変換
    				["ctrl.job.transportationFeeType", "ctrl.job.applicantCount", "ctrl.job.recruitmentAgeMin", "ctrl.job.recruitmentAgeMax", "ctrl.job.appearanceFee", "ctrl.job.transportationFee"].forEach(function (propData) {
    					if(propData && propData != "null"){
    						propData = parseInt(propData, 10);
    					}else{
    						propData = null;
    					}
    				});

    				// 都道府県を文字列に変換
    				ctrl.job.workPrefectureId = "";
    				for(var i = 1;i <= 47;i++){
    					if(i != 1){
    						ctrl.job.workPrefectureId += ",";
    					}
    					ctrl.job.workPrefectureId += ctrl.job["workPrefectureId" + i] ? 1 : 0;
    					// delete ctrl.job["workPrefectureId" + i];
    				}

    				//活動実績のチェックボックスの値を格納
    				var informationPlaceArr = [];
    				for(var key in ctrl.informationPlace){
    					if(ctrl.informationPlace[key])informationPlaceArr.push(ctrl.informationPlaceValue[key]);
    				}
    				ctrl.job.informationPlace = informationPlaceArr.join(',');

    				// 年齢の下限と上限が逆に入力されていた場合は修正する
    				if((ctrl.job.recruitmentAgeMax <= ctrl.job.recruitmentAgeMin) && ctrl.job.recruitmentAgeMax && ctrl.job.recruitmentAgeMin){
    					var tmp = ctrl.job.recruitmentAgeMin;
    					ctrl.job.recruitmentAgeMin = ctrl.job.recruitmentAgeMax;
    					ctrl.job.recruitmentAgeMax = tmp;
    				}else if(!ctrl.job.recruitmentAgeMax){
    					ctrl.job.recruitmentAgeMax = null;
    				}else if(!ctrl.job.recruitmentAgeMin){
    					ctrl.job.recruitmentAgeMin = null;
    				}

    				// 「編集」の場合はjobIdを指定する
    				var jobId;
    				if(!ctrl.newFlag) jobId = ctrl.job.id;

    				draftJobResource.draft({job: ctrl.job}, function (data) {
    					if(!jobId){
    						$rootScope.$emit("onConversionPage");
    					}

    				}, function (err) {
    					errorHandler.handle(err);
    					console.log(err);
    				});
					bootstrapModal.alert('オファーが下書き保存されました。').result.then(function () {
						$window.location.pathname = '/client/job/';
					});
    			}

    			// 都道府県　全国を選択した場合
    			ctrl.prefectureSelectAll = function(checked){
    				if(checked){
    					for(var i = 1;i <= 47;i++){
    						ctrl.workPrefecture["statusId" + i] = true;
    					}
    				}else{
    					for(var i = 1;i <= 47;i++){
    						ctrl.workPrefecture["statusId" + i] = false;
    					}
    				}
    			}

    			// 都道府県　全国以外を選択した場合
    			ctrl.prefectureSelect = function(){
    				var prefTemp = ctrl.workPrefecture["statusId1"];
    				for(var i = 2;i <= 47;i++){
                		// このコードは「全てが同じじゃないなら」という意味
    					if(ctrl.workPrefecture["statusId" + i] != prefTemp){
    						ctrl.workPrefecture["statusId0"] = false;
    						return false;
    					}
    				}
    				if(prefTemp){
    					ctrl.workPrefecture["statusId0"] = true;
    				}else{
    					ctrl.workPrefecture["statusId0"] = false;
    				}
    			}

    			// 掲載場所　チェックボックス
    			ctrl.informationPlaceSelect = function(){
    				ctrl.informationPlaceOn = true;
					if (ctrl.informationPlace[8] === false) {
						if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.copyrightedMatterialPlaceDetail)) {
							ctrl.job.copyrightedMatterialPlaceDetail = ctrl.copyrightedMatterialPlaceDetailTemp;
						}
						ctrl.copyrightedMatterialPlaceDetailError = false;
					} else {
						ctrl.validateCopyrightedMatterialPlaceDetail();
					}
    			}

				ctrl.imageUsageStartOn = function () {
					if (ctrl.workStartDate > ctrl.job.imageUsageStart) {
						ctrl.job.imageUsageStart = ctrl.workStartDate;
					}
					if (ctrl.job.imageUsageEnd && ctrl.job.imageUsageStart > ctrl.job.imageUsageEnd) {
						ctrl.job.imageUsageEnd = ctrl.job.imageUsageStart;
					}
				}

				ctrl.imageUsageEndOn = function () {
					if (ctrl.job.imageUsageStart && ctrl.job.imageUsageStart > ctrl.job.imageUsageEnd) {
						ctrl.job.imageUsageEnd = ctrl.job.imageUsageStart;
					}
				}

    			ctrl.datePicker = function($event, openFlag){
    				// カレンダーUIの設定
    				$event.preventDefault();
    				$event.stopPropagation();
    				$timeout(function () {
    					ctrl[openFlag] = !ctrl[openFlag];
    				});
    			}

				ctrl.validateRecruitmentNotes = function () {
					var inputValue = ctrl.job.recruitmentNotes;
					ctrl.recruitmentNotesError = inputValidator.checkConstainMachineDependentCharater(inputValue);
				};

				ctrl.checkContentionScopeError = function (acceptsSuggestions) {
					if (parseInt(acceptsSuggestions) === 0) {
						if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.contentionScope)) {
							ctrl.job.contentionScope = ctrl.contentionScopeTemp;
						}
						ctrl.contentionScopeError = false;
					} else {
						ctrl.validateContentionScope();
					}
				}

				ctrl.validateContentionScope = function () {
					var inputValue = ctrl.job.contentionScope;
					ctrl.contentionScopeError = inputValidator.checkConstainMachineDependentCharater(inputValue);
				};
				ctrl.validateCopyrightedMatterialPlaceDetail = function () {
					var inputValue = ctrl.job.copyrightedMatterialPlaceDetail;
					ctrl.copyrightedMatterialPlaceDetailError = inputValidator.checkConstainMachineDependentCharater(inputValue);
				};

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

			ctrl.goToTop = function () {
				document.body.scrollTop = 0;
				document.documentElement.scrollTop = 0;
			}

        }
    ])
    .config(["datepickerConfig", "datepickerPopupConfig", function(datepickerConfig, datepickerPopupConfig) {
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
